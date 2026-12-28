package com.nexora.control

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import com.google.firebase.auth.FirebaseAuth

class MainActivity : Activity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(12, 18, 30))
        }

        val title = TextView(this).apply {
            text = "NEXORA CONTROL"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Secure Admin & User Access"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val email = EditText(this).apply {
            hint = "Email address"
            setSingleLine()
            inputType = 33
        }

        val password = EditText(this).apply {
            hint = "Password"
            setSingleLine()
            inputType = 129
        }

        val status = TextView(this).apply {
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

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

                auth.signInWithEmailAndPassword(e, p)
                    .addOnCompleteListener { task ->
                        isEnabled = true
                        status.text = if (task.isSuccessful) {
                            "Login successful"
                        } else {
                            task.exception?.localizedMessage ?: "Login failed"
                        }
                    }
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(email)
        layout.addView(password)
        layout.addView(login)
        layout.addView(status)

        setContentView(layout)
    }
}
