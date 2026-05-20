package com.example.lab10.data

import com.google.gson.annotations.SerializedName

data class SerieModel(
    @SerializedName("id")
    var id: Int = 0,

    @SerializedName("name")
    var name: String = "",

    @SerializedName("release_date")
    var release_date: String = "",

    @SerializedName("rating")
    var rating: Int = 0,

    @SerializedName("category")
    var category: String = ""
)