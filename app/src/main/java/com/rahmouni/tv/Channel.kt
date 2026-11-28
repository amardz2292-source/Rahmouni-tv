
package com.rahmouni.tv

data class Channel(
    val id: String,
    val name: String,
    val url: String,
    val logo: String = "",
    val category: String = "عام"
)
