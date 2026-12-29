package com.nexora.control

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.firebase.auth.FirebaseAuth

class MainActivity : Activity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var clanInput: EditText
    private lateinit var regionSpinner: Spinner
    private lateinit var statusView: TextView
    private lateinit var logView: TextView
    private lateinit var logPanel: LinearLayout
    private var receiverRegistered = false

    private val prefs by lazy { getSharedPreferences("nexora_control", Context.MODE_PRIVATE) }
    private val regions = listOf(
        "Automatic", "Bangladesh (BD)", "India (IN)", "Singapore (SG)",
        "Indonesia (ID)", "Brazil (BR)", "Europe (EU)", "North America (NA)"
    )

    private val engineReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                BotService.ACTION_LOG -> appendLog(intent.getStringExtra("line") ?: "")
                BotService.ACTION_STATUS -> {
                    val status = intent.getStringExtra("status") ?: "UNKNOWN"
                    if (::statusView.isInitialized) statusView.text = "● $status"
                    appendLog("STATUS: $status")
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
        if (auth.currentUser == null) showLogin() else showDashboard()
    }

    override fun onResume() {
        super.onResume()
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(BotService.ACTION_LOG)
                addAction(BotService.ACTION_STATUS)
            }
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(engineReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                registerReceiver(engineReceiver, filter)
            }
            receiverRegistered = true
        }
        if (::statusView.isInitialized) {
            statusView.text = "● " + (prefs.getString("engine_status", "ENGINE NOT CONNECTED") ?: "ENGINE NOT CONNECTED")
        }
        if (::logView.isInitialized) {
            val saved = prefs.getString("engine_logs", "").orEmpty()
            if (saved.isNotBlank()) logView.text = saved
        }
    }

    override fun onPause() {
        if (receiverRegistered) {
            unregisterReceiver(engineReceiver)
            receiverRegistered = false
        }
        super.onPause()
    }

    private fun showLogin() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(30), dp(28), dp(30))
            setBackgroundColor(Color.rgb(8, 14, 29))
        }
        root.addView(label("NEXORA CONTROL", 28f, Color.WHITE, true))
        root.addView(label("Secure account access", 14f, 0xFFADB8CA.toInt()))
        val email = EditText(this).apply { hint = "Email address"; setSingleLine(); inputType = 33 }
        val password = EditText(this).apply { hint = "Password"; setSingleLine(); inputType = 129 }
        val status = label("", 13f, Color.WHITE)
        val login = Button(this).apply {
            text = "LOGIN"
            setOnClickListener {
                val e = email.text.toString().trim()
                val p = password.text.toString()
                if (e.isBlank() || p.isBlank()) { status.text = "Email এবং Password দাও"; return@setOnClickListener }
                isEnabled = false
                auth.signInWithEmailAndPassword(e, p).addOnCompleteListener { task ->
                    isEnabled = true
                    if (task.isSuccessful) showDashboard()
                    else status.text = task.exception?.localizedMessage ?: "Login failed"
                }
            }
        }
        root.addView(email); root.addView(password); root.addView(login); root.addView(status)
        setContentView(root)
    }

    private fun showDashboard() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(12))
            setBackgroundColor(Color.rgb(8, 14, 29))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(8))
        }
        content.addView(label("NEXORA CONTROL", 27f, Color.WHITE, true))
        content.addView(label("✦  NEXT GENERATION CONTROL  ✦", 12f, 0xFF9CA9C2.toInt()))
        space(content, 22)
        content.addView(label("TARGET CLAN ID", 14f, 0xFFAAB5C8.toInt(), true, Gravity.START))
        clanInput = EditText(this).apply {
            hint = "Enter Clan ID"
            setSingleLine()
            setTextColor(Color.WHITE)
            setHintTextColor(0xFF8B96AA.toInt())
            textSize = 17f
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = rounded(0xFF182235.toInt(), 0xFF46536A.toInt(), 2f, 16f)
            setText(prefs.getString("clan_id", "") ?: "")
        }
        content.addView(clanInput, LinearLayout.LayoutParams(-1, dp(56)))
        space(content, 8)
        regionSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, regions)
            val saved = prefs.getString("region", "Automatic") ?: "Automatic"
            setSelection(regions.indexOf(saved).coerceAtLeast(0))
            background = rounded(0xFF182235.toInt(), 0xFF46536A.toInt(), 2f, 14f)
        }
        content.addView(regionSpinner, LinearLayout.LayoutParams(-1, dp(52)))
        space(content, 12)

        statusView = label(
            "● " + (prefs.getString("engine_status", "ENGINE NOT CONNECTED") ?: "ENGINE NOT CONNECTED"),
            15f, 0xFFFFE34D.toInt(), true
        )
        content.addView(statusView)
        space(content, 12)

        val startStop = horizontal(content)
        startStop.addView(action("▶  START", 0xFF078B60.toInt()) { startEngine() }, weight())
        startStop.addView(action("■  STOP", 0xFFB52D43.toInt()) { stopEngine() }, weight())
        val floating = action("▣  FLOATING LOG", 0xFF5140A5.toInt()) {
            logPanel.visibility = if (logPanel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        content.addView(floating, LinearLayout.LayoutParams(-1, dp(48)))
        space(content, 10)

        val logHeader = horizontal(content)
        logHeader.addView(label("LIVE TERMINAL", 14f, 0xFFAAB5C8.toInt(), true, Gravity.START),
            LinearLayout.LayoutParams(0, dp(40), 1f))
        logHeader.addView(action("COPY LOG", 0xFF26364F.toInt()) { copyLog() },
            LinearLayout.LayoutParams(dp(116), dp(40)))
        logHeader.addView(label("● LIVE", 12f, 0xFF45D69A.toInt(), true))
        logPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = rounded(0xFF030711.toInt(), 0xFF25334B.toInt(), 1f, 14f)
        }
        val savedLogs = prefs.getString("engine_logs", "").orEmpty()
        logView = label(
            if (savedLogs.isBlank()) "NEXORA ready.\nAndroid service foundation not started.\nBot runtime not connected." else savedLogs,
            12f, 0xFFE0E6F0.toInt(), false, Gravity.START
        ).apply { typeface = Typeface.MONOSPACE }
        logPanel.addView(logView)
        content.addView(logPanel, LinearLayout.LayoutParams(-1, dp(340)))
        space(content, 10)
        val copyReplace = horizontal(content)
        copyReplace.addView(action("COPY", 0xFF26364F.toInt()) { copyLog() }, weight())
        copyReplace.addView(action("REPLACE", 0xFF5140A5.toInt()) {
            appendLog("[REPLACE] No alternate authorized bot runtime is configured yet.")
        }, weight())

        scroll.addView(content)
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val logout = action("LOG OUT", 0xFF273348.toInt()) { auth.signOut(); showLogin() }
        page.addView(logout, LinearLayout.LayoutParams(-1, dp(48)))
        setContentView(page)

        clanInput.addTextChangedListener(SimpleTextWatcher { prefs.edit().putString("clan_id", it).apply() })
        regionSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                prefs.edit().putString("region", regions[position]).apply()
            }
        }
    }

    private fun startEngine() {
        val clan = clanInput.text.toString().trim()
        if (clan.isEmpty() || !clan.all(Char::isDigit)) {
            statusView.text = "● INVALID CLAN ID"
            appendLog("[START] Clan ID must contain digits only.")
            return
        }
        val selected = regionSpinner.selectedItem?.toString() ?: "Automatic"
        val region = if (selected == "Automatic") "BD" else selected.substringAfterLast("(").substringBefore(")")
        prefs.edit().putString("clan_id", clan).putString("region", selected).apply()
        val serviceIntent = Intent(this, BotService::class.java).apply {
            action = BotService.ACTION_START
            putExtra(BotService.EXTRA_CLAN_ID, clan)
            putExtra(BotService.EXTRA_REGION, region)
        }
        try {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(serviceIntent) else startService(serviceIntent)
            statusView.text = "● STARTING SERVICE"
            appendLog("[START] Foreground service request sent. Bot runtime is not connected yet.")
        } catch (error: Throwable) {
            statusView.text = "● SERVICE ERROR"
            appendLog("[START ERROR] ${error.javaClass.simpleName}: ${error.message}")
        }
    }

    private fun stopEngine() {
        val serviceIntent = Intent(this, BotService::class.java).setAction(BotService.ACTION_STOP)
        try {
            startService(serviceIntent)
            statusView.text = "● STOPPING"
        } catch (error: Throwable) {
            appendLog("[STOP ERROR] ${error.javaClass.simpleName}: ${error.message}")
        }
    }

    private fun appendLog(line: String) {
        if (line.isBlank()) return
        if (::logView.isInitialized) logView.append("\n$line")
    }

    private fun copyLog() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("NEXORA log", if (::logView.isInitialized) logView.text.toString() else ""))
        appendLog("[LOG] Copied to clipboard.")
    }

    private fun horizontal(parent: LinearLayout) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        parent.addView(this)
    }

    private fun action(title: String, color: Int, click: () -> Unit) = Button(this).apply {
        text = title
        textSize = 14f
        setTextColor(Color.WHITE)
        isAllCaps = false
        background = rounded(color, color, 0f, 14f)
        setOnClickListener { click() }
    }

    private fun weight() = LinearLayout.LayoutParams(0, dp(54), 1f).apply {
        setMargins(dp(3), dp(3), dp(3), dp(7))
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false, gravityValue: Int = Gravity.CENTER) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color); gravity = gravityValue
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(dp(2), dp(2), dp(2), dp(2))
        }

    private fun rounded(color: Int, stroke: Int, strokeDp: Float, radiusDp: Float) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp.toInt()).toFloat()
            if (strokeDp > 0) setStroke(dp(strokeDp.toInt()), stroke)
        }

    private fun space(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private class SimpleTextWatcher(val changed: (String) -> Unit) : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { changed(s?.toString() ?: "") }
        override fun afterTextChanged(s: android.text.Editable?) {}
    }
}
