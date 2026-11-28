package com.example.myapplication.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.AlmacenamientoLocal
import com.example.myapplication.data.model.CotizacionItem
import com.example.myapplication.data.model.CotizacionEstado
import com.example.myapplication.data.remote.CotizacionRequest
import com.example.myapplication.data.remote.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CotizacionViewModel(application: Application) : AndroidViewModel(application) {

    private val context = getApplication<Application>().applicationContext
    private val api = RetrofitInstance.api

    private val _uiState = MutableStateFlow(
        CotizacionEstado(items = AlmacenamientoLocal.obtenerCotizaciones(context))
    )
    val uiState: StateFlow<CotizacionEstado> = _uiState.asStateFlow()

    init {
        cargarCotizacionesDesdeApi()
    }

    fun cargarCotizacionesDesdeApi() {
        viewModelScope.launch {
            try {
                val response = api.obtenerCotizaciones()
                if (response.isSuccessful) {
                    val itemsRemotos = response.body().orEmpty()
                    AlmacenamientoLocal.guardarCotizaciones(context, itemsRemotos)
                    _uiState.update { it.copy(items = itemsRemotos) }
                }
            } catch (_: Exception) {
                // Si no hay conexión, se mantienen los datos locales ya cargados
            }
        }
    }

    fun cambiarMoneda(nuevaMoneda: String) {
        _uiState.update { it.copy(moneda = nuevaMoneda) }
    }

    fun agregarProducto(
        descripcion: String,
        precio: Double,
        cantidad: Int = 1,
        NombreCliente: String
    ) {
        val clienteLimpio = NombreCliente.ifBlank { "Cliente General" }
        val nuevoItem = CotizacionItem(descripcion, precio, cantidad, clienteLimpio)

        val listaActualizada = _uiState.value.items + nuevoItem
        AlmacenamientoLocal.guardarCotizaciones(context, listaActualizada)
        _uiState.update { it.copy(items = listaActualizada) }

        // Enviar el nuevo producto a la API -> MySQL (XAMPP)
        viewModelScope.launch {
            try {
                val subtotal = calcularSubtotal()
                val impuesto = calcularImpuesto()
                val total = calcularTotalFinal()
                val request = CotizacionRequest(
                    tenantId = "empresa",
                    moneda = _uiState.value.moneda,
                    items = listOf(nuevoItem),
                    subtotal = subtotal,
                    impuesto = impuesto,
                    total = total
                )
                val response = api.guardarCotizacion(request)
                if (response.isSuccessful) {
                    cargarCotizacionesDesdeApi()
                }
            } catch (_: Exception) {
                // Queda guardado localmente si falla la red
            }
        }
    }

    fun calcularSubtotal(): Double {
        return _uiState.value.items.sumOf { it.precio * it.cantidad }
    }

    fun calcularImpuesto(): Double {
        return calcularSubtotal() * 0.19
    }

    fun calcularTotalFinal(): Double {
        return calcularSubtotal() + calcularImpuesto()
    }

    fun eliminarProducto(descripcion: String) {
        _uiState.update { estadoActual ->
            val nuevaLista = estadoActual.items.filterNot { it.descripcion == descripcion }
            AlmacenamientoLocal.guardarCotizaciones(context, nuevaLista)
            estadoActual.copy(items = nuevaLista)
        }
    }
}