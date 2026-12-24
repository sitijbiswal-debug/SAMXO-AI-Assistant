package com.samxo.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val bg = Color.rgb(7, 11, 19)
    private val panel = Color.rgb(15, 23, 39)
    private val cyan = Color.rgb(82, 217, 255)
    private val white = Color.rgb(238, 245, 255)
    private val muted = Color.rgb(151, 169, 194)
    private lateinit var transcript: LinearLayout
    private lateinit var input: EditText
    private lateinit var status: TextView
    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private val prefs by lazy { getSharedPreferences("samxo_local", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildUi()
        addMessage("SAM XO", "Good day, boss. I'm SAM XO. I can help with quick commands, notes, tasks, and basic questions while offline. For advanced AI answers, connect an on-device model or an online AI service.", false)
        renderSavedItems()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(12))
            setBackgroundColor(bg)
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "SAM XO"
            textSize = 25f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(cyan)
        }
        val spacer = Space(this)
        status = TextView(this).apply {
            text = "● OFFLINE-FIRST"
            textSize = 11f
            setTextColor(cyan)
        }
        top.addView(brand)
        top.addView(spacer, LinearLayout.LayoutParams(0, dp(1), 1f))
        top.addView(status)
        root.addView(top)

        val subtitle = TextView(this).apply {
            text = "PERSONAL ASSISTANT  •  AT YOUR COMMAND"
            textSize = 10f
            letterSpacing = 0.08f
            setTextColor(muted)
            setPadding(0, dp(4), 0, dp(14))
        }
        root.addView(subtitle)

        val orb = TextView(this).apply {
            text = "S A M   X O\n\nREADY FOR YOUR COMMAND"
            gravity = Gravity.CENTER
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(white)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(20, 58, 88), Color.rgb(9, 20, 39))).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), cyan)
            }
            elevation = dp(5).toFloat()
        }
        val orbWrap = FrameLayout(this).apply {
            addView(orb, FrameLayout.LayoutParams(dp(178), dp(178), Gravity.CENTER))
        }
        root.addView(orbWrap, LinearLayout.LayoutParams(-1, dp(190)))

        transcript = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = false
            addView(transcript)
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val quickRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        quickRow.addView(quickButton("Add task") { promptTask() }, weightParams())
        quickRow.addView(quickButton("Save note") { promptNote() }, weightParams())
        quickRow.addView(quickButton("Time") { reply("The time is " + SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()) + ".") }, weightParams())
        root.addView(quickRow)

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0)
        }
        input = EditText(this).apply {
            hint = "Tell me what you need…"
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 15f
            setSingleLine(false)
            maxLines = 3
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = rounded(panel, dp(14), Color.rgb(43, 64, 88))
        }
        composer.addView(input, LinearLayout.LayoutParams(0, dp(52), 1f))
        composer.addView(quickButton("🎙") { listen() }, LinearLayout.LayoutParams(dp(52), dp(52)))
        composer.addView(quickButton("SEND") { send() }, LinearLayout.LayoutParams(dp(70), dp(52)))
        root.addView(composer)
        setContentView(root)
    }

    private fun weightParams() = LinearLayout.LayoutParams(0, dp(38), 1f).apply {
        marginEnd = dp(5)
    }

    private fun quickButton(label: String, action: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (label == "SEND") bg else cyan)
            background = rounded(if (label == "SEND") cyan else panel, dp(12),
                if (label == "SEND") cyan else Color.rgb(39, 63, 86))
            setOnClickListener { action() }
        }
    }

    private fun rounded(color: Int, radius: Int, stroke: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color); cornerRadius = radius.toFloat()
            setStroke(dp(1), stroke)
        }

    private fun addMessage(who: String, message: String, user: Boolean) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = rounded(if (user) Color.rgb(15, 44, 61) else panel, dp(13),
                if (user) Color.rgb(34, 111, 137) else Color.rgb(34, 49, 70))
        }
        val label = TextView(this).apply {
            text = who
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
        }
        val body = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(white)
            setPadding(0, dp(4), 0, 0)
        }
        card.addView(label); card.addView(body)
        val lp = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }
        transcript.addView(card, lp)
    }

    private fun send() {
        val text = input.text.toString().trim()
        if (text.isEmpty()) return
        addMessage("BOSS", text, true)
        input.setText("")
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(input.windowToken, 0)
        handleCommand(text)
    }

    private fun handleCommand(raw: String) {
        val s = raw.lowercase(Locale.getDefault())
        when {
            s.startsWith("add task ") || s.startsWith("remind me to ") -> {
                val task = raw.substringAfter(" ", "").let {
                    if (s.startsWith("remind me to ")) raw.substring(13) else raw.substring(9)
                }.trim()
                saveItem("task", task)
                reply("Task saved on this device: $task")
            }
            s.startsWith("note ") || s.startsWith("save note ") -> {
                val note = if (s.startsWith("save note ")) raw.substring(10) else raw.substring(5)
                saveItem("note", note.trim())
                reply("Note saved locally, boss.")
            }
            s == "show tasks" || s == "my tasks" -> reply(listItems("task"))
            s == "show notes" || s == "my notes" -> reply(listItems("note"))
            s == "time" || s.contains("what time") -> reply("It's " + SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()) + ".")
            s == "date" || s.contains("today's date") -> reply("Today is " + SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date()) + ".")
            s.contains("hello") || s.contains("hi sam") -> reply("Hello, boss. SAM XO is online in this app and ready to assist.")
            s.contains("help") || s == "what can you do" -> reply("I can save tasks and notes locally, list them, tell you the time/date, and open voice input. Example: “add task revise Java”, “save note project idea”, “show tasks”. General offline answers are limited until a local AI model is installed.")
            s.startsWith("open ") -> openApp(raw.substringAfter("open ").trim())
            else -> reply("I’ve got your message, boss. This starter build works offline for local tasks, notes, time/date and basic commands. A full conversational AI brain is not bundled yet; the next step is integrating a compatible on-device model or an optional online AI provider.")
        }
    }

    private fun reply(message: String) {
        addMessage("SAM XO", message, false)
        if (ttsReady) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "samxo_reply")
    }

    private fun saveItem(type: String, value: String) {
        val key = "${type}_${System.currentTimeMillis()}"
        prefs.edit().putString(key, value).apply()
    }

    private fun listItems(type: String): String {
        val items = prefs.all.entries
            .filter { it.key.startsWith("${type}_") }
            .sortedByDescending { it.key }
            .mapNotNull { it.value as? String }
        return if (items.isEmpty()) "No saved ${type}s yet." else items.take(30)
            .mapIndexed { i, item -> "${i + 1}. $item" }.joinToString("\n")
    }

    private fun renderSavedItems() {
        // Local data remains in app preferences; items are shown when requested.
    }

    private fun promptTask() {
        input.setText("add task ")
        input.setSelection(input.text.length)
        input.requestFocus()
    }

    private fun promptNote() {
        input.setText("save note ")
        input.setSelection(input.text.length)
        input.requestFocus()
    }

    private fun listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            reply("Speech recognition isn't available on this device right now. You can still type commands.")
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 401)
            reply("Please allow microphone access, then tap the microphone again.")
            return
        }
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to SAM XO")
            }
            startActivityForResult(intent, 402)
        } catch (_: Exception) {
            reply("I couldn't start speech input. Please try typing instead.")
        }
    }

    @Deprecated("Android activity result compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 402 && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                input.setText(spoken)
                send()
            }
        }
    }

    private fun openApp(name: String) {
        val packageName = when {
            name.contains("chrome") || name.contains("browser") -> "com.android.chrome"
            name.contains("youtube") -> "com.google.android.youtube"
            name.contains("settings") -> "com.android.settings"
            name.contains("camera") -> "com.motorola.camera3"
            else -> null
        }
        if (packageName == null) {
            reply("I can open a few known apps by name in this starter build. Try Chrome, YouTube, or Settings.")
            return
        }
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            startActivity(launch)
            reply("Opening $name, boss.")
        } else reply("I couldn't find $name on this device.")
    }

    override fun onInit(statusCode: Int) {
        ttsReady = statusCode == TextToSpeech.SUCCESS
        if (ttsReady) tts.language = Locale.getDefault()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }
}
