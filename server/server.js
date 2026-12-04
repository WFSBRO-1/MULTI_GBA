const http = require("node:http");
const crypto = require("node:crypto");
const { WebSocketServer, WebSocket } = require("ws");

const PORT = Number(process.env.PORT || 8080);
const rooms = new Map();
const ROOM_TTL_MS = 30 * 60 * 1000;
const MAX_MESSAGE_BYTES = 4096;
const MAX_MESSAGES_PER_SECOND = 90;

function roomCode() {
  return crypto.randomBytes(4).toString("base64url").toUpperCase().replace(/[-_]/g, "X").slice(0, 6);
}
function send(ws, data) {
  if (ws.readyState === WebSocket.OPEN) ws.send(JSON.stringify(data));
}
function closeRoom(code) {
  const room = rooms.get(code);
  if (!room) return;
  for (const peer of room.peers) {
    if (peer.readyState === WebSocket.OPEN) send(peer, { type: "peer-left" });
    try { peer.close(1000, "room closed"); } catch {}
  }
  rooms.delete(code);
}

const server = http.createServer((req, res) => {
  if (req.url === "/health") {
    res.writeHead(200, { "content-type": "application/json" });
    return res.end(JSON.stringify({ ok: true, service: "gba-multi-room-server", rooms: rooms.size }));
  }
  res.writeHead(404);
  res.end("Not found");
});

const wss = new WebSocketServer({ noServer: true, maxPayload: MAX_MESSAGE_BYTES });
server.on("upgrade", (req, socket, head) => {
  if (req.url !== "/ws") return socket.destroy();
  wss.handleUpgrade(req, socket, head, ws => wss.emit("connection", ws, req));
});

wss.on("connection", ws => {
  let joinedCode = null;
  let role = null;
  let messageTimes = [];
  ws.on("message", raw => {
    const now = Date.now();
    messageTimes = messageTimes.filter(t => now - t < 1000);
    if (messageTimes.length >= MAX_MESSAGES_PER_SECOND) {
      ws.close(1008, "rate limit");
      return;
    }
    messageTimes.push(now);

    let msg;
    try { msg = JSON.parse(raw.toString()); }
    catch { return send(ws, { type: "error", code: "bad-json" }); }
    if (!msg || typeof msg.type !== "string") return;

    if (msg.type === "create") {
      if (joinedCode) return send(ws, { type: "error", code: "already-in-room" });
      let code;
      do { code = roomCode(); } while (rooms.has(code));
      rooms.set(code, { peers: [ws], lastSeen: now });
      joinedCode = code;
      role = "host";
      return send(ws, { type: "created", room: code, role });
    }

    if (msg.type === "join") {
      const code = String(msg.room || "").toUpperCase();
      const room = rooms.get(code);
      if (!room) return send(ws, { type: "error", code: "room-not-found" });
      if (room.peers.length >= 2) return send(ws, { type: "error", code: "room-full" });
      if (joinedCode) return send(ws, { type: "error", code: "already-in-room" });
      room.peers.push(ws);
      room.lastSeen = now;
      joinedCode = code;
      role = "guest";
      send(ws, { type: "joined", room: code, role });
      send(room.peers[0], { type: "peer-joined", role: "guest" });
      return;
    }

    if (msg.type === "leave") {
      if (!joinedCode) return;
      const code = joinedCode;
      const room = rooms.get(code);
      if (room) {
        room.peers = room.peers.filter(peer => peer !== ws);
        room.lastSeen = now;
        for (const peer of room.peers) send(peer, { type: "peer-left" });
        if (room.peers.length === 0) rooms.delete(code);
      }
      joinedCode = null;
      role = null;
      return send(ws, { type: "left" });
    }

    if (msg.type === "relay") {
      if (!joinedCode) return send(ws, { type: "error", code: "not-in-room" });
      const room = rooms.get(joinedCode);
      if (!room) return send(ws, { type: "error", code: "room-expired" });
      const payload = msg.payload;
      if (!payload || typeof payload !== "object" || Array.isArray(payload)) return;
      room.lastSeen = now;
      for (const peer of room.peers) if (peer !== ws) send(peer, { type: "relay", from: role, payload });
    }
  });

  ws.on("close", () => {
    if (!joinedCode) return;
    const room = rooms.get(joinedCode);
    if (!room) return;
    room.peers = room.peers.filter(peer => peer !== ws);
    room.lastSeen = Date.now();
    for (const peer of room.peers) send(peer, { type: "peer-left" });
    if (room.peers.length === 0) rooms.delete(joinedCode);
  });
});

setInterval(() => {
  const now = Date.now();
  for (const [code, room] of rooms) {
    if (now - room.lastSeen > ROOM_TTL_MS) closeRoom(code);
  }
}, 60_000).unref();

server.listen(PORT, "0.0.0.0", () => {
  console.log(`GBA_MULTI room server listening on :${PORT}`);
});
