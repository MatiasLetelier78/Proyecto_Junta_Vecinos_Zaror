package com.example.androidexample.ui.ui.Screebs

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidexample.data.Model.Movimiento
import com.example.androidexample.ui.ui.components.CampoTexto
import com.example.androidexample.ui.ui.components.EstadoVacio
import com.example.androidexample.ui.ui.components.ImagenUri
import com.example.androidexample.util.Sesion
import com.example.androidexample.viewmodel.AppViewModelFactory
import com.example.androidexample.viewmodel.FinanzasViewModel
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.text.input.KeyboardType
import com.example.androidexample.ui.ui.components.BannerError
import com.example.androidexample.util.Validadores
import com.example.androidexample.viewmodel.IndicadoresViewModel
import com.example.androidexample.viewmodel.IndicadoresUiState

private enum class FiltroMov(val titulo: String, val tipo: String?) {
    TODOS("Todos", null),
    INGRESOS("Ingresos", "INGRESO"),
    GASTOS("Gastos", "GASTO")
}

private fun pesos(valor: Int): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(valor)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransparenciaScreen(
    onVolver: () -> Unit,
    vm: FinanzasViewModel = viewModel(factory = AppViewModelFactory(LocalContext.current)),
    ind: IndicadoresViewModel = viewModel(factory = AppViewModelFactory(LocalContext.current))
) {
    val ingresos by vm.ingresos.collectAsState()
    val gastos by vm.gastos.collectAsState()
    val saldo by vm.saldo.collectAsState()
    val busqueda by vm.busqueda.collectAsState()
    val movimientos by vm.movimientos.collectAsState()   // ya viene filtrada por el buscador
    val error by vm.error.collectAsState()
    val indicadores by ind.estado.collectAsState()
    val esTesorero = Sesion.usuario?.rol == "TESORERIA"

    val filtros = FiltroMov.entries
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var boleta by remember { mutableStateOf<Movimiento?>(null) }
    var aEditar by remember { mutableStateOf<Movimiento?>(null) }
    var aEliminar by remember { mutableStateOf<Movimiento?>(null) }

    val lista = movimientos.filter { filtros[tab].tipo == null || it.tipo == filtros[tab].tipo }

    // Barra animada: qué parte de los ingresos se ha gastado
    val proporcion = if (ingresos > 0) (gastos.toFloat() / ingresos).coerceIn(0f, 1f) else 0f
    val proporcionAnimada by animateFloatAsState(proporcion, tween(600), label = "proporcion")

    // Diálogo con la foto de la boleta
    boleta?.let { m ->
        AlertDialog(
            onDismissRequest = { boleta = null },
            icon = { Icon(Icons.Filled.Receipt, contentDescription = null) },
            title = { Text(m.descripcion) },
            text = {
                ImagenUri(
                    uri = m.comprobante ?: "",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            },
            confirmButton = { TextButton(onClick = { boleta = null }) { Text("Cerrar") } }
        )
    }

    // Diálogo: editar movimiento (UPDATE en finanzas-service)
    aEditar?.let { m ->
        var desc by remember(m.id) { mutableStateOf(m.descripcion) }
        var monto by remember(m.id) { mutableStateOf(m.monto.toString()) }
        val errDesc = Validadores.descripcion(desc)
        val errMonto = Validadores.monto(monto)
        AlertDialog(
            onDismissRequest = { aEditar = null },
            title = { Text("Editar movimiento") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoTexto(desc, { desc = it }, "Descripción", errDesc)
                    CampoTexto(monto, { monto = it }, "Monto (CLP)", errMonto, teclado = KeyboardType.Number)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = errDesc == null && errMonto == null,
                    onClick = {
                        vm.actualizar(m.copy(descripcion = desc.trim(), monto = monto.toInt()))
                        aEditar = null
                    }
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { aEditar = null }) { Text("Cancelar") } }
        )
    }

    // Diálogo: eliminar movimiento (DELETE en finanzas-service)
    aEliminar?.let { m ->
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            title = { Text("¿Eliminar movimiento?") },
            text = { Text("${m.descripcion} · ${pesos(m.monto)}") },
            confirmButton = {
                TextButton(onClick = { vm.eliminar(m); aEliminar = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { aEliminar = null }) { Text("Cancelar") } }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("Transparencia") },
                windowInsets = WindowInsets(0, 0, 0, 0),
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.cargar(); ind.cargar() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { BannerError(error) }

            // Resumen
            item {
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Saldo disponible", style = MaterialTheme.typography.labelLarge)
                        Text(pesos(saldo), style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Ingresos", style = MaterialTheme.typography.labelMedium)
                                Text(pesos(ingresos), style = MaterialTheme.typography.titleMedium)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Gastos", style = MaterialTheme.typography.labelMedium)
                                Text(pesos(gastos), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Gastos: ${(proporcion * 100).toInt()}% de los ingresos",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { proporcionAnimada },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // API externa: indicadores económicos (no interfiere con los datos propios)
            item { TarjetaIndicadores(indicadores, saldo, onActualizar = ind::cargar) }

            // Filtro dinámico: la lista se filtra mientras escribes
            item { CampoTexto(busqueda, vm::onBusqueda, "Buscar movimiento", null) }

            // Pestañas con contador (mismo estilo que Gestión de reservas)
            item {
                PrimaryTabRow(selectedTabIndex = tab) {
                    filtros.forEachIndexed { i, f ->
                        val cantidad = movimientos.count { f.tipo == null || it.tipo == f.tipo }
                        Tab(
                            selected = tab == i,
                            onClick = { tab = i },
                            text = { Text("${f.titulo} ($cantidad)") }
                        )
                    }
                }
            }

            if (lista.isEmpty()) {
                item {
                    EstadoVacio(
                        icono = Icons.Filled.SearchOff,
                        mensaje = if (busqueda.isBlank()) "No hay movimientos ${filtros[tab].titulo.lowercase()}"
                        else "Sin resultados para \"$busqueda\"",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                items(lista, key = { it.id }) { m ->
                    TarjetaMovimiento(
                        m = m,
                        puedeVerBoleta = Sesion.usuario?.rol in listOf("TESORERIA", "SECRETARIA"),
                        onVerBoleta = { boleta = m },
                        puedeEditar = esTesorero,
                        onEditar = { aEditar = m },
                        onEliminar = { aEliminar = m },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaMovimiento(
    m: Movimiento,
    puedeVerBoleta: Boolean,
    onVerBoleta: () -> Unit,
    puedeEditar: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esIngreso = m.tipo == "INGRESO"
    val tinte = if (esIngreso) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error

    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (esIngreso) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                    contentDescription = if (esIngreso) "Ingreso" else "Gasto",
                    tint = tinte
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(m.descripcion, style = MaterialTheme.typography.titleMedium)
                    Text(m.fecha, style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    (if (esIngreso) "+" else "-") + pesos(m.monto),
                    style = MaterialTheme.typography.titleMedium,
                    color = tinte
                )
            }

            if (m.comprobante != null && puedeVerBoleta) {
                AssistChip(
                    onClick = onVerBoleta,
                    label = { Text("Ver boleta") },
                    leadingIcon = { Icon(Icons.Filled.Receipt, contentDescription = null) }
                )
            }

            // Solo tesorería puede editar o eliminar
            if (puedeEditar) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar movimiento")
                    }
                    IconButton(onClick = onEliminar) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Eliminar movimiento",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

private fun decimales(v: Double, locale: Locale = Locale.forLanguageTag("es-CL")): String =
    NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(v)

/** Tarjeta que muestra datos de la API externa mindicador.cl */
@Composable
private fun TarjetaIndicadores(
    estado: IndicadoresUiState,
    saldo: Int,
    onActualizar: () -> Unit
) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Referencia económica (mindicador.cl)", style = MaterialTheme.typography.titleSmall)
            when {
                estado.cargando -> Text("Cargando indicadores...", style = MaterialTheme.typography.bodyMedium)
                estado.error != null -> {
                    Text(
                        "No se pudieron cargar los indicadores",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = onActualizar) { Text("Reintentar") }
                }
                else -> {
                    val dolar = estado.dolar
                    estado.uf?.let { Text("UF: \$${decimales(it)}", style = MaterialTheme.typography.bodyMedium) }
                    if (dolar != null) {
                        Text("Dólar: \$${decimales(dolar)}", style = MaterialTheme.typography.bodyMedium)
                        if (dolar > 0) {
                            Text(
                                "Saldo ≈ US\$ ${decimales(saldo / dolar, Locale.US)}",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                    estado.euro?.let { Text("Euro: \$${decimales(it)}", style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}
