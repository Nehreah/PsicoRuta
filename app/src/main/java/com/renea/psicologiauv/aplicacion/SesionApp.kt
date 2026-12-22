package com.renea.psicologiauv.aplicacion

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.renea.psicologiauv.data.AlmacenPdfSiraLocal
import com.renea.psicologiauv.data.CatalogoHorarioResultado
import com.renea.psicologiauv.data.Descargas
import com.renea.psicologiauv.data.ImportadorNotas
import com.renea.psicologiauv.data.ImprimirPDF
import com.renea.psicologiauv.data.PreferenciasApp
import com.renea.psicologiauv.data.RepositorioHorarios
import com.renea.psicologiauv.data.RepositorioTareas
import com.renea.psicologiauv.data.Serializador
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch

internal class SesionApp(
    val perfil: PerfilAcademico,
    val agenda: AgendaLocal,
    val documentos: DocumentosAcademicos,
    val preferencias: PreferenciasApp
) : ViewModel() {
    val sira = FlujoSira(documentos, perfil, viewModelScope)

    init {
        reintentarPerfil()
        reintentarAgenda()
        viewModelScope.launch {
            perfil.estado
                .mapNotNull { (it as? EstadoPerfil.Disponible)?.estudiante?.codigo }
                .distinctUntilChanged()
                .collect { codigo -> agenda.cambiarPerfil(codigo) }
        }
    }

    fun reintentarPerfil() { viewModelScope.launch { perfil.cargar() } }
    fun reintentarAgenda() { viewModelScope.launch { agenda.cargar() } }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass == SesionApp::class.java)
            val json = Serializador(context)
            val descargas = Descargas(context)
            val lector = ImportadorNotas(context)
            val almacenPdf = AlmacenPdfSiraLocal(context, lector)
            var catalogoValido: CatalogoHorarioResultado? = null
            fun obtenerCatalogo(): CatalogoHorarioResultado {
                catalogoValido?.let { return it }
                val cargado = RepositorioHorarios.cargarCatalogoDetallado(context)
                if (cargado.legible) catalogoValido = cargado
                return cargado
            }
            val perfil = PerfilAcademico(
                almacen = json,
                almacenPdf = almacenPdf,
                resolverPendientes = { estudiante, semestre ->
                    val cat = obtenerCatalogo()
                    if (cat.legible) RepositorioHorarios.horarioDelSemestre(estudiante, semestre, cat.pendientes)
                    else emptyList()
                }
            ) { estudiante, semestre ->
                val cat = obtenerCatalogo()
                if (cat.legible) RepositorioHorarios.horarioDelSemestre(estudiante, semestre, cat.sesiones) else null
            }
            return SesionApp(
                perfil,
                AgendaLocal(RepositorioTareas(context)),
                DocumentosAcademicos(json, lector, descargas, ImprimirPDF(descargas), almacenPdf, context),
                PreferenciasApp(context)
            ) as T
        }
    }
}
