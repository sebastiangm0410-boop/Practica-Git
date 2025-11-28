package com.example.proyecto_atlas

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AdminBD(context : Context): SQLiteOpenHelper(context,      "BDAtla", null, 3) {

    // Configuramos upara que se habilite la integridad referencial de las llaves foraneas
    override fun onConfigure(db: SQLiteDatabase? ) {

        super.onConfigure(db)
        db?.setForeignKeyConstraintsEnabled(true)
    } // Fin del onConfigure

    // Se crean las tablas de la BD
    override fun onCreate(db: SQLiteDatabase?) {
        val Usuario: String = "Create table Usuarios (idUsr INTEGER PRIMARY KEY AUTOINCREMENT, nombre_usuario Text , " +
                    "Correo_electronico Text , Contraseña Text)"
        val Proyecto: String = "Create table Proyecto (idPro Integer Not Null Primary Key , nombre_proyecto Text ," +
                    "Descripcion Text ,Fecha_Creacion Text ,  idUsr Integer Not Null References Usuarios)"
        val Tareas : String = "Create table Tareas (idTar Integer Not Null Primary Key , titulo Text , Descripcion Text , " +
                " idPro Integer Not Null References Proyecto , Fecha_Lim Text , idUsr Integer not null References Usuarios)"
        if (db != null){
            db.execSQL(Usuario)
            db.execSQL(Proyecto)

            db.execSQL(Tareas)
        }
    } // Fin del onCreate

    // Función que recibe una sentencia (Insert, Update o Delete) y lo ejecuta en la BD
    // Regresando un true si se ejecuto con exito y un false si fallo
    fun Ejecuta(sentencia : String): Boolean{
        try {
            val bd = this.writableDatabase
            bd.execSQL(sentencia)
            return true
        }
        catch (ex : Exception){
            return false
        }
    } // Fin del Ejecuta

    // Función que recibe una consulta y regresa las tuplas o registros que encuentra en la BD
    fun Consulta(Query : String): Cursor?{
        try {
            val bd = this.readableDatabase
            return bd.rawQuery(Query, null)
        }
        catch (ex: Exception){
            return null
        }
    } // Fin del Consultar

    override fun onUpgrade(
        p0: SQLiteDatabase?,
        p1: Int,
        p2: Int
    ) {
        TODO("Not yet implemented")
    }  // Fin del onUpgrade


} // Fin de la clase