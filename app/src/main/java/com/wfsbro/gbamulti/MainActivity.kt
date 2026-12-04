package com.wfsbro.gbamulti

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Button
import android.widget.SeekBar
import android.widget.CheckBox
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var romLabel: TextView
    private lateinit var engineStatus: TextView
    private lateinit var inputStatus: TextView
    private var selectedRom: Uri? = null
    private val prefs by lazy { getSharedPreferences("gba_multi", MODE_PRIVATE) }
    private val bg = Color.rgb(13, 19, 29)
    private val panel = Color.rgb(25, 36, 51)
    private val green = Color.rgb(166, 243, 107)
    private val white = Color.rgb(239, 245, 251)
    private val muted = Color.rgb(151, 167, 185)
    private val heldButtons = linkedSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildScreen()
        prefs.getString("rom_uri", null)?.let {
            selectedRom = Uri.parse(it)
            romLabel.text = "Последний ROM: ${selectedRom?.lastPathSegment ?: "выбран"}"
        }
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
        engineStatus = label("Ядро mGBA ещё не подключено — выбранный ROM пока не запускается.", 13f, muted)
        gameCard.addView(engineStatus, spaced())
        root.addView(gameCard, spaced())

        val padCard = card()
        padCard.addView(label("🎮  СЕНСОРНЫЙ ГЕЙМПАД", 18f, white, true))
        padCard.addView(label("Кнопки уже отображаются и отслеживают касания. Передача команд в игру заработает вместе с ядром.", 12f, muted), spaced())
        val padRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val dpad = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        dpad.addView(padButton("↑", "UP"), padParams())
        val middle = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        middle.addView(padButton("←", "LEFT"), padParams())
        middle.addView(padButton("↓", "DOWN"), padParams())
        middle.addView(padButton("→", "RIGHT"), padParams())
        dpad.addView(middle)
        padRow.addView(dpad, LinearLayout.LayoutParams(0, -2, 1f))
        val ab = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        ab.addView(padButton("B", "B"), padParams())
        ab.addView(padButton("A", "A"), padParams())
        padRow.addView(ab, LinearLayout.LayoutParams(0, -2, 1f))
        padCard.addView(padRow, spaced())
        val shoulder = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        shoulder.addView(padButton("SELECT", "SELECT"), padParams(1.3f))
        shoulder.addView(padButton("START", "START"), padParams(1.3f))
        shoulder.addView(padButton("L", "L"), padParams())
        shoulder.addView(padButton("R", "R"), padParams())
        padCard.addView(shoulder, spaced())
        inputStatus = label("Нажатия: —", 12f, muted)
        padCard.addView(inputStatus, spaced())
        root.addView(padCard, spaced())

        val multiCard = card()
        multiCard.addView(label("🌐  МУЛЬТИПЛЕЕР", 18f, white, true))
        multiCard.addView(label("Локальная связь и интернет-комнаты будут подключены к сетевому runtime после интеграции совместимого ядра.", 13f, muted), spaced())
        multiCard.addView(actionButton("📶  Локальная сеть Wi-Fi") {
            showInfo("Local Link", "LAN Link Cable пока не подключён. Для него нужен сетевой mGBA runtime на обоих устройствах.")
        }, spaced())
        multiCard.addView(actionButton("🌍  Интернет-комнаты") {
            showInfo("Online rooms", "Сервер комнат и relay ещё не развёрнуты. Кнопка пока показывает статус разработки.")
        }, spaced())
        root.addView(multiCard, spaced())

        val dataCard = card()
        dataCard.addView(label("💾  ДАННЫЕ И НАСТРОЙКИ", 18f, white, true))
        dataCard.addView(actionButton("Настройки управления и экрана") { showSettings() }, spaced())
        dataCard.addView(actionButton("Сохранения и папка данных") { showSaveInfo() }, spaced())
        root.addView(dataCard, spaced())

        val info = card()
        info.addView(label("ПРОЕКТ 0.2.0 • ENGINE INTEGRATION IN PROGRESS", 13f, white, true))
        info.addView(label("Игры и BIOS не входят в комплект. Выбирай собственные ROM-файлы.", 12f, muted), spaced())
        root.addView(info, spaced())
        setContentView(scroll)
    }

    private fun padButton(caption: String, key: String) = Button(this).apply {
        text = caption
        isAllCaps = false
        textSize = if (caption.length > 1) 10f else 17f
        minWidth = dp(42)
        minHeight = dp(48)
        setPadding(dp(4), dp(2), dp(4), dp(2))
        setTextColor(white)
        backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(54, 72, 91))
        setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> heldButtons.add(key)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_UP -> heldButtons.remove(key)
            }
            inputStatus.text = if (heldButtons.isEmpty()) "Нажатия: —" else "Нажатия: " + heldButtons.joinToString(" + ")
            true
        }
    }

    private fun padParams(weight: Float = 1f) = LinearLayout.LayoutParams(0, dp(52), weight).apply {
        setMargins(dp(2), dp(2), dp(2), dp(2))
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
            prefs.edit().putString("rom_uri", uri.toString()).apply()
            romLabel.text = "Выбран файл: $name"
            engineStatus.text = "Файл доступен приложению. Запуск появится после подключения ядра."
            Toast.makeText(this, "ROM выбран", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showSettings() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(8), dp(22), dp(8))
        }
        val vibration = CheckBox(this).apply {
            text = "Вибрация при нажатии"
            setTextColor(white)
            isChecked = prefs.getBoolean("vibration", false)
        }
        val showPad = CheckBox(this).apply {
            text = "Показывать сенсорный геймпад"
            setTextColor(white)
            isChecked = prefs.getBoolean("show_pad", true)
        }
        content.addView(vibration)
        content.addView(showPad)
        content.addView(label("Прозрачность кнопок", 13f, muted), spaced())
        val opacity = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt("opacity", 85)
        }
        content.addView(opacity)
        android.app.AlertDialog.Builder(this).setTitle("Настройки")
            .setView(content)
            .setPositiveButton("Сохранить") { _, _ ->
                prefs.edit().putBoolean("vibration", vibration.isChecked)
                    .putBoolean("show_pad", showPad.isChecked)
                    .putInt("opacity", opacity.progress).apply()
                Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
            }.setNegativeButton("Отмена", null).show()
    }

    private fun showSaveInfo() {
        val saveDir = getExternalFilesDir("saves") ?: filesDir
        saveDir.mkdirs()
        showInfo("Данные приложения", "Папка для будущих SRAM и save-state файлов:\n${saveDir.absolutePath}\n\nАвтосохранение и слоты станут активны после подключения mGBA. Сейчас игровые сохранения ещё не создаются.")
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
