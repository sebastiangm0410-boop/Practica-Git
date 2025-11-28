package com.example.proyecto_atlas

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Actividad de inicio que verifica si existen usuarios registrados en la base de datos.
 * Según el resultado, navega automáticamente a la actividad principal o a la de registro.
 */
class MainActivity_Inicio : AppCompatActivity() {

    var admin: AdminBD? = null
    var corr: String = ""
    var nom: String = " "

    /**
     * Al crear la actividad, establece el diseño y ajusta el padding para barras del sistema.
     * Consulta la base de datos para comprobar si hay usuarios ya registrados.
     * Si encuentra usuarios, navega a MainActivity; si no, a MainActivityRegistro.
     *
     * @param savedInstanceState estado guardado previo, si existe.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main_inicio)

        // Ajusta relleno para evitar superposición con barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        admin = AdminBD(this)
        // Consulta que recupera datos básicos de usuarios en la base
        val query = "SELECT nombre_usuario, Correo_electronico, Contraseña FROM Usuarios"
        val tuplas = admin?.Consulta(query)

        if (tuplas != null && tuplas.moveToFirst()) {
            // Si hay al menos un usuario registrado se guardan valores y se navega a MainActivity
            nom = tuplas.getString(0).toString()
            corr = tuplas.getString(1).toString()

            val acti = Intent(this, MainActivity::class.java)
            startActivity(acti)
            finish()
        } else {
            // Si no existen usuarios registrados, se navega a la actividad de registro
            val acti = Intent(this, MainActivityRegistro::class.java)
            startActivity(acti)
            finish()
        }
    }
}
