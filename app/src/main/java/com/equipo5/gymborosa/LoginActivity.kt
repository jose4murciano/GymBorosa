package com.equipo5.gymborosa

import com.equipo5.gymborosa.R

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.util.Patterns
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.activity.ComponentActivity

class LoginActivity : ComponentActivity() {

    private companion object {
        const val DEMO_EMAIL = "jose4murciano@gmail.com"
        const val DEMO_PASSWORD = "borosa2026"
        const val DEMO_MEMBER_NAME = "José María Murciano Jurado"
    }

    private val handler = Handler(Looper.getMainLooper())
    private var loading = false
    private var showPassword = false

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var errEmail: TextView
    private lateinit var errPassword: TextView
    private lateinit var errForm: TextView
    private lateinit var btnLogin: Button
    private lateinit var btnToggle: TextView
    private lateinit var cbRemember: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si ya hay sesión, directo al área de socio
        if (SessionStore.current(this) != null) {
            goToMain(); return
        }

        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        errEmail = findViewById(R.id.errEmail)
        errPassword = findViewById(R.id.errPassword)
        errForm = findViewById(R.id.errForm)
        btnLogin = findViewById(R.id.btnLogin)
        btnToggle = findViewById(R.id.btnTogglePassword)
        cbRemember = findViewById(R.id.cbRemember)

        btnToggle.setOnClickListener { togglePassword() }
        btnLogin.setOnClickListener { submit() }

        // Enter en el teclado envía el formulario
        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { submit(); true } else false
        }
    }

    private fun togglePassword() {
        showPassword = !showPassword
        val cursor = etPassword.selectionEnd
        etPassword.inputType = if (showPassword)
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        else
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        etPassword.setSelection(cursor.coerceAtLeast(0))
        btnToggle.text = if (showPassword) "Ocultar" else "Mostrar"
        btnToggle.contentDescription = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña"
    }

    private fun showError(view: TextView, message: String?, field: EditText? = null) {
        if (message == null) {
            view.visibility = TextView.GONE
            field?.setBackgroundResource(R.drawable.bg_input)
        } else {
            view.text = message
            view.visibility = TextView.VISIBLE
            field?.setBackgroundResource(R.drawable.bg_input_error)
        }
    }

    private fun submit() {
        if (loading) return // evita envíos duplicados

        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        val emailMsg = when {
            email.isEmpty() -> "Introduce tu correo electrónico."
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Introduce un correo válido."
            else -> null
        }
        val passMsg = if (password.isEmpty()) "Introduce tu contraseña." else null

        showError(errEmail, emailMsg, etEmail)
        showError(errPassword, passMsg, etPassword)
        showError(errForm, null)
        if (emailMsg != null || passMsg != null) {
            (if (emailMsg != null) etEmail else etPassword).requestFocus()
            return
        }

        // Oculta el teclado y entra en estado de carga
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(etPassword.windowToken, 0)
        setLoading(true)

        handler.postDelayed({
            if (email.equals(DEMO_EMAIL, ignoreCase = true) && password == DEMO_PASSWORD) {
                SessionStore.save(this, DEMO_MEMBER_NAME, cbRemember.isChecked)
                goToMain()
            } else {
                setLoading(false)
                showError(errForm, "Correo o contraseña incorrectos.")
            }
        }, 900) // simula la comprobación
    }

    private fun setLoading(value: Boolean) {
        loading = value
        btnLogin.isEnabled = !value
        btnLogin.text = if (value) "Comprobando…" else "Iniciar sesión"
        etEmail.isEnabled = !value
        etPassword.isEnabled = !value
        cbRemember.isEnabled = !value
        btnToggle.isEnabled = !value
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}