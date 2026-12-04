package com.example.myapplication.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.AlmacenamientoLocal
import com.example.myapplication.data.model.CotizacionItem
import com.example.myapplication.data.model.CotizacionEstado
import com.example.myapplication.data.model.ConversorMoneda
import com.example.myapplication.data.remote.CotizacionRequest
import com.example.myapplication.data.remote.IndicadoresInstance
import com.example.myapplication.data.remote.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CotizacionViewModel(application: Application) : AndroidViewModel(application) {

    private val context = getApplication<Application>().applicationContext
    private val api = RetrofitInstance.api
    // API externa mindicador.cl (valor de la UF y del dólar)
    private val indicadoresApi = IndicadoresInstance.api

    private val _uiState = MutableStateFlow(
        CotizacionEstado(items = AlmacenamientoLocal.obtenerCotizaciones(context))
    )
    val uiState: StateFlow<CotizacionEstado> = _uiState.asStateFlow()

    init {
        cargarCotizacionesDesdeApi()
        cargarIndicadores()
    }

    /** Consulta la API externa mindicador.cl y guarda el valor de la UF y del dólar en el estado. */
    fun cargarIndicadores() {
        _uiState.update { it.copy(cargandoIndicadores = true, errorIndicadores = null) }
        viewModelScope.launch {
            try {
                val indicadores = indicadoresApi.obtenerIndicadores()
                _uiState.update {
                    it.copy(
                        valorUf = indicadores.uf?.valor,
                        valorDolar = indicadores.dolar?.valor,
                        cargandoIndicadores = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargandoIndicadores = false,
                        errorIndicadores = "No se pudieron cargar la UF y el dólar"
                    )
                }
            }
        }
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

    /** Total final convertido a la moneda elegida (null si aún no hay valor de UF o dólar). */
    fun calcularTotalEnMonedaSeleccionada(): Double? {
        val estado = _uiState.value
        return ConversorMoneda.convertir(calcularTotalFinal(), estado.moneda, estado.valorUf, estado.valorDolar)
    }

    fun eliminarProducto(item: CotizacionItem) {
        // 1) Se quita de la pantalla y del almacenamiento local al instante.
        //    Si tiene id se borra solo esa fila (antes se borraban todas las de igual descripción).
        _uiState.update { estadoActual ->
            val nuevaLista = if (item.id != null) {
                estadoActual.items.filterNot { it.id == item.id }
            } else {
                estadoActual.items - item
            }
            AlmacenamientoLocal.guardarCotizaciones(context, nuevaLista)
            estadoActual.copy(items = nuevaLista)
        }

        // 2) Se elimina de la base de datos (MySQL) a través de la API.
        val id = item.id ?: return  // nunca llegó al servidor: no hay nada que borrar allá
        viewModelScope.launch {
            try {
                api.eliminarCotizacion(id)
            } catch (_: Exception) {
                // Sin conexión: no se pudo borrar en el servidor
            }
            // Se recarga la lista real del servidor; si el borrado falló, el ítem vuelve a aparecer
            cargarCotizacionesDesdeApi()
        }
    }
}