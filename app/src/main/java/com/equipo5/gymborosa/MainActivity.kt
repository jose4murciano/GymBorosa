package com.equipo5.gymborosa

import com.equipo5.gymborosa.R

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val member = SessionStore.current(this)
        if (member == null) { goToLogin(); return }

        setContentView(R.layout.activity_main)
        findViewById<TextView>(R.id.tvWelcome).text = "Bienvenido, $member"
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            SessionStore.clear(this) // borra ambos estados
            goToLogin()
        }
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}