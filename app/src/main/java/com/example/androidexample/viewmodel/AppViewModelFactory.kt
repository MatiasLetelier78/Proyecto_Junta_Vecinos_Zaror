package com.example.androidexample.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.androidexample.data.Remote.RetrofitClient
import com.example.androidexample.data.Repository.IndicadoresRepository
import com.example.androidexample.data.Repository.MovimientoRepo
import com.example.androidexample.data.Repository.ReservaRepository
import com.example.androidexample.data.Repository.UsuariosRepository

@Suppress("UNUSED_PARAMETER")
class AppViewModelFactory(context: Context) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) ->
            AuthViewModel(UsuariosRepository(RetrofitClient.usuarios))
        modelClass.isAssignableFrom(ReservaViewModel::class.java) ->
            ReservaViewModel(ReservaRepository(RetrofitClient.reservas))
        modelClass.isAssignableFrom(FinanzasViewModel::class.java) ->
            FinanzasViewModel(MovimientoRepo(RetrofitClient.finanzas))
        modelClass.isAssignableFrom(IndicadoresViewModel::class.java) ->
            IndicadoresViewModel(IndicadoresRepository(RetrofitClient.indicadores))
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    } as T
}
