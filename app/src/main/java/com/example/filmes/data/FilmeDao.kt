package com.example.filmes.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FilmeDao {
    // listaFilmes: Retorna Flow para observação em tempo real (reatividade)
    @Query("SELECT * FROM tabela_filmes ORDER BY titulo ASC")
    fun listarFilmes(): Flow<List<Filme>>

    // salvarFilme/atualizarFilme: Usamos REPLACE para atualizar se o ID já existir
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvarFilme(filme: Filme)

    // excluirFilme
    @Delete
    suspend fun excluirFilme(filme: Filme)
}