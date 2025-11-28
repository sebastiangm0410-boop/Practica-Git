package com.example.proyecto_atlas

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

/**
 * Actividad para registrar un nuevo usuario en la base de datos.
 * Incluye campos para correo, nombre y contraseña, valida entradas
 * y almacena los datos si son correctos.
 */
class MainActivityReg : AppCompatActivity() {

    var admin = AdminBD(this)
    lateinit var txtcorr : TextInputEditText
    lateinit var txtnom : TextInputEditText
    lateinit var txtcontra : TextInputEditText
    lateinit var btnReg : FloatingActionButton

    /**
     * Inicializa la vista, ajusta el layout para evitar solapamiento con barras del sistema,
     * asigna referencias a vistas y configura el botón de registro con validación.
     *
     * @param savedInstanceState estado guardado previo, si existe.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main_reg)

        // Ajuste del padding para evitar solapamiento con barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Referencias a campos de entrada y botón
        txtcorr = findViewById<TextInputEditText>(R.id.txtCE)
        txtnom = findViewById<TextInputEditText>(R.id.txtNom)
        txtcontra = findViewById<TextInputEditText>(R.id.txtContra)
        btnReg = findViewById<FloatingActionButton>(R.id.fabReg)

        // Configura el listener del botón para validar y registrar usuario
        btnReg.setOnClickListener {
            // Valida que ningún campo esté vacío
            if(txtcorr.text.isNullOrEmpty() || txtnom.text.isNullOrEmpty() || txtcontra.text.isNullOrEmpty())
            {
                txtcontra.setError("Error todas las cajas de texto deben de contener informacion")
                txtcorr.requestFocus()
            }
            else{
                val corr : String = txtcorr.text.toString()
                val nom : String = txtnom.text.toString()
                val contra : String = txtcontra.text.toString()
                // Sentencia SQL para insertar nuevo usuario
                val sentencia : String = "Insert into Usuarios (nombre_usuario , Correo_electronico , Contraseña) values ('$corr' , '$nom' , '$contra')"

                // Ejecuta inserción en base de datos
                if (admin.Ejecuta(sentencia)){
                    // Al registrar con éxito, abre MainActivity principal
                    var acti = Intent(this , MainActivity::class.java)
                    startActivity(acti)

                }
                else{
                    // Muestra error si no se pudo registrar usuario
                    Toast.makeText(this, "Erro el usuario no se pudo encontrar", Toast.LENGTH_SHORT).show()
                    txtcorr.requestFocus()
                }
            }
        }
    } // Fin del onCreate

} // Fin de la clase MainActivityReg
