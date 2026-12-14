package com.example

data class RosaryItem(
    val id: String,
    val name: String,
    val cat: String,
    val conf: String,
    val ok: Boolean,
    val alts: String,
    val tip: String,
    val summary: String,
    val care: List<String>,
    val warn: List<String>
)
