package com.example.filmes.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabela_filmes")
data class Filme(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val genero: String,
    val anoLancamento: Int
)