package com.wfsbro.gbamulti

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Button
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var romLabel: TextView
    private lateinit var engineStatus: TextView
    private var selectedRom: Uri? = null
    private val bg = Color.rgb(13, 19, 29)
    private val panel = Color.rgb(25, 36, 51)
    private val green = Color.rgb(166, 243, 107)
    private val white = Color.rgb(239, 245, 251)
    private val muted = Color.rgb(151, 167, 185)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(24), dp(18), dp(18))
        }
        val scroll = ScrollView(this).apply { addView(root) }
        root.addView(label("GBA_MULTI", 30f, green, true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.08f
        }, matchWrap())
        root.addView(label("GAME BOY ADVANCE • ANDROID EDITION", 12f, muted).apply {
            gravity = Gravity.CENTER
        }, spaced())

        val gameCard = card()
        gameCard.addView(label("🎮  ИГРА", 18f, white, true))
        romLabel = label("ROM не выбран", 14f, muted)
        gameCard.addView(romLabel, spaced())
        gameCard.addView(actionButton("Выбрать ROM (.gba)") { chooseRom() }, spaced())
        engineStatus = label("Эмуляционное ядро подключается на следующем этапе.", 13f, muted)
        gameCard.addView(engineStatus, spaced())
        root.addView(gameCard, spaced())

        val multiCard = card()
        multiCard.addView(label("🌐  МУЛЬТИПЛЕЕР", 18f, white, true))
        multiCard.addView(label("Выбери способ подключения. Сетевые комнаты появятся после интеграции Link Cable runtime.", 13f, muted), spaced())
        multiCard.addView(actionButton("📶  Локальная сеть Wi-Fi") {
            showInfo("Local Link", "Локальный режим будет использовать GBA Link Cable over LAN. Сейчас сетевой движок ещё не подключён.")
        }, spaced())
        multiCard.addView(actionButton("🌍  Интернет") {
            showInfo("Online Link", "Интернет-режим потребует комнаты и relay-сервера для соединений через NAT. Сейчас он ещё не подключён.")
        }, spaced())
        root.addView(multiCard, spaced())

        val info = card()
        info.addView(label("ПРОЕКТ 0.1.0", 15f, white, true))
        info.addView(label("Нативное Android-приложение. ROM выбирается из памяти устройства; игры и BIOS не входят в комплект.", 13f, muted), spaced())
        root.addView(info, spaced())
        setContentView(scroll)
    }

    private fun chooseRom() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/octet-stream", "application/zip"))
        }
        @Suppress("DEPRECATION")
        startActivityForResult(intent, 1001)
    }

    @Deprecated("Legacy result callback retained for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "ROM выбран"
            selectedRom = uri
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            romLabel.text = "Выбран файл: $name"
            engineStatus.text = "Файл доступен приложению. Запуск появится после подключения ядра."
            Toast.makeText(this, "ROM выбран", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showInfo(title: String, message: String) {
        android.app.AlertDialog.Builder(this).setTitle(title).setMessage(message)
            .setPositiveButton("Понятно", null).show()
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        setBackgroundColor(panel)
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

    private fun actionButton(value: String, action: () -> Unit) =
        Button(this).apply {
            text = value
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.rgb(17, 29, 13))
            backgroundTintList = android.content.res.ColorStateList.valueOf(green)
            setOnClickListener { action() }
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun spaced() = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) }
}
