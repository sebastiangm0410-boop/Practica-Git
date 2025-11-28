package com.example.proyecto_atlas

class Tareas (idTar : Int , Titulo : String , Descripcion_Tarea : String ,  idPro : Int , Fecha_Lim : String , idUsr: Int) {
   var idtar : Int = 0
   var titulo : String = ""
   var descripcion_tarea : String = ""
    var fecha_lim = ""
   var idpro : Int = 0
    var idusr : Int =0



    init {
        this.idtar=idTar
        this.titulo=Titulo
        this.descripcion_tarea=Descripcion_Tarea
        this.fecha_lim=Fecha_Lim
        this.idpro=idPro
        this.idusr=idUsr

    }

}