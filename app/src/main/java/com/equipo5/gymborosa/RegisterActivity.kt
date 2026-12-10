package com.equipo5.gymborosa

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.util.Patterns
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.equipo5.gymborosa.data.GymRepository
import com.equipo5.gymborosa.data.Repositorio

/**
 * Alta de socio (HU-19 en su versión simulada).
 *
 * Valida el formulario y da de alta al usuario en [Repositorio.gym].
 * En el Hito 3 esta pantalla llamará al endpoint de registro de la API
 * (HU-10) sin cambiar la interfaz.
 */
class RegisterActivity : ComponentActivity() {

    companion object {
        const val EXTRA_EMAIL = "extra_email"
    }

    private val repository: GymRepository = Repositorio.gym

    private val handler = Handler(Looper.getMainLooper())
    private var loading = false

    private lateinit var etNombre: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etPassword2: EditText
    private lateinit var errNombre: TextView
    private lateinit var errEmail: TextView
    private lateinit var errPassword: TextView
    private lateinit var errPassword2: TextView
    private lateinit var errForm: TextView
    private lateinit var btnRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        etNombre = findViewById(R.id.etNombre)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etPassword2 = findViewById(R.id.etPassword2)
        errNombre = findViewById(R.id.errNombre)
        errEmail = findViewById(R.id.errEmail)
        errPassword = findViewById(R.id.errPassword)
        errPassword2 = findViewById(R.id.errPassword2)
        errForm = findViewById(R.id.errForm)
        btnRegister = findViewById(R.id.btnRegister)

        findViewById<TextView>(R.id.btnTogglePassword)
            .setOnClickListener { togglePassword(etPassword, findViewById(R.id.btnTogglePassword)) }
        findViewById<TextView>(R.id.btnTogglePassword2)
            .setOnClickListener { togglePassword(etPassword2, findViewById(R.id.btnTogglePassword2)) }
        findViewById<TextView>(R.id.btnBackToLogin).setOnClickListener { finish() }

        btnRegister.setOnClickListener { submit() }

        etPassword2.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { submit(); true } else false
        }
    }

    private fun togglePassword(field: EditText, button: TextView) {
        val show = field.inputType and InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD == 0
        val cursor = field.selectionEnd
        field.inputType = if (show)
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        else
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        field.setSelection(cursor.coerceAtLeast(0))
        button.text = if (show) "Ocultar" else "Mostrar"
        button.contentDescription = if (show) "Ocultar contraseña" else "Mostrar contraseña"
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
        if (loading) return

        val nombre = etNombre.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()
        val password2 = etPassword2.text.toString()

        val nombreMsg = if (nombre.length < 3) "Escribe tu nombre y apellidos." else null
        val emailMsg = when {
            email.isEmpty() -> "Introduce tu correo electrónico."
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Introduce un correo válido."
            else -> null
        }
        val passMsg = when {
            password.isEmpty() -> "Crea una contraseña."
            password.length < 6 -> "Usa al menos 6 caracteres."
            else -> null
        }
        val pass2Msg = when {
            password2.isEmpty() -> "Repite la contraseña."
            password2 != password -> "Las contraseñas no coinciden."
            else -> null
        }

        showError(errNombre, nombreMsg, etNombre)
        showError(errEmail, emailMsg, etEmail)
        showError(errPassword, passMsg, etPassword)
        showError(errPassword2, pass2Msg, etPassword2)
        showError(errForm, null)
        if (nombreMsg != null || emailMsg != null || passMsg != null || pass2Msg != null) {
            when {
                nombreMsg != null -> etNombre.requestFocus()
                emailMsg != null -> etEmail.requestFocus()
                passMsg != null -> etPassword.requestFocus()
                else -> etPassword2.requestFocus()
            }
            return
        }

        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(etPassword2.windowToken, 0)
        setLoading(true)

        handler.postDelayed({
            val usuario = repository.registrar(nombre, email, password)
            if (usuario == null) {
                setLoading(false)
                showError(errForm, "Ese correo ya está registrado. Prueba a iniciar sesión.")
            } else {
                Toast.makeText(this, "Cuenta creada. Ya puedes iniciar sesión.", Toast.LENGTH_LONG).show()
                setResult(Activity.RESULT_OK, Intent().putExtra(EXTRA_EMAIL, usuario.email))
                finish()
            }
        }, 700)
    }

    private fun setLoading(value: Boolean) {
        loading = value
        btnRegister.isEnabled = !value
        btnRegister.text = if (value) "Creando cuenta…" else "Crear cuenta"
        etNombre.isEnabled = !value
        etEmail.isEnabled = !value
        etPassword.isEnabled = !value
        etPassword2.isEnabled = !value
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
