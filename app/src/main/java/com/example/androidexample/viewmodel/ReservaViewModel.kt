package com.example.androidexample.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.data.Model.Reserva
import com.example.androidexample.data.Repository.ReservaRepository
import com.example.androidexample.util.Validadores
import com.example.androidexample.util.llamarApi
import com.example.androidexample.util.mensajeRed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReservaUiState(
    val fecha: String = "",
    val hora: String = "",
    val personas: String = "",
    val motivo: String = "",
    val usaCocina: Boolean = false,
    val recordatorio: Boolean = true,
    val errorFecha: String? = null,
    val errorHora: String? = null,
    val errorPersonas: String? = null,
    val errorMotivo: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val guardada: Boolean = false
)

class ReservaViewModel(private val repo: ReservaRepository) : ViewModel() {
    private val _form = MutableStateFlow(ReservaUiState())
    val form = _form.asStateFlow()

    // Lista de reservas traída desde reservas-service
    private val _todas = MutableStateFlow<List<Reserva>>(emptyList())
    val todas: StateFlow<List<Reserva>> = _todas.asStateFlow()

    // Error de red/servidor para mostrar en las listas
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        cargar()
    }

    /** READ: vuelve a pedir las reservas al microservicio. */
    fun cargar() {
        viewModelScope.launch {
            llamarApi { repo.listar() }
                .onSuccess { _todas.value = it; _error.value = null }
                .onFailure { _error.value = it.mensajeRed() }
        }
    }

    fun deUsuario(id: Int): Flow<List<Reserva>> =
        _todas.map { lista -> lista.filter { it.usuarioId == id } }

    fun onFecha(v: String) = _form.update {
        it.copy(fecha = v, errorFecha = Validadores.fecha(v))
    }
    fun onHora(v: String) = _form.update {
        it.copy(hora = v, errorHora = Validadores.hora(v))
    }
    fun onPersonas(v: String) = _form.update {
        it.copy(personas = v, errorPersonas = Validadores.cantidadPersonas(v))
    }
    fun onMotivo(v: String) = _form.update {
        it.copy(motivo = v, errorMotivo = Validadores.motivo(v))
    }
    fun onUsaCocina(v: Boolean) = _form.update {
        it.copy(usaCocina = v)
    }
    fun onRecordatorio(v: Boolean) = _form.update {
        it.copy(recordatorio = v)
    }

    /** CREATE: envía la solicitud al microservicio. */
    fun crear(usuarioId: Int) {
        val s = _form.value
        val eF = Validadores.fecha(s.fecha)
        val eH = Validadores.hora(s.hora)
        val eP = Validadores.cantidadPersonas(s.personas)
        val eM = Validadores.motivo(s.motivo)
        if (listOf(eF, eH, eP, eM).any { it != null }) {
            _form.update {
                it.copy(errorFecha = eF, errorHora = eH, errorPersonas = eP, errorMotivo = eM)
            }
            return
        }
        viewModelScope.launch {
            _form.update { it.copy(cargando = true, errorGeneral = null) }

            val resultado = llamarApi {
                if (repo.fechaOcupada(s.fecha)) {
                    false
                } else {
                    repo.crear(
                        Reserva(
                            usuarioId = usuarioId,
                            fecha = s.fecha,
                            horaInicio = s.hora,
                            cantidadPersonas = s.personas.toInt(),
                            motivo = s.motivo.trim(),
                            usaCocina = s.usaCocina,
                            requireRecordatorio = s.recordatorio
                        )
                    )
                    true
                }
            }

            resultado
                .onSuccess { creada ->
                    _form.update {
                        if (creada) it.copy(cargando = false, guardada = true)
                        else it.copy(
                            cargando = false,
                            errorGeneral = "Esa fecha ya tiene una reserva aprobada"
                        )
                    }
                }
                .onFailure { e ->
                    _form.update { it.copy(cargando = false, errorGeneral = e.mensajeRed()) }
                }
        }
    }

    fun limpiar() { _form.value = ReservaUiState() }

    /** UPDATE: la secretaría aprueba (si la fecha está libre). */
    fun aprobar(reserva: Reserva, onResultado: (aprobada: Boolean) -> Unit) {
        viewModelScope.launch {
            llamarApi {
                if (repo.fechaOcupada(reserva.fecha)) {
                    false
                } else {
                    repo.aprobar(reserva.id)
                    true
                }
            }
                .onSuccess { aprobada ->
                    if (aprobada) cargar()
                    onResultado(aprobada)
                }
                .onFailure { _error.value = it.mensajeRed() }
        }
    }

    /** UPDATE: la secretaría rechaza. */
    fun rechazar(reserva: Reserva) {
        viewModelScope.launch {
            llamarApi { repo.rechazar(reserva.id) }
                .onSuccess { cargar() }
                .onFailure { _error.value = it.mensajeRed() }
        }
    }

    /** DELETE: el vecino cancela su solicitud. */
    fun cancelar(reserva: Reserva) {
        viewModelScope.launch {
            llamarApi { repo.eliminar(reserva.id) }
                .onSuccess { cargar() }
                .onFailure { _error.value = it.mensajeRed() }
        }
    }
}
