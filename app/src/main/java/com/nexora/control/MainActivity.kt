package com.nexora.control

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.firebase.auth.FirebaseAuth

class MainActivity : Activity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var root: LinearLayout
    private lateinit var logView: TextView
    private lateinit var statusView: TextView
    private var botRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
        showLogin()
    }

    private fun baseLayout(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(24, 32, 24, 24)
        setBackgroundColor(Color.rgb(12, 18, 30))
    }

    private fun showLogin() {
        root = baseLayout()
        val title = text("NEXORA CONTROL", 27f, Color.WHITE)
        val subtitle = text("Secure account access", 14f, Color.LTGRAY)
        val email = EditText(this).apply {
            hint = "Email address"; setSingleLine(); inputType = 33
        }
        val password = EditText(this).apply {
            hint = "Password"; setSingleLine(); inputType = 129
        }
        val status = text("", 13f, Color.WHITE)
        val login = Button(this).apply {
            text = "LOGIN"
            setOnClickListener {
                val e = email.text.toString().trim()
                val p = password.text.toString()
                if (e.isBlank() || p.isBlank()) {
                    status.text = "Email এবং Password দাও"
                    return@setOnClickListener
                }
                isEnabled = false
                status.text = "Signing in..."
                auth.signInWithEmailAndPassword(e, p).addOnCompleteListener { task ->
                    isEnabled = true
                    if (task.isSuccessful) showDashboard()
                    else status.text = task.exception?.localizedMessage ?: "Login failed"
                }
            }
        }
        root.addView(title); root.addView(subtitle)
        addSpace(root, 24); root.addView(email); root.addView(password)
        addSpace(root, 12); root.addView(login); root.addView(status)
        setContentView(root)
    }

    private fun showDashboard() {
        root = baseLayout()
        root.gravity = Gravity.TOP
        root.addView(text("NEXORA CONTROL", 25f, Color.WHITE))
        root.addView(text("Bot Control Panel", 14f, Color.LTGRAY))
        addSpace(root, 14)
        statusView = text("ENGINE NOT CONNECTED", 16f, Color.YELLOW)
        root.addView(statusView)
        addSpace(root, 8)

        val serverInfo = text(
            "Server: Automatic (no fixed region)\nBot engine: Awaiting recovered runtime",
            13f, Color.LTGRAY
        )
        root.addView(serverInfo)
        addSpace(root, 14)

        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row1.addView(actionButton("START") { engineUnavailable("Start") }, weightParams())
        row1.addView(actionButton("STOP") {
            botRunning = false
            statusView.text = "STOP REQUESTED — no active engine is connected"
            appendLog("Stop requested; no bot process is attached.")
        }, weightParams())
        root.addView(row1)

        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row2.addView(actionButton("COPY") { copyLog() }, weightParams())
        row2.addView(actionButton("REPLACE") {
            engineUnavailable("Replace")
        }, weightParams())
        root.addView(row2)

        addSpace(root, 18)
        root.addView(text("TERMINAL", 15f, Color.WHITE))
        logView = text(
            "NEXORA ready.\nLogin successful.\nBot runtime is not connected yet.",
            12f, Color.rgb(170, 220, 190)
        ).apply {
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.rgb(5, 10, 18))
            gravity = Gravity.START
        }
        root.addView(logView, LinearLayout.LayoutParams(-1, 0, 1f))
        val logout = Button(this).apply {
            text = "LOG OUT"
            setOnClickListener { auth.signOut(); showLogin() }
        }
        root.addView(logout)
        setContentView(root)
    }

    private fun engineUnavailable(action: String) {
        statusView.text = "$action unavailable — bot engine missing"
        appendLog("$action blocked: the original encrypted bot engine has not been integrated.")
    }

    private fun appendLog(message: String) {
        if (::logView.isInitialized) logView.append("\n$message")
    }

    private fun copyLog() {
        val value = if (::logView.isInitialized) logView.text.toString() else ""
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("NEXORA terminal", value))
        appendLog("Terminal copied to clipboard.")
    }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply { text = label; setOnClickListener { action() } }

    private fun weightParams() = LinearLayout.LayoutParams(0, -2, 1f).apply {
        setMargins(4, 4, 4, 4)
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, height))
    }

    private fun text(value: String, size: Float, color: Int) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
        }
}
