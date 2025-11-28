package com.example.proyecto_atlas

class Usuario (idUsr : Int , Nombre_Usario : String , Correo_Electronico : String , Contraseña : String){
    var idusr : Int = 0
    var nombre_usuario : String = ""
    var correo : String =""
    var contraseña : String = ""

    init {
        this.idusr=idUsr
        this.nombre_usuario=Nombre_Usario
        this.correo=Correo_Electronico
        this.contraseña=Contraseña
    }
}