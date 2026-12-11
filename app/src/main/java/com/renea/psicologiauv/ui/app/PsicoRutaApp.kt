package com.renea.psicologiauv.ui.app

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.renea.psicologiauv.R
import com.renea.psicologiauv.aplicacion.*
import com.renea.psicologiauv.data.AjustesApp
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.EdicionMateria
import com.renea.psicologiauv.model.NotaImportada
import com.renea.psicologiauv.model.agregarComplemento
import com.renea.psicologiauv.model.editarMateria
import com.renea.psicologiauv.ui.agenda.*
import com.renea.psicologiauv.ui.avance.PantallaAvance
import com.renea.psicologiauv.ui.common.*
import com.renea.psicologiauv.ui.documentos.*
import com.renea.psicologiauv.ui.grado.*
import com.renea.psicologiauv.ui.inicio.*
import com.renea.psicologiauv.ui.pensum.PantallaIdiomas
import com.renea.psicologiauv.ui.pensum.PantallaPensum
import com.renea.psicologiauv.ui.practicas.PantallaPracticas
import com.renea.psicologiauv.ui.practicas.PantallaPracticasIntro
import com.renea.psicologiauv.ui.recursos.*
import kotlinx.serialization.Serializable

@Serializable private data object Inicio
@Serializable private data object Pensum
@Serializable private data object Avance
@Serializable private data object Mas

private enum class Pestana(val ruta: Any, @get:StringRes val titulo: Int, val icono: ImageVector) {
    INICIO(Inicio, R.string.inicio, Icons.Filled.Home),
    PENSUM(Pensum, R.string.pensum, Icons.Filled.School),
    AVANCE(Avance, R.string.avance, Icons.AutoMirrored.Filled.TrendingUp),
    MAS(Mas, R.string.mas, Icons.Filled.MoreHoriz)
}

@Serializable
private enum class Seccion(@get:StringRes val titulo: Int) {
    PERFIL(R.string.configuracion),
    LINEA(R.string.linea_profesional),
    HORARIO(R.string.horario),
    TAREAS(R.string.tareas),
    PRACTICAS(R.string.practicas),
    EVALUAR(R.string.evaluacion_practicas),
    TRABAJO(R.string.trabajo_grado),
    REGLAMENTO(R.string.reglamento),
    GRADO(R.string.candidatura),
    IDIOMAS(R.string.idiomas),
    DATOS(R.string.datos_documentos),
    SIRA(R.string.importar_sira),
    RESPALDO(R.string.respaldo),
    INFORME(R.string.informe),
    CONSEJERIA(R.string.consejeria),
    AGRADECIMIENTOS(R.string.agradecimientos),
    ACERCA(R.string.acerca_de)
}

@Serializable
private data class Secundaria(val seccion: Seccion, val codigo: String? = null, val nombre: String? = null)

@Composable
internal fun PsicoRutaApp(
    sesion: SesionApp,
    ajustes: AjustesApp,
    estadoPerfil: EstadoPerfil,
    oscuro: Boolean,
    actualizaciones: ActualizacionesPlay
) {
    var importarInicial by rememberSaveable { mutableStateOf(false) }
    var recuperar by rememberSaveable { mutableStateOf(false) }
    val perfil = estadoPerfil as? EstadoPerfil.Disponible
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    when {
        !ajustes.avisoAceptado -> Marco(stringResource(R.string.app_name), actualizaciones) {
            AvisoInicial(sesion.preferencias::aceptarAviso)
        }
        recuperar -> Marco(stringResource(R.string.respaldo), actualizaciones, onVolver = {
            if (dispatcher != null) dispatcher.onBackPressed() else recuperar = false
        }) {
            PantallaRespaldo(perfil?.estudiante, sesion.documentos, sesion.perfil::restaurar) { recuperar = false }
        }
        perfil == null -> Marco(stringResource(R.string.app_name), actualizaciones) {
            RecuperarPerfil(estadoPerfil, sesion::reintentarPerfil, { recuperar = true }, sesion.perfil::restablecer)
        }
        ajustes.bienvenidaPendiente -> Marco(stringResource(R.string.app_name), actualizaciones) {
            Bienvenida(perfil.estudiante.linea, oscuro, { linea -> sesion.perfil.editar { it.cambiarLinea(linea) } }) { importar ->
                importarInicial = importar
                sesion.preferencias.finalizarBienvenida()
            }
        }
        else -> Navegacion(sesion, perfil, ajustes, oscuro, actualizaciones, importarInicial) { importarInicial = false }
    }
}

@Composable
private fun Navegacion(
    sesion: SesionApp,
    perfil: EstadoPerfil.Disponible,
    ajustes: AjustesApp,
    oscuro: Boolean,
    actualizaciones: ActualizacionesPlay,
    importarInicial: Boolean,
    importacionConsumida: () -> Unit
) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val destino = entrada?.destination
    val pestana = Pestana.entries.firstOrNull { destino?.hasRoute(it.ruta::class) == true }
    val secundaria = if (destino?.hasRoute<Secundaria>() == true) entrada?.toRoute<Secundaria>() else null
    val titulo = secundaria?.seccion?.titulo ?: pestana?.titulo ?: R.string.inicio
    val tareas by sesion.agenda.estado.collectAsStateWithLifecycle()
    val perfilActual by rememberUpdatedState(perfil)
    val ajustesActuales by rememberUpdatedState(ajustes)
    val oscuroActual by rememberUpdatedState(oscuro)
    val tareasActuales by rememberUpdatedState(tareas)
    val hoy = recordarDiaActual().fecha
    val tareasVigentes by rememberUpdatedState(
        (tareas as? EstadoTareas.Disponible)?.tareas?.count { !tareaVencida(it, hoy) }
    )
    val volver: () -> Unit = { nav.popBackStack() }
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    fun ir(seccion: Seccion, codigo: String? = null, nombre: String? = null) {
        val ruta = Secundaria(seccion, codigo, nombre)
        val actual = nav.currentBackStackEntry?.takeIf { it.destination.hasRoute<Secundaria>() }?.toRoute<Secundaria>()
        if (ruta != actual) nav.navigate(ruta)
    }
    fun principal(nueva: Pestana) {
        if (nav.currentDestination?.hasRoute(nueva.ruta::class) == true) return
        nav.navigate(nueva.ruta) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    suspend fun guardarMateria(materia: Asignatura, edicion: EdicionMateria) {
        sesion.perfil.editar { it.editarMateria(materia, edicion) }
    }
    suspend fun eliminarMateria(materia: Asignatura) {
        sesion.perfil.editar {
            val nuevo = it.eliminarComplemento(materia)
            require(nuevo !== it) { "El complemento cambió. Vuelve a abrirlo antes de eliminar." }
            nuevo
        }
    }
    suspend fun agregar(nombre: String, creditos: Int, codigo: String?, semestre: Int, nota: NotaImportada) {
        sesion.perfil.editar { it.agregarComplemento(nombre, creditos, codigo, semestre, nota) }
    }

    LaunchedEffect(importarInicial, destino) {
        if (importarInicial && destino != null) {
            ir(Seccion.SIRA)
            importacionConsumida()
        }
    }
    val adaptacion = currentWindowAdaptiveInfo()
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            if (secundaria == null) Pestana.entries.forEach { item ->
                item(
                    selected = item == pestana,
                    onClick = { principal(item) },
                    icon = { Icon(item.icono, contentDescription = null) },
                    label = { Text(stringResource(item.titulo)) }
                )
            }
        },
        layoutType = if (secundaria != null) NavigationSuiteType.None
        else NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptacion)
    ) {
        Marco(
            stringResource(titulo), actualizaciones,
            onVolver = if (secundaria != null) ({ dispatcher?.onBackPressed() ?: volver() }) else null
        ) {
            NavHost(navController = nav, startDestination = Inicio, modifier = Modifier.fillMaxSize()) {
                composable<Inicio> {
                    PantallaInicio(perfilActual.programa, perfilActual.estudiante, tareasVigentes, oscuroActual,
                        onPensum = { principal(Pestana.PENSUM) }, onAvance = { principal(Pestana.AVANCE) },
                        onPerfil = { ir(Seccion.PERFIL) }, onLinea = { ir(Seccion.LINEA) },
                        onHorario = { ir(Seccion.HORARIO) }, onTareas = { ir(Seccion.TAREAS) },
                        onSira = { ir(Seccion.SIRA) }, onGrado = { ir(Seccion.GRADO) },
                        onPracticas = { ir(Seccion.PRACTICAS) }, onTrabajoGrado = { ir(Seccion.TRABAJO) },
                        onConsejeria = { ir(Seccion.CONSEJERIA) }, onDatos = { ir(Seccion.DATOS) })
                }
                composable<Pensum> {
                    PantallaPensum(perfilActual.programa, ::guardarMateria, ::eliminarMateria, ::agregar,
                        { ir(Seccion.PRACTICAS) }, { ir(Seccion.TRABAJO) })
                }
                composable<Avance> {
                    PantallaAvance(perfilActual.programa,
                        cambiarSemestre = { numero, valor -> sesion.perfil.editar { it.cambiarEstadoSemestre(numero, valor) } },
                        onIdiomas = { ir(Seccion.IDIOMAS) }, onGrado = { ir(Seccion.GRADO) },
                        onInforme = { ir(Seccion.INFORME) })
                }
                composable<Mas> {
                    PantallaMas(
                        { ir(Seccion.HORARIO) }, { ir(Seccion.TAREAS) }, { ir(Seccion.PRACTICAS) },
                        { ir(Seccion.TRABAJO) }, { ir(Seccion.GRADO) }, { ir(Seccion.SIRA) },
                        { ir(Seccion.RESPALDO) }, { ir(Seccion.INFORME) }, { ir(Seccion.CONSEJERIA) },
                        { ir(Seccion.AGRADECIMIENTOS) }, { ir(Seccion.ACERCA) }, { ir(Seccion.PERFIL) }
                    )
                }
                composable<Secundaria> { entradaSecundaria ->
                    val ruta = entradaSecundaria.toRoute<Secundaria>()
                    val estudiante = perfilActual.estudiante
                    val programa = perfilActual.programa
                    when (ruta.seccion) {
                        Seccion.PERFIL -> Configuracion(
                            estudiante, ajustesActuales, sesion.preferencias::elegirTema, sesion.preferencias::temaNeutro,
                            guardarPerfil = { nombre, codigo, linea ->
                                sesion.perfil.editar { it.copy(nombre = nombre, codigo = codigo, linea = linea) }
                            },
                            restablecer = sesion.perfil::restablecer,
                            onRespaldo = { ir(Seccion.RESPALDO) }, onVolver = volver
                        )
                        Seccion.LINEA -> SelectorLineaActual(estudiante.linea, { linea ->
                            sesion.perfil.editar { it.cambiarLinea(linea) }
                        }, volver)
                        Seccion.HORARIO -> PantallaHorario(estudiante, programa.semestreEnCurso(), { ir(Seccion.SIRA) }) { clase ->
                            ir(Seccion.TAREAS, clase.codigo, clase.nombreAsignatura)
                        }
                        Seccion.TAREAS -> PantallaTareas(tareasActuales, estudiante.horario, ruta.codigo, ruta.nombre,
                            sesion::reintentarAgenda, sesion.agenda::guardar, sesion.agenda::eliminar)
                        Seccion.PRACTICAS -> PantallaPracticasIntro(programa) { ir(Seccion.EVALUAR) }
                        Seccion.EVALUAR -> PantallaPracticas(programa, ::guardarMateria)
                        Seccion.TRABAJO -> PantallaTrabajoGrado(programa) { ir(Seccion.REGLAMENTO) }
                        Seccion.REGLAMENTO -> PantallaReglamentoTrabajoGrado()
                        Seccion.GRADO -> PantallaGrado(programa, { principal(Pestana.PENSUM) },
                            { principal(Pestana.AVANCE) }, { ir(Seccion.IDIOMAS) }, { ir(Seccion.CONSEJERIA) })
                        Seccion.IDIOMAS -> PantallaIdiomas(programa, ::guardarMateria)
                        Seccion.DATOS -> Pagina {
                            FilaAccion(stringResource(R.string.importar_sira), "Notas, créditos y grupos", Icons.Filled.FileDownload) { ir(Seccion.SIRA) }
                            FilaAccion(stringResource(R.string.respaldo), "Exporta o restaura el perfil", Icons.Filled.Save) { ir(Seccion.RESPALDO) }
                            FilaAccion(stringResource(R.string.informe), "Genera el informe de avance", Icons.Filled.PictureAsPdf) { ir(Seccion.INFORME) }
                        }
                        Seccion.SIRA -> PantallaSira(sesion.sira, sesion.documentos.carpetaInicial(), volver)
                        Seccion.RESPALDO -> PantallaRespaldo(estudiante, sesion.documentos, sesion.perfil::restaurar, volver)
                        Seccion.INFORME -> PantallaInforme(programa, sesion.documentos, volver)
                        Seccion.CONSEJERIA -> PantallaConsejeria()
                        Seccion.AGRADECIMIENTOS -> PantallaAgradecimientos()
                        Seccion.ACERCA -> PantallaAcercaDe()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Marco(
    titulo: String,
    actualizaciones: ActualizacionesPlay,
    onVolver: (() -> Unit)? = null,
    contenido: @Composable () -> Unit
) {
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(titulo, Modifier.semantics { heading() }) },
                    navigationIcon = {
                        if (onVolver != null) IconButton(onVolver) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.volver))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
                AvisoActualizacion(actualizaciones)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) { contenido() }
    }
}

@Composable
private fun RecuperarPerfil(
    estado: EstadoPerfil, reintentar: () -> Unit, restaurar: () -> Unit, restablecer: suspend () -> Unit
) {
    val operacion = recordarOperacion()
    var confirmar by rememberSaveable { mutableStateOf(false) }
    Pagina {
        if (estado == EstadoPerfil.Cargando) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            TextoSecundario("Cargando tu perfil…")
        } else {
            MensajeEstado("No se pudo leer el perfil", "Puedes reintentar, restaurar una copia JSON o volver al pénsum inicial.")
            Button(reintentar, enabled = !operacion.ocupada) { Text("Reintentar") }
            OutlinedButton(restaurar, enabled = !operacion.ocupada) { Text("Restaurar desde JSON") }
            TextButton({ confirmar = true }, enabled = !operacion.ocupada) { Text("Restablecer perfil") }
            AvisoError(operacion.error)
        }
    }
    if (confirmar) Confirmacion("¿Restablecer el perfil?", "El archivo actual se reemplazará por el pénsum inicial.",
        "Restablecer perfil", { confirmar = false }, {
            confirmar = false
            operacion.ejecutar("No se pudo restablecer el perfil.") { restablecer() }
        }, destructiva = true)
}
