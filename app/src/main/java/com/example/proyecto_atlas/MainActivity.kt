package com.example.proyecto_atlas

import android.content.Intent
import java.text.SimpleDateFormat
import android.database.Cursor
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.content.ActivityNotFoundException
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.text.TextPaint
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.*
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.*



/**
 * MainActivity muestra la lista de tareas,
 * permite agregar nuevas, eliminar con swipe,
 * y navegar a detalles o edición de tareas.
 */
class MainActivity : AppCompatActivity() {



    var admin = AdminBD(this)

    var tituloText: String = "Catálogo de Tareas"

    private lateinit var rvTareas: RecyclerView
    private lateinit var viewAdapter: Adaptador
    private lateinit var viewManager: RecyclerView.LayoutManager
    var listaTareas: MutableList<Tareas> = ArrayList()

    lateinit var fabagregar: FloatingActionButton


    /**
     * Inicializa la vista, configura RecyclerView, adapta los ítems,
     * controla swipe para eliminar tareas y botón para agregar nuevas.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)


        // Ajusta padding del FAB para evitar solapamiento con barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.fabAgregar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }





        // Inserta datos iniciales en base (solo si no existen)
        InsertarRegistros()

        // Configura RecyclerView con layout lineal y adaptador con lista
        rvTareas = findViewById(R.id.rvTareas)
        viewManager = LinearLayoutManager(this)
        viewAdapter = Adaptador(listaTareas, this) { Tar -> onItemClickListener(Tar) }

        rvTareas.apply {
            setHasFixedSize(true)
            layoutManager = viewManager
            adapter = viewAdapter
            addItemDecoration(
                DividerItemDecoration(
                    this@MainActivity,
                    DividerItemDecoration.VERTICAL
                )
            )
        }

        // Detecta swipes para eliminar una tarea de la base y refrescar lista
        ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val indice = viewHolder.adapterPosition
                val Tar = viewAdapter.getTasks()
                // Borra tarea por idTar de la base de datos
                if (admin.Ejecuta("DELETE FROM Tareas WHERE idTar = ${Tar[indice].idtar}")) {
                    cargaTareas() // Refresca la lista visible
                }
            }
        }).attachToRecyclerView(rvTareas)

        // Configura botón flotante para abrir actividad de agregar/editar tarea
        fabagregar = findViewById(R.id.fabAgregar)
        fabagregar.setOnClickListener {
            val acti = Intent(this, MainActivityPro::class.java)
            startActivity(acti)
        }
    }

    /**
     * Navega a MainActivityPro pasando datos de la tarea clickeada
     *
     * @param Tar La tarea seleccionada para mostrar o editar.
     */
    private fun onItemClickListener(Tar: Tareas) {
        val acti = Intent(this, MainActivityPro::class.java)
        acti.putExtra("idTar", Tar.idtar)
        acti.putExtra("nomTar", Tar.titulo)
        acti.putExtra("descriTar", Tar.descripcion_tarea)
        acti.putExtra("idPro", Tar.idpro)
        acti.putExtra("fecha_lim", Tar.fecha_lim)
        acti.putExtra("idUsr", Tar.idusr)
        startActivity(acti)
    }

    /**
     * Carga las tareas consultadas desde base y las muestra en RecyclerView.
     */
    fun cargaTareas() {
        val Tareax = consultaTareas()
        viewAdapter.setTask(Tareax)
    }

    /**
     * Refresca la lista de tareas al volver a esta actividad.
     */
    override fun onResume() {
        super.onResume()
        cargaTareas()
    }

    /**
     * Consulta la base de datos para obtener todas las tareas ordenadas por título,
     * creando objetos Tareas para cada fila y devolviendo una lista.
     *
     * @return MutableList<Tareas> lista de todas las tareas encontradas.
     */
    fun consultaTareas(): MutableList<Tareas> {
        val listaprods: MutableList<Tareas> = ArrayList()
        val query =
            "SELECT idTar, Titulo, Descripcion, idPro, Fecha_Lim, idUsr FROM Tareas ORDER BY Titulo"
        val tuplas: Cursor? = admin.Consulta(query)

        while (tuplas != null && tuplas.moveToNext()) {
            val idtar = tuplas.getInt(0)
            val nomTar = tuplas.getString(1)
            val descriTar = tuplas.getString(2)
            val idpro = tuplas.getInt(3)
            val fechalim = tuplas.getString(4)
            val idUsr = tuplas.getInt(5)

            val Tar = Tareas(idtar, nomTar, descriTar, idpro, fechalim, idUsr)
            listaprods.add(Tar)
        }
        return listaprods
    }

    /**
     * Inserta registros de ejemplo en base de datos para usuarios y proyectos.
     * Usado para poblar base durante desarrollo o pruebas.
     */
    fun InsertarRegistros() {
        val s1 =
            "INSERT INTO Usuarios (idUsr, nombre_usuario, Correo_electronico, Contraseña) VALUES (1, 'Sebastian', 'sebastiangm0410@gmail.com', '0410')"
        val s2 =
            "INSERT INTO Usuarios (idUsr, nombre_usuario, Correo_electronico, Contraseña) VALUES (2, 'Juan', 'juan@gmail.com', '0410')"
        val sentencia1 =
            "INSERT INTO Proyecto (idPro, nombre_proyecto, Descripcion, Fecha_Creacion, idUsr) VALUES (1, 'Proyecto App Movil', 'Aplicacion movil', '11/10/2025', 1)"
        val sentencia2 =
            "INSERT INTO Proyecto (idPro, nombre_proyecto, Descripcion, Fecha_Creacion, idUsr) VALUES (2, 'S.S', 'Servicio Social', '11/11/2025', 2)"

        admin.Ejecuta(s1)
        admin.Ejecuta(s2)
        admin.Ejecuta(sentencia1)
        admin.Ejecuta(sentencia2)
    }

    //--------------------PFD-------------------
    fun generarPDF() {
        val docsFolder = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS).toString())
        if (!docsFolder.exists()) docsFolder.mkdir()

        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titulo = TextPaint()
        val encabezado = TextPaint()
        val descripcion = TextPaint()

        val pageInfo = PdfDocument.PageInfo.Builder(816, 1054, 1).create()
        val page1 = pdfDocument.startPage(pageInfo)
        val canvas = page1.canvas

        val drawable = getDrawable(R.drawable.pdf)
        val bitmap = Bitmap.createBitmap(
            drawable!!.intrinsicWidth,
            drawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvasIcon = Canvas(bitmap)
        drawable.setBounds(0, 0, canvasIcon.width, canvasIcon.height)
        drawable.draw(canvasIcon)

        val bitmapEscala = Bitmap.createScaledBitmap(bitmap, 80, 80, false)
        canvas.drawBitmap(bitmapEscala, 60f, 20f, paint)

        titulo.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        titulo.textSize = 20f
        canvas.drawText("Listado de Tareas", 280f, 75f, titulo)

        encabezado.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        encabezado.textSize = 14f
        canvas.drawText(
                "ID     Título                    Descripción                   Proyecto                    Fecha Límite                         Usuario",
            60f,
            150f,
            encabezado
        )

        descripcion.typeface = Typeface.defaultFromStyle(Typeface.NORMAL)
        descripcion.textSize = 12f

        val cursor = consultaTareass()
        if (cursor != null) {
            var y = 180f
            while (cursor.moveToNext()) {
                val idTar = cursor.getInt(0).toString()
                val tituloT = cursor.getString(1)
                val desc = cursor.getString(2)
                val idPro = cursor.getInt(3).toString()
                val fechaLim = cursor.getString(4)
                val idUsr = cursor.getInt(5).toString()

                val x = arrayOf(60f, 200f, 400f, 550f, 700f , 800f)
                canvas.drawText(idTar, x[0], y, descripcion)
                canvas.drawText(tituloT, x[1], y, descripcion)
                canvas.drawText(desc, x[2], y, descripcion)
                canvas.drawText(idPro, x[3], y, descripcion)
                canvas.drawText(fechaLim, x[4], y, descripcion)
                canvas.drawText(idUsr, x[5], y, descripcion)
                y += 15
            }
        }

        pdfDocument.finishPage(page1)
        val file = File(docsFolder.absolutePath, "Tareas.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(this, "PDF creado correctamente", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error al crear PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
        pdfDocument.close()

        val URI = FileProvider.getUriForFile(this, packageName + ".provider", file)
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(URI, "application/pdf")
        intent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No se encontró App para leer PDFs", Toast.LENGTH_LONG).show()
        }
    }





    fun consultaTareass(): Cursor? {
        val select =
            "SELECT idTar, titulo, Descripcion, idPro, Fecha_Lim, idUsr FROM Tareas ORDER BY titulo"
        return admin.Consulta(select)
    }

    //------------------------------MENU----------------------------------------------
    /**
     * Infla el menú contextual para opciones de guardar y limpiar campos.
     *
     * @param menu Menú donde se inflan las opciones.
     * @return true si el menú fue inflado correctamente.
     */
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val asignaMenu = menuInflater
        asignaMenu.inflate(R.menu.menu2, menu)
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
            R.id.opcPDF -> {
                generarPDF()
                return true
            }

            else -> {
                val acti = Intent(this, MainActivity::class.java)
                startActivity(acti)
                return true
            }
        }
    }

//    //Notidficaciones
//    fun crearCanalNotificacion() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            val canal = NotificationChannel(
//                "canal_tareas",
//                "Recordatorios de Tareas",
//                NotificationManager.IMPORTANCE_HIGH
//            )
//            canal.description = "Notifica cuando se acerca la fecha límite"
//            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//            manager.createNotificationChannel(canal)
//        }
//    }
//
//    fun programarAlarma(titulo: String, fechaLimite: String, idTar: Int) {
//        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
//        val fecha = formato.parse(fechaLimite) ?: return
//
//        val calendario = Calendar.getInstance().apply {
//            time = fecha
//            add(Calendar.DAY_OF_YEAR, -1) // Notificar un día antes
//            set(Calendar.HOUR_OF_DAY, 9)
//            set(Calendar.MINUTE, 0)
//            set(Calendar.SECOND, 0)
//        }
//
//        val intent = Intent(this, NotificacionReceiver::class.java).apply {
//            putExtra("titulo", titulo)
//            putExtra("fecha", fechaLimite)
//        }
//
//        val pendingIntent = PendingIntent.getBroadcast(
//            this,
//            idTar,
//            intent,
//            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//        )
//
//        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
//        alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendario.timeInMillis, pendingIntent)
//    }
//

}
