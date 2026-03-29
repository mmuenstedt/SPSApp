package com.example.spstest

data class Setting(
    val name: String,
    val type: String,
    val nr: Int,
    val dbnr: Int,
    val unit: String,
    val factor: Double = 1.0,
    val bitNr: Int = 0
)
