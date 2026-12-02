package com.example.androidexample.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.data.Repository.IndicadoresRepository
import com.example.androidexample.util.llamarApi
import com.example.androidexample.util.mensajeRed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IndicadoresUiState(
    val cargando: Boolean = false,
    val dolar: Double? = null,
    val uf: Double? = null,
    val euro: Double? = null,
    val error: String? = null
)

/** Maneja la API externa (mindicador.cl). Es independiente de los microservicios propios. */
class IndicadoresViewModel(private val repo: IndicadoresRepository) : ViewModel() {
    private val _estado = MutableStateFlow(IndicadoresUiState())
    val estado: StateFlow<IndicadoresUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            llamarApi { repo.obtener() }
                .onSuccess { r ->
                    _estado.value = IndicadoresUiState(
                        cargando = false,
                        dolar = r.dolar?.valor,
                        uf = r.uf?.valor,
                        euro = r.euro?.valor
                    )
                }
                .onFailure { e ->
                    _estado.update { it.copy(cargando = false, error = e.mensajeRed()) }
                }
        }
    }
}
