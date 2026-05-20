package com.example.lab10.data

import com.google.gson.annotations.SerializedName

data class ProductoModel(
    @SerializedName("id")
    var id: Int = 0,

    @SerializedName("nombre")
    var nombre: String = "",

    @SerializedName("precio")
    var precio: String = "",

    @SerializedName("stock")
    var stock: Int = 0,

    @SerializedName("categoria")
    var categoria: Int = 0,

    @SerializedName("categoria_nombre")
    var categoriaNombre: String? = null,

    @SerializedName("fecha_publicacion")
    var fechaPublicacion: String? = null
)