package com.example.parkolohaz

data class Parkolas(
    val id: Int,
    val plate: String,
    val arrivalTime: Int,
    val departureTime: Int?,
    val fee: Int?
)
