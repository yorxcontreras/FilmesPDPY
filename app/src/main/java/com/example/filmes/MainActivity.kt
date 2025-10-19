package com.example.filmes

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.filmes.data.Filme
import com.example.filmes.data.FilmeDatabase
import com.example.filmes.databinding.ActivityMainBinding
import com.example.filmes.ui.FilmeAdapter
import com.example.filmes.viewmodel.FilmeViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Injeção de dependência do ViewModel
    private val viewModel: FilmeViewModel by viewModels {
        FilmeViewModel.FilmeViewModelFactory(
            FilmeDatabase.getDatabase(applicationContext).filmeDao()
        )
    }

    private lateinit var adapter: FilmeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        setupListeners()
        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = FilmeAdapter(
            onEditClicked = { filme ->
                // Chamada para edição
                showFilmeFormDialog(filme)
            },
            onDeleteClicked = { filme ->
                // excluirFilme
                viewModel.excluirFilme(filme)
                Toast.makeText(this, "Filme '${filme.titulo}' excluído.", Toast.LENGTH_SHORT).show()
            }
        )
        binding.recyclerViewFilmes.adapter = adapter
        binding.recyclerViewFilmes.addItemDecoration(
            DividerItemDecoration(this, LinearLayoutManager.VERTICAL)
        )
    }

    private fun setupListeners() {
        // salvarFilme: FAB para adicionar um novo filme
        binding.fabAddFilme.setOnClickListener {
            showFilmeFormDialog(null)
        }
    }

    private fun setupObservers() {
        // listaFilmes: Observa o LiveData para atualizar a UI
        viewModel.listaFilmes.observe(this) { filmes ->
            adapter.submitList(filmes)
        }
    }

    private fun showFilmeFormDialog(filme: Filme?) {
        val isEditing = filme != null
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_filme_form, null)

        val editTitulo = dialogView.findViewById<EditText>(R.id.edit_titulo)
        val editGenero = dialogView.findViewById<EditText>(R.id.edit_genero)
        val editAno = dialogView.findViewById<EditText>(R.id.edit_ano)

        if (isEditing) {
            editTitulo.setText(filme!!.titulo)
            editGenero.setText(filme.genero)
            editAno.setText(filme.anoLancamento.toString())
        }

        AlertDialog.Builder(this)
            .setTitle(if (isEditing) "Editar Filme" else "Adicionar Novo Filme")
            .setView(dialogView)
            .setPositiveButton(if (isEditing) "Atualizar" else "Salvar") { _, _ ->
                val titulo = editTitulo.text.toString().trim()
                val genero = editGenero.text.toString().trim()
                val ano = editAno.text.toString().toIntOrNull()

                if (titulo.isNotEmpty() && genero.isNotEmpty() && ano != null && ano > 1800) {
                    val filmeSalvar = Filme(
                        id = filme?.id ?: 0,
                        titulo = titulo,
                        genero = genero,
                        anoLancamento = ano
                    )
                    // salvarFilme / atualizarFilme
                    viewModel.salvarOuAtualizarFilme(filmeSalvar)
                    val mensagem = if (isEditing) "Filme atualizado!" else "Filme salvo!"
                    Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Preencha todos os campos corretamente.", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}