package com.example.filmes.viewmodel

import androidx.lifecycle.*
import com.example.filmes.data.Filme
import com.example.filmes.data.FilmeDao
import kotlinx.coroutines.launch

class FilmeViewModel(private val filmeDao: FilmeDao) : ViewModel() {

    // listaFilmes: LiveData que a View irá observar. Converte Flow do Room para LiveData.
    val listaFilmes: LiveData<List<Filme>> =
        filmeDao.listarFilmes().asLiveData()

    // salvarFilme e atualizarFilme (função unificada)
    fun salvarOuAtualizarFilme(filme: Filme) {
        viewModelScope.launch {
            filmeDao.salvarFilme(filme)
        }
    }

    // excluirFilme
    fun excluirFilme(filme: Filme) {
        viewModelScope.launch {
            filmeDao.excluirFilme(filme)
        }
    }

    // Factory para injetar o DAO (necessário para o ViewModel)
    class FilmeViewModelFactory(private val dao: FilmeDao) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FilmeViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return FilmeViewModel(dao) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}