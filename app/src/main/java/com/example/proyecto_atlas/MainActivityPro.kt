package com.example.proyecto_atlas

import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit
import androidx.work.*

/**
 * Actividad para ver, buscar, crear y actualizar tareas asociadas a proyectos y usuarios.
 * Maneja la interacción con la base de datos, spinners para seleccionar proyectos y usuarios,
 * y menús para guardar y limpiar campos.
 */
class MainActivityPro : AppCompatActivity() {


    private lateinit var etcvTar: TextInputEditText
    private lateinit var etnomTar: TextInputEditText
    private lateinit var etDesTar: TextInputEditText
    private lateinit var etfecha_lim: TextInputEditText

    private lateinit var spPro: Spinner
    private lateinit var spUsuarios: Spinner
    private lateinit var btnbuscar: ImageButton

    // declaración de variable IP para guardar la dirección
// tcp/ip del servidor web o puede ser el nombre de un
// dominio de un sitio web que almacena los servicios web
    var IP : String = "http://192.168.1.229"
    // declaración de variables para referenciar a los
// controles de la actividad
    var Admin = AdminBD(this)

    var cvTar: String = ""
    var nomTar: String = ""
    var descriTar: String = ""
    var idpro: String = ""
    var fechalim: String = ""
    var usuarioSeleccionado: String = ""
    var idUsr: Int = 0

    var listaProyecto: MutableList<Proyecto> = ArrayList()
    var listaNomPro: MutableList<String> = ArrayList()

    var listaUsuarios: MutableList<Usuario> = ArrayList()
    var listaNomUsuarios: MutableList<String> = ArrayList()

    /**
     * Inicializa la vista y componentes, carga proyectos y usuarios,
     * configura spinners y el botón buscar para localizar tareas por clave.
     * También carga datos si se reciben desde la actividad previa.
     *
     * @param savedInstanceState estado guardado previo, si existe.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main_pro)

        // Ajuste para evitar solapamiento con barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Referencia a las cajas de texto y componentes UI
        etcvTar = findViewById(R.id.etcveTar)
        etnomTar = findViewById(R.id.etNomTar)
        etDesTar = findViewById(R.id.etDescripTar)
        etfecha_lim = findViewById(R.id.etfechaL)
        spPro = findViewById(R.id.spPro)
        spUsuarios = findViewById(R.id.spusuarios)
        btnbuscar = findViewById(R.id.btnBuscar)

        // Carga datos recibidos de la actividad anterior en las cajas de texto y spinners
        val acti = intent
        if (acti != null && acti.hasExtra("idTar")) {
            val idTar: Int = acti.getIntExtra("idTar", 0)
            val nomTar: String = acti.getStringExtra("nomTar").toString()
            val descriTar: String = acti.getStringExtra("descriTar").toString()
            val idPro: Int = acti.getIntExtra("idPro", 0)
            val fechal: String = acti.getStringExtra("fecha_lim").toString()
            val idUsr = acti.getIntExtra("idUsr", 0)
            etcvTar.setText(idTar.toString())
            etnomTar.setText(nomTar)
            etDesTar.setText(descriTar)
            idpro = idPro.toString()
            etfecha_lim.setText(fechal)
            spPro.setSelection(getIndexSpinner(idpro.toInt()))
            spUsuarios.setSelection(getIndexUsuario(idUsr))
        }

        // Carga lista de proyectos
        cargarProyecto()
        val adaptadorPro = ArrayAdapter(this, android.R.layout.simple_spinner_item, listaNomPro)
        adaptadorPro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spPro.adapter = adaptadorPro
        spPro.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                val idPro: Int = listaProyecto[p2].idpro
                idpro = idPro.toString()
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        // Carga lista de usuarios
        cargarUsuarios()
        val adaptadorUsuarios = ArrayAdapter(this, android.R.layout.simple_spinner_item, listaNomUsuarios)
        adaptadorUsuarios.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spUsuarios.adapter = adaptadorUsuarios
        spUsuarios.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                usuarioSeleccionado = listaUsuarios[position].nombre_usuario
                idUsr = listaUsuarios[position].idusr
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Botón para buscar una tarea por clave; muestra datos si la encuentra
        btnbuscar.setOnClickListener {
            if (etcvTar.text.toString().isNullOrEmpty()) {
                etcvTar.setError("Error para buscar se requiere la clave de la Tarea")
                etcvTar.requestFocus()
            } else {
                val cvTar: String = etcvTar.text.toString()
                val query = "SELECT idTar, titulo, Descripcion, idPro, Fecha_Lim FROM Tareas WHERE idTar=$cvTar"
                val tuplas: Cursor? = Admin.Consulta(query)
                if (tuplas == null || !tuplas.moveToFirst()) {
                    Toast.makeText(this, "Error no se encontró la clave de la Tarea", Toast.LENGTH_LONG).show()
                    etcvTar.requestFocus()
                } else {
                    etnomTar.setText(tuplas.getString(1))
                    etDesTar.setText(tuplas.getString(2))
                    val idPro: Int = tuplas.getInt(3)
                    etfecha_lim.setText(tuplas.getString(4))
                    idpro = idPro.toString()
                    spUsuarios.setSelection(getIndexUsuario(idUsr))
                }
            }
        }
    }

    /**
     * Retorna el índice dentro del spinner de usuarios que corresponde a id dado.
     *
     * @param id Identificador del usuario.
     * @return Índice del usuario en la lista.
     */
    fun getIndexUsuario(id: Int): Int {
        for (i in listaUsuarios.indices) {
            if (listaUsuarios[i].idusr == id) {
                return i
            }
        }
        return 0
    }

    /**
     * Retorna el índice dentro del spinner de proyectos que corresponde a id dado.
     *
     * @param idUsr Identificador del proyecto.
     * @return Índice del proyecto en la lista.
     */
    fun getIndexSpinner(idUsr: Int): Int {
        var index = 0
        for (i in 0 until listaProyecto.count()) {
            if (listaProyecto[i].idpro == idUsr) {
                index = i
            }
        }
        return index
    }

    /**
     * Limpia los campos de texto y mueve foco a la clave de tarea.
     */
    fun Limpiar() {
        etcvTar.setText("")
        etnomTar.setText("")
        etDesTar.setText("")
        etfecha_lim.setText("")
        etcvTar.requestFocus()
    }

    /**
     * Asigna las variables locales con el contenido actual de las cajas de texto.
     */
    fun asignaCajasText() {
        cvTar = etcvTar.text.toString()
        nomTar = etnomTar.text.toString()
        descriTar = etDesTar.text.toString()
        fechalim = etfecha_lim.text.toString()
    }

    /**
     * Consulta la base de datos para cargar la lista de proyectos disponibles.
     */
    fun cargarProyecto() {
        val query = "SELECT idPro, nombre_proyecto FROM Proyecto ORDER BY nombre_proyecto"
        val tuplas = Admin.Consulta(query)
        while (tuplas!!.moveToNext()) {
            val idpro: Int = tuplas.getInt(0)
            val nomPro: String = tuplas.getString(1)
            val pro = Proyecto(idpro, nomPro)
            listaProyecto.add(pro)
            listaNomPro.add(nomPro)
        }
    }

    /**
     * Consulta la base de datos para cargar la lista de usuarios disponibles.
     */
    fun cargarUsuarios() {
        val query = "SELECT idUsr, nombre_usuario, Correo_electronico, Contraseña FROM Usuarios ORDER BY nombre_usuario"
        val tuplas = Admin.Consulta(query)
        while (tuplas != null && tuplas.moveToNext()) {
            val id = tuplas.getInt(0)
            val nombre = tuplas.getString(1)
            val correo = tuplas.getString(2)
            val contrasena = tuplas.getString(3)
            val usuario = Usuario(id, nombre, correo, contrasena)
            listaUsuarios.add(usuario)
            listaNomUsuarios.add(nombre)
        }
    }

    /**
     * Guarda o actualiza una tarea en la base de datos según si la clave existe o no.
     * Valida que ningún campo esté vacío antes de realizar la operación.
     */
//------------------------------------Metodos para el webservice el de Cargar------------------------------------------------------
    fun Cargar(){
        var jsonEntrada = JSONObject()
        var jsonArray = JSONArray()
        jsonEntrada.put("correo", "K@gmail.com")
        jsonEntrada.put("contra" , "123")
        val sentencia : String = "Select idTar, titulo, Descripcion, idPro , Fecha_Lim , idUsr from Tareas"
        var admin = AdminBD(this)
        val tuplas = admin.Consulta(sentencia)
        while (tuplas!!.moveToNext() ){
            var medicamentoJson = JSONObject()
            medicamentoJson.put("idTar", tuplas.getInt(0))
            medicamentoJson.put("titulo", tuplas.getString(1))
            medicamentoJson.put("Descripcion", tuplas.getString(2))
            medicamentoJson.put("idPro", tuplas.getInt(3))
            medicamentoJson.put("Fecha_Lim", tuplas.getString(4))
            medicamentoJson.put("idUsr", tuplas.getInt(5))
            jsonArray.put(medicamentoJson)
        }
        jsonEntrada.put("Tareas", jsonArray)
        EjecutaWebServiceRes("$IP/Atlas/Resatlas.php", jsonEntrada)
        val x : Int = 0
    }

    //-----------------------------Metodo el webservice de descargar----------------------------------------------------
    fun Descargar(){
        var jsonEntrada = JSONObject()
        jsonEntrada.put("idTar", 52)
        EjecutaWebServiceGet("$IP/Atlas/getAtlas.php", jsonEntrada)
    }

    //---------------------------- Metodo para el webservice del GET------------------------------------------------
    fun EjecutaWebServiceGet(wsURL : String, jsonEntrada : JSONObject){
        val jsonObjectRequest: JsonObjectRequest = JsonObjectRequest( Request.Method.POST, wsURL, jsonEntrada, Response.Listener { response -> val succ = response["success"]
            val msg = response["message"]
            if (succ == 200) {
                lateinit var MedicamentosJson: JSONArray
                MedicamentosJson = response.getJSONArray("Tareas")
                Admin.Ejecuta("Delete From Tareas")
                for ( i in 0 until MedicamentosJson.length()){
                    val idTar = MedicamentosJson.getJSONObject(i).getString("idTar")
                    val titulo = MedicamentosJson.getJSONObject(i).getString("titulo")
                    val Descripcion =MedicamentosJson.getJSONObject(i).getString("Descripcion")
                    val idPro = MedicamentosJson.getJSONObject(i).getString("idPro")
                    val Fecha_Lim = MedicamentosJson.getJSONObject(i).getString("Fecha_Lim")
                    val idUsr = MedicamentosJson.getJSONObject(i).getString("idUsr")
                    val sentencia = "Insert into Tareas(idTar,titulo,Descripcion,idPro , Fecha_Lim  , idUsr) values ($idTar,'$titulo','$Descripcion',$idPro , '$Fecha_Lim' , $idUsr)"
                    if (Admin.Ejecuta(sentencia))
                    {
                        Log.d("Insert >>>",sentencia);
                    }
                }
                Toast.makeText(this, "Tareas Cargadas", Toast.LENGTH_LONG).show();
            }
        }, Response.ErrorListener { error -> Toast.makeText(this, "Error en WS:" + error.message, Toast.LENGTH_LONG).show(); }
        )
        VolleySingleton.getInstance(this).addToRequestQueue(jsonObjectRequest)
    } // Fin del EjecutaWebServiceGet
//---------------------------------Metodo para el webservice de RES------------------------------------
    fun EjecutaWebServiceRes(wsURL : String, jsonEntrada : JSONObject){
        val jsonObjectRequest: JsonObjectRequest = JsonObjectRequest(
            Request.Method.POST,
            wsURL,
            jsonEntrada,
            Response.Listener { response ->
                val succ = response["success"]
                val msg = response["message"]
                if (succ == 200) {
                    Toast.makeText(this, "Tareas Respaldadas", Toast.LENGTH_LONG).show();
                }
            }, Response.ErrorListener { error ->
                Toast.makeText(this, "Error en WS:" + error.message, Toast.LENGTH_LONG).show();
            }
        )
        VolleySingleton.getInstance(this).addToRequestQueue(jsonObjectRequest)
    } // Fin del EjecutaWebServiceRes





    fun Guardar() {
//        programarNotificacionTarea("Revisión Código", "25/11/2025")
        if (etcvTar.text.toString().isNullOrEmpty() || etnomTar.text.toString().isNullOrEmpty() ||
            etDesTar.text.toString().isNullOrEmpty() || etfecha_lim.text.toString().isNullOrEmpty()
        ) {
            etcvTar.setError("Error falta información de la Tarea")
            etcvTar.requestFocus()
        } else {
            asignaCajasText()
            val sentenciaInsert =
                "INSERT INTO Tareas (idTar, titulo, Descripcion, idPro, Fecha_Lim, idUsr) VALUES (" +
                        "$cvTar, '$nomTar', '$descriTar', $idpro, '$fechalim', $idUsr)"
            if (Admin.Ejecuta(sentenciaInsert)) {
                Toast.makeText(this, "La tarea se insertó con éxito", Toast.LENGTH_LONG).show()
                Limpiar()
            } else {
                val sentenciaUpdate =
                    "UPDATE Tareas SET titulo='$nomTar', Descripcion='$descriTar', idPro=$idpro, Fecha_Lim='$fechalim', idUsr=$idUsr WHERE idTar=$cvTar"
                if (Admin.Ejecuta(sentenciaUpdate)) {
                    Limpiar()
                    Toast.makeText(this, "Tarea actualizada", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Error la tarea no se guardó", Toast.LENGTH_LONG).show()
                    etcvTar.requestFocus()
                }
            }
        }
    }

    /**
     * Infla el menú contextual para opciones de guardar y limpiar campos.
     *
     * @param menu Menú donde se inflan las opciones.
     * @return true si el menú fue inflado correctamente.
     */
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val asignaMenu = menuInflater
        asignaMenu.inflate(R.menu.menu1, menu)
        return true
    }

    /**
     * Maneja la selección de opciones del menú contextual:
     * Guarda datos, limpia campos, o navega a MainActivity según opción seleccionada.
     *
     * @param item Item del menú seleccionado.
     * @return true si la acción fue manejada correctamente.
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.opcGuardar -> {
                Guardar()
                return true
            }
            R.id.opcGuardar -> {
                Cargar()
                return true
            }
            R.id.opcDescargar -> {
                Cargar()
                return true
            }
            R.id.opcCargar -> {
                Descargar()
                return true
            }
            else -> {
                val acti = Intent(this, MainActivity::class.java)
                startActivity(acti)
                return true
            }
        }
    }

//    fun programarNotificacionTarea(titulo: String, fechaLimite: String) {
//        val formato = DateTimeFormatter.ofPattern("dd/MM/yyyy")
//        val fecha = LocalDate.parse(fechaLimite, formato)
//
//        val diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), fecha)
//
//        if (diasRestantes >= 0) {
//            // Configura el retraso: ejemplo, notificar un día antes
//            val delay = (diasRestantes - 1).coerceAtLeast(0)
//
//            val data = workDataOf(
//                "titulo" to titulo,
//                "fecha" to fechaLimite
//            )
//
//            val request = OneTimeWorkRequestBuilder<NotificacionWorker>()
//                .setInputData(data)
//                .setInitialDelay(delay, TimeUnit.DAYS)
//                .build()
//
//            WorkManager.getInstance(this).enqueue(request)
//        }
//    }
}
