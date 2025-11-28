package com.example.proyecto_atlas

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

/**
 * Actividad para registrar un nuevo usuario en la base de datos.
 * Valida que los campos no estén vacíos antes de intentar la inserción.
 */
class MainActivityRegistro : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etCorreo: TextInputEditText
    private lateinit var etContrasena: TextInputEditText
    private lateinit var btnRegistrar: Button
    private val admin = AdminBD(this)

    /**
     * Inicializa la vista, ajusta el layout para evitar solapamiento con barras del sistema,
     * asigna referencias a las vistas y configura el botón registrar con validación de campos.
     *
     * @param savedInstanceState estado guardado previo en el ciclo de vida.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main_registro)

        // Ajustar paddings para evitar superposición con barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etNombre = findViewById<TextInputEditText>(R.id.etNombre)
        etCorreo = findViewById<TextInputEditText>(R.id.etCorreo)
        etContrasena = findViewById<TextInputEditText>(R.id.etContrasena)
        btnRegistrar = findViewById<Button>(R.id.btnRegistrar)

        // Listener para cuando se presiona el botón registrar
        btnRegistrar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            // Valida que ningún campo esté vacío
            if (nombre.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            } else {
                // Sentencia SQL para insertar el nuevo usuario
                val sentencia =
                    "INSERT INTO Usuarios(nombre_usuario, Correo_electronico, Contraseña) " +
                            "VALUES('$nombre', '$correo', '$contrasena')"
                // Ejecuta la inserción y muestra mensajes según el resultado
                if (admin.Ejecuta(sentencia)) {
                    Toast.makeText(this, "Usuario registrado con éxito", Toast.LENGTH_LONG).show()
                    finish() // Vuelve a la actividad anterior (login)
                } else {
                    Toast.makeText(this, "Error al registrar", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
