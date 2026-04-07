package com.example.appnote


data class Note(
    val id: String = "",
    val title: String = "",
    val decription: String = "",
    val file: String = "" // Dùng để lưu link URL hình ảnh từ Firebase Storage
)