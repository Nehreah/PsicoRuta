package com.renea.psicologiauv.aplicacion

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.renea.psicologiauv.data.Descargas
import com.renea.psicologiauv.data.ImportadorNotas
import com.renea.psicologiauv.data.ImprimirPDF
import com.renea.psicologiauv.data.PreferenciasApp
import com.renea.psicologiauv.data.RepositorioHorarios
import com.renea.psicologiauv.data.RepositorioTareas
import com.renea.psicologiauv.data.Serializador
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
    }

    fun reintentarPerfil() { viewModelScope.launch { perfil.cargar() } }
    fun reintentarAgenda() { viewModelScope.launch { agenda.cargar() } }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass == SesionApp::class.java)
            val json = Serializador(context)
            val descargas = Descargas(context)
            val catalogo by lazy { RepositorioHorarios.cargarCatalogo(context) }
            val perfil = PerfilAcademico(json) { estudiante, semestre ->
                catalogo?.let { RepositorioHorarios.horarioDelSemestre(estudiante, semestre, it) }
            }
            return SesionApp(
                perfil,
                AgendaLocal(RepositorioTareas(context)),
                DocumentosAcademicos(json, ImportadorNotas(context), descargas, ImprimirPDF(descargas)),
                PreferenciasApp(context)
            ) as T
        }
    }
}
