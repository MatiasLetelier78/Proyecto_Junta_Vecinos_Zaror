package com.example.androidexample.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.data.Model.Movimiento
import com.example.androidexample.data.Repository.MovimientoRepo
import com.example.androidexample.util.Validadores
import com.example.androidexample.util.llamarApi
import com.example.androidexample.util.mensajeRed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MovimientoUiState(
    val tipo: String = "INGRESO",
    val descripcion: String = "",
    val monto: String = "",
    val fecha: String = "",
    val comprobanteUri: String? = null,
    val errorDescripcion: String? = null,
    val errorMonto: String? = null,
    val errorFecha: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val guardado: Boolean = false
)

class FinanzasViewModel(private val repo: MovimientoRepo) : ViewModel() {
    private val _form = MutableStateFlow(MovimientoUiState())
    val form = _form.asStateFlow()

    // Movimientos traídos desde finanzas-service
    private val _lista = MutableStateFlow<List<Movimiento>>(emptyList())

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Buscador: la lista se filtra mientras el usuario escribe
    private val _busqueda = MutableStateFlow("")
    val busqueda = _busqueda.asStateFlow()
    fun onBusqueda(v: String) { _busqueda.value = v }

    val movimientos: StateFlow<List<Movimiento>> =
        combine(_lista, _busqueda) { lista, q ->
            if (q.isBlank()) lista else lista.filter { it.descripcion.contains(q, ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val ingresos: StateFlow<Int> = _lista
        .map { l -> l.filter { it.tipo == "INGRESO" }.sumOf { it.monto } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val gastos: StateFlow<Int> = _lista
        .map { l -> l.filter { it.tipo == "GASTO" }.sumOf { it.monto } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val saldo: StateFlow<Int> = combine(ingresos, gastos) { i, g -> i - g }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    init {
        cargar()
    }

    /** READ: vuelve a pedir los movimientos al microservicio. */
    fun cargar() {
        viewModelScope.launch {
            llamarApi { repo.listar() }
                .onSuccess { _lista.value = it; _error.value = null }
                .onFailure { _error.value = it.mensajeRed() }
        }
    }

    fun onTipo(v: String) = _form.update { it.copy(tipo = v) }
    fun onDescripcion(v: String) = _form.update { it.copy(descripcion = v, errorDescripcion = Validadores.descripcion(v)) }
    fun onMonto(v: String) = _form.update { it.copy(monto = v, errorMonto = Validadores.monto(v)) }
    fun onFecha(v: String) = _form.update { it.copy(fecha = v, errorFecha = Validadores.fechaMovimiento(v)) }
    fun onComprobante(uri: String?) = _form.update { it.copy(comprobanteUri = uri) }

    /** CREATE */
    fun guardar() {
        val s = _form.value
        val eD = Validadores.descripcion(s.descripcion)
        val eM = Validadores.monto(s.monto)
        val eF = Validadores.fechaMovimiento(s.fecha)

        if (listOf(eD, eM, eF).any { it != null }) {
            _form.update { it.copy(errorDescripcion = eD, errorMonto = eM, errorFecha = eF) }
            return
        }
        viewModelScope.launch {
            _form.update { it.copy(cargando = true, errorGeneral = null) }
            llamarApi {
                repo.registrar(
                    Movimiento(
                        tipo = s.tipo,
                        descripcion = s.descripcion.trim(),
                        monto = s.monto.toInt(),
                        fecha = s.fecha,
                        comprobante = s.comprobanteUri
                    )
                )
            }
                .onSuccess { _form.update { it.copy(cargando = false, guardado = true) } }
                .onFailure { e -> _form.update { it.copy(cargando = false, errorGeneral = e.mensajeRed()) } }
        }
    }

    /** UPDATE */
    fun actualizar(movimiento: Movimiento) {
        viewModelScope.launch {
            llamarApi { repo.actualizar(movimiento) }
                .onSuccess { cargar() }
                .onFailure { _error.value = it.mensajeRed() }
        }
    }

    /** DELETE */
    fun eliminar(movimiento: Movimiento) {
        viewModelScope.launch {
            llamarApi { repo.eliminar(movimiento.id) }
                .onSuccess { cargar() }
                .onFailure { _error.value = it.mensajeRed() }
        }
    }

    fun limpiar() { _form.value = MovimientoUiState() }
}
