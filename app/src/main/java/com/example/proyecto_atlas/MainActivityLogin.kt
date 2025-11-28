package com.example.proyecto_atlas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

/**
 * Actividad para manejar el inicio de sesión de usuarios.
 * Valida campos, consulta credenciales en la base de datos,
 * muestra mensajes de éxito o error, y permite ir a registro.
 */
class MainActivityLogin : AppCompatActivity() {

    private lateinit var etCorreo: TextInputEditText
    private lateinit var etContrasena: TextInputEditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegistro: TextView
    private val admin = AdminBD(this)

    /**
     * Inicializa la vista, ajusta padding para evitar solapamientos,
     * asigna referencias a vistas, y configura listeners para login y registro.
     *
     * @param savedInstanceState estado guardado previo, si existe.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main_login)

        // Ajuste de padding respecto a barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }



        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegistro = findViewById(R.id.tvRegistro)

        // Listener del botón login: valida campos y verifica credenciales
        btnLogin.setOnClickListener {
            val correo = etCorreo.text.toString()
            val contrasena = etContrasena.text.toString()

            if (correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            } else {
                val query = "SELECT * FROM Usuarios WHERE Correo_electronico='$correo' AND Contraseña='$contrasena'"
                val cursor = admin.Consulta(query)

                if (cursor != null && cursor.moveToFirst()) {
                    // Si las credenciales son válidas, muestra bienvenida y abre MainActivity_Inicio
                    val nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre_usuario"))
                    Toast.makeText(this, "Bienvenido, $nombre", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, MainActivity_Inicio::class.java))
                    finish()
                } else {
                    // Si credenciales inválidas, muestra mensaje de error
                    Toast.makeText(this, "Datos incorrectas", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Listener del texto para navegar a la actividad de registro
        tvRegistro.setOnClickListener {
            val intent = Intent(this, MainActivityRegistro::class.java)
            startActivity(intent)
        }
    }
}
