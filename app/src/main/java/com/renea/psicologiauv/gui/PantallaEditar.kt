package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.CorporateFare
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.IconButton
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.renea.psicologiauv.academico.sira.DecisionComplementaria
import com.renea.psicologiauv.aplicacion.EstadoSira
import com.renea.psicologiauv.model.HorarioAcademico
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.model.AsignaturaHorario
import com.renea.psicologiauv.model.AsignaturaNoSincronizada
import com.renea.psicologiauv.model.NotaImportada
import com.renea.psicologiauv.ui.theme.White


// ========================================================================
// SELECTOR DE DOCUMENTOS
// ========================================================================

private enum class DescargaPerfil { INFORME, RESPALDO }

private class AbrirDocumentoEnCarpeta(
    private val uriInicial: Uri?
) : ActivityResultContracts.OpenDocument() {

    override fun createIntent(
        context: Context,
        input: Array<String>
    ): Intent {

        return super.createIntent(
            context,
            input
        ).apply {

            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                uriInicial != null
            ) {

                putExtra(
                    DocumentsContract.EXTRA_INITIAL_URI,
                    uriInicial
                )
            }
        }
    }
}


// ========================================================================
// ENLACES Y CONFIGURACIÓN
// ========================================================================

// Cambia a false para ocultar la opción «Acerca de» del menú flotante.
private const val MOSTRAR_OPCION_ACERCA_DE = false

private const val ENLACE_RESOLUCION_091 =
    "https://drive.google.com/file/d/1ke6EwQoExMTVH0PAq-CVV8dtOjzwkx_K/view?usp=drive_link"

private const val ENLACE_ACUERDO_009 =
    "https://registro.univalle.edu.co/wp-content/uploads/2024/05/acuerdo_009.pdf"

private const val ENLACE_MALLA_CURRICULAR =
    "https://drive.google.com/file/d/1oagbDquPWx4ggXu8yNtEyGnigYpgMr6r/view?usp=sharing"

private const val ENLACE_SIRA =
    "https://sira1.univalle.edu.co/sra/"

private const val CORREO_REPRESENTANTE_FACULTAD =
    "representante.facultad@correounivalle.edu.co"

private const val CORREO_DIRECCION_PROGRAMA =
    "pregrado.psicologia@correounivalle.edu.co"


// ========================================================================
// UTILIDADES
// ========================================================================

private fun abrirEnlace(
    contexto: Context,
    url: String
) {

    try {

        contexto.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                url.toUri()
            )
        )

    } catch (e: Exception) {

        Log.e(
            "PsicologiaUV",
            "Error abriendo enlace",
            e
        )

        Toast.makeText(
            contexto,
            "No se pudo abrir el enlace.",
            Toast.LENGTH_LONG
        ).show()
    }
}


private fun abrirCorreo(
    contexto: Context,
    correo: String
) {

    try {

        contexto.startActivity(
            Intent(
                Intent.ACTION_SENDTO,
                "mailto:$correo".toUri()
            )
        )

    } catch (e: Exception) {

        Log.e(
            "PsicologiaUV",
            "Error abriendo correo",
            e
        )

        Toast.makeText(
            contexto,
            "No hay ninguna aplicación de correo instalada.",
            Toast.LENGTH_LONG
        ).show()
    }
}


// ========================================================================
// INFORMACIÓN DE LÍNEAS PROFESIONALES
// ========================================================================

private data class LineaInfo(
    val nombre: String,
    val icono: ImageVector,
    val color: Color
)


private val LINEAS_DISPONIBLES = listOf(

    LineaInfo(
        nombre = "Educativa",
        icono = IconosAcademicosGui.School,
        color = Color(0xFFD88523) // Ámbar / Dorado
    ),

    LineaInfo(
        nombre = "Social",
        icono = IconosAcademicosGui.Groups,
        color = Color(0xFF41835A) // Verde salvia
    ),

    LineaInfo(
        nombre = "Organizacional",
        icono = IconosAcademicosGui.CorporateFare,
        color = Color(0xFF7A4FA3) // Lavanda / Violeta
    ),

    LineaInfo(
        nombre = "Clínica",
        icono = IconosAcademicosGui.Favorite,
        color = Color(0xFFD4465B) // Coral / Rosa clínico
    ),

    LineaInfo(
        nombre = "NeuroClínica",
        icono = IconosAcademicosGui.Psychology,
        color = Color(0xFF2F76B9) // Azul acero
    )
)


private fun infoDeLinea(
    nombreLinea: String
): LineaInfo? {

    return LINEAS_DISPONIBLES.find {
        it.nombre == nombreLinea
    }
}


// ========================================================================
// CÍRCULO DE LÍNEA
// ========================================================================

@Composable
private fun CirculoLinea(
    icono: ImageVector,
    color: Color,
    tamano: Dp,
    seleccionado: Boolean = false,
    onClick: (() -> Unit)? = null
) {

    Box(
        modifier =
            Modifier
                .size(tamano)
                .clip(CircleShape)
                .background(color)
                .then(
                    if (seleccionado) {

                        Modifier.border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.onSurface,
                            shape = CircleShape
                        )

                    } else {

                        Modifier
                    }
                )
                .then(
                    if (onClick != null) {

                        Modifier.clickable(
                            onClick = onClick
                        )

                    } else {

                        Modifier
                    }
                ),

        contentAlignment =
            Alignment.Center
    ) {

        Icon(
            imageVector = icono,

            contentDescription = null,

            tint = White,

            modifier =
                Modifier.size(
                    tamano * 0.48f
                )
        )
    }
}


// ========================================================================
// PANTALLA EDITAR
// ========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaPerfil(
    modifier: Modifier = Modifier,
    viewModel: ControlV,
    onNavigate: (PantallasApp) -> Unit = {},
    mostrarBienvenidaInicial: Boolean = false,
    onBienvenidaTerminada: () -> Unit = {}
) {

    val estudiante =
        viewModel.programa.estudiante
            ?: return

    val contexto =
        LocalContext.current


    // ====================================================================
    // ESTADOS
    // ====================================================================

    var mostrarConfirmacionEliminar by remember {
        mutableStateOf(false)
    }

    var mostrandoSelectorLinea by remember {
        mutableStateOf(false)
    }

    var mostrandoDatosPersonales by remember {
        mutableStateOf(false)
    }

    var mostrandoReporteBugs by remember {
        mutableStateOf(false)
    }

    var mostrandoAcercaDe by rememberSaveable {
        mutableStateOf(false)
    }

    var mostrandoAgradecimientos by rememberSaveable {
        mutableStateOf(false)
    }

    // Módulos emergentes: importación, accesos rápidos y bienvenida inicial.
    var mostrandoCopiaSeguridad by rememberSaveable {
        mutableStateOf(false)
    }

    var mostrandoImportacion by rememberSaveable {
        mutableStateOf(false)
    }
    var asignaturaTareasSolicitada by remember { mutableStateOf<AsignaturaHorario?>(null) }

    var menuAccionesAbierto by rememberSaveable {
        mutableStateOf(false)
    }

    var mostrandoBienvenida by rememberSaveable {
        mutableStateOf(mostrarBienvenidaInicial)
    }


    var nombre by remember(estudiante.nombre) {
        mutableStateOf(estudiante.nombre)
    }

    var codigoTexto by remember(estudiante.codigo) {
        mutableStateOf(
            estudiante.codigo.toString()
        )
    }


    val lineaActual =
        infoDeLinea(estudiante.linea)


    // ====================================================================
    // BACK
    // ====================================================================

    BackHandler(
        enabled =
            mostrandoSelectorLinea ||
                    mostrandoDatosPersonales ||
                    mostrandoReporteBugs ||
                    mostrandoAcercaDe ||
                    mostrandoAgradecimientos ||
                    mostrandoCopiaSeguridad
    ) {

        when {

            mostrandoSelectorLinea ->
                mostrandoSelectorLinea = false

            mostrandoDatosPersonales ->
                mostrandoDatosPersonales = false

            mostrandoReporteBugs ->
                mostrandoReporteBugs = false

            mostrandoCopiaSeguridad ->
                mostrandoCopiaSeguridad = false

            mostrandoAcercaDe ->
                mostrandoAcercaDe = false

            mostrandoAgradecimientos ->
                mostrandoAgradecimientos = false
        }
    }


    val documentos = viewModel.sesion.documentos
    val flujo = viewModel.sesion.sira
    val estadoSira by flujo.estado.collectAsStateWithLifecycle()
    var seleccionSiraPendiente by rememberSaveable { mutableStateOf(false) }
    var destinosRevisados by rememberSaveable { mutableStateOf(false) }
    var confirmarCancelacion by rememberSaveable { mutableStateOf(false) }
    var descargaPendiente by rememberSaveable { mutableStateOf<DescargaPerfil?>(null) }

    fun descargar(tipo: DescargaPerfil) {
        viewModel.ejecutar("No se pudo guardar el archivo en Descargas.") {
            when (tipo) {
                DescargaPerfil.INFORME -> {
                    val archivo = documentos.generarInforme(viewModel.programa)
                    val abrir = Intent(Intent.ACTION_VIEW).setDataAndType(archivo.uri, "application/pdf")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    if (runCatching { contexto.startActivity(abrir) }.isFailure) {
                        viewModel.avisar("El informe se guardó en Descargas: ${archivo.nombre}")
                    }
                }
                DescargaPerfil.RESPALDO -> {
                    val perfilActual = checkNotNull(viewModel.programa.estudiante)
                    val archivo = documentos.exportarRespaldo(perfilActual)
                    viewModel.avisar("Copia guardada en Descargas: ${archivo.nombre}")
                }
            }
        }
    }

    val permisoAlmacenamiento = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        val tipo = descargaPendiente
        descargaPendiente = null
        if (concedido && tipo != null) descargar(tipo)
        else if (!concedido) viewModel.avisar("Se necesita permiso de almacenamiento para guardar el archivo.")
    }

    fun guardarEnDescargas(tipo: DescargaPerfil) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && ContextCompat.checkSelfPermission(
                contexto, Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            descargaPendiente = tipo
            permisoAlmacenamiento.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else descargar(tipo)
    }

    val selectorPdfNotas = rememberLauncherForActivityResult(
        remember(documentos) { AbrirDocumentoEnCarpeta(documentos.carpetaInicial()) }
    ) { uri ->
        if (uri != null) {
            seleccionSiraPendiente = true
            destinosRevisados = false
            flujo.seleccionar(uri)
        }
    }
    val restaurar = recordarRestauracionPerfil(viewModel) { mostrandoCopiaSeguridad = false }

    LaunchedEffect(estadoSira) {
        when (val paso = estadoSira) {
            is EstadoSira.Aplicado -> {
                seleccionSiraPendiente = false
                viewModel.avisar("Se importaron ${paso.resumen.notas} nota(s).")
                flujo.cerrar()
            }
            is EstadoSira.Error -> {
                seleccionSiraPendiente = false
                viewModel.avisar(paso.mensaje)
                mostrandoImportacion = true
            }
            EstadoSira.Inicial -> if (seleccionSiraPendiente) {
                seleccionSiraPendiente = false
                viewModel.avisar("La lectura anterior se interrumpió. Selecciona el PDF de nuevo.")
                mostrandoImportacion = true
            }
            else -> Unit
        }
    }

    // ====================================================================
    // MÓDULOS EMERGENTES
    // ====================================================================

    if (mostrandoBienvenida) {

        DialogoBienvenida(
            lineaActual = estudiante.linea,
            onLineaSeleccionada = { viewModel.cambiarLineaEstudiante(it) },
            onComenzar = {
                mostrandoBienvenida = false
                mostrandoImportacion = true
                onBienvenidaTerminada()
            },
            onOmitir = {
                mostrandoBienvenida = false
                onBienvenidaTerminada()
            }
        )
    }

    if (mostrandoCopiaSeguridad) {
        ModuloEmergente(
            onCerrar = { mostrandoCopiaSeguridad = false }
        ) {
            TarjetaCopiaSeguridad(
                onCerrar = { mostrandoCopiaSeguridad = false },
                onExportar = { guardarEnDescargas(DescargaPerfil.RESPALDO) },
                onImportar = restaurar
            )
        }
    }

    if (mostrandoImportacion) {

        ModuloEmergente(
            onCerrar = { mostrandoImportacion = false }
        ) {

            TarjetaSira(

                onCerrar = { mostrandoImportacion = false },

                onAbrirSira = {

                    abrirEnlace(
                        contexto,
                        ENLACE_SIRA
                    )
                },

                onImportar = {

                    mostrandoImportacion = false

                    selectorPdfNotas.launch(
                        arrayOf("application/pdf")
                    )
                },

            )
        }
    }


    when (val paso = estadoSira) {
        EstadoSira.Leyendo, EstadoSira.Guardando -> ModuloEmergente(
            onCerrar = { if (paso == EstadoSira.Leyendo) confirmarCancelacion = true }
        ) {
            TarjetaGui(shape = EstiloGui.radio18) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio12)) {
                    Text(if (paso == EstadoSira.Leyendo) "Leyendo tabulado…" else "Guardando tabulado…")
                    androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            }
        }
        is EstadoSira.Revision -> ModuloEmergente(onCerrar = { confirmarCancelacion = true }) {
            Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                if (paso.error != null) {
                    Card { Text(paso.error, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.error) }
                }
                val propuesta = paso.propuesta
                if (propuesta.sinCoincidencia.isNotEmpty() && !destinosRevisados) {
                    TarjetaNoSincronizadas(
                        asignaturas = propuesta.sinCoincidencia,
                        complementarias = ProgramaM(estudiante = propuesta.previsto).electivasComplementarias(),
                        destinos = paso.destinos,
                        onElegirDestino = flujo::elegirDestino,
                        onConfirmar = {
                            if (propuesta.electivasPorUbicar.isEmpty()) flujo.confirmar() else destinosRevisados = true
                        }
                    )
                } else {
                    TarjetaSemestresElectivas(
                        electivas = propuesta.electivasPorUbicar,
                        semestresElegidos = paso.semestres,
                        onSemestreSeleccionado = flujo::elegirSemestre,
                        onListo = flujo::confirmar
                    )
                }
            }
        }
        else -> Unit
    }
    if (confirmarCancelacion) {
        AlertDialog(
            onDismissRequest = { confirmarCancelacion = false },
            title = { Text("¿Cancelar la importación?") },
            text = { Text("Los cambios del tabulado todavía no se han guardado.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarCancelacion = false
                    if (flujo.cerrar()) seleccionSiraPendiente = false
                }) { Text("Cancelar importación") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCancelacion = false }) { Text("Continuar") }
            }
        )
    }

    // ====================================================================
    // CONTENEDOR PRINCIPAL
    // ====================================================================

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Color.Transparent)
    ) {

        // ================================================================
        // CONTENIDO PRINCIPAL
        // ================================================================

        Column(

            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(
                        horizontal = 9.dp,
                        vertical = 8.dp
                    ),

            verticalArrangement =
                Arrangement.spacedBy(EstiloGui.espacio6)
        ) {


            // ============================================================
            // HERO
            // ============================================================

            TarjetaPerfilHero(
                linea = lineaActual,
                nombre = nombre.ifBlank { "Estudiante" },
                codigo = codigoTexto,
                progreso = viewModel.programa.avanceCarrera(),
                creditosCursados = viewModel.programa.creditosQueSirvenParaCarrera(),
                creditosCarrera = viewModel.programa.creditosCarrera,
                mostrandoSelector = mostrandoSelectorLinea,
                onLineaClick = { mostrandoSelectorLinea = !mostrandoSelectorLinea },
                onSettingsClick = { mostrandoDatosPersonales = true },
                onNavigate = onNavigate
            )


            // ============================================================
            // SELECTOR DE LÍNEA
            // ============================================================

            AnimatedVisibility(
                visible = mostrandoSelectorLinea,
                enter = fadeIn(),
                exit = fadeOut()
            ) {

                TarjetaSelectorLinea(

                    lineaSeleccionada =
                        estudiante.linea,

                    onSeleccionar = { nombreLinea ->
                        viewModel.cambiarLineaEstudiante(nombreLinea)
                        mostrandoSelectorLinea = false
                    }
                )
            }


            // Consejo contextual del Pensum, compartido con su hero.
            ModuloConsejoPrincipal(
                consejo = viewModel.programa.consejoPensum(viewModel.programa.semestreEnCurso())
            )


            Spacer(Modifier.height(6.dp))

            // ============================================================
            // ATAJOS A PENSUM, PRÁCTICAS Y TRABAJO DE GRADO
            // ============================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
            ) {
                AccesoCuadrado(IconosAcademicosGui.School, "Pensum", Modifier.weight(1f)) { onNavigate(PantallasApp.PENSUM) }
                AccesoCuadrado(IconosAcademicosGui.Work, "Prácticas", Modifier.weight(1f)) { onNavigate(PantallasApp.PRACTICAS_INTRO) }
                AccesoCuadrado(IconosAcademicosGui.Description, "Trabajo de grado", Modifier.weight(1f)) { onNavigate(PantallasApp.TRABAJO_GRADO) }
            }

            val semestreActual = viewModel.programa.semestreEnCurso()
            ModuloHorarioEstudiante(
                horario = estudiante.horario,
                semestreActual = semestreActual,
                hayGrupoMatriculado = HorarioAcademico.gruposVigentes(estudiante, semestreActual).isNotEmpty(),
                candidatoAGrado = viewModel.programa.cumpleRequisitosGrado(),
                onImportarDatos = { mostrandoImportacion = true },
                onGestionarTareas = { asignaturaTareasSolicitada = it }
            )

            Spacer(Modifier.height(8.dp))
            ModuloTareas(
                contexto = contexto,
                viewModel = viewModel,
                horario = estudiante.horario,
                claseInicial = asignaturaTareasSolicitada,
                onClaseInicialConsumida = { asignaturaTareasSolicitada = null }
            )

            Spacer(Modifier.height(10.dp))

            // ============================================================
            // CONSEJERÍA ESTUDIANTIL
            // ============================================================

            Spacer(Modifier.height(6.dp))

            Surface(
                modifier =
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .clickable {
                            mostrandoReporteBugs = true
                        },
                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(30.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = IconosAcademicosGui.Psychology,
                                contentDescription = "Consejería e información",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Consejería e información",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Un espacio TUYO para acompañarte.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // ============================================================
            // AIRE FINAL
            // ============================================================

            Spacer(
                Modifier.height(80.dp)
            )
        }


        // =================================================================
        // MENÚ DE ACCIONES (mismo lugar que el antiguo botón de basura)
        // Al tocarlo se despliegan dos círculos: importar datos y eliminar.
        // =================================================================

        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(
                        start = 18.dp,
                        bottom = 18.dp
                    ),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio12)
        ) {

            AnimatedVisibility(
                visible = menuAccionesAbierto,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {

                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio12)
                ) {

                    AccionFlotante(
                        icono = Icons.Default.Delete,
                        etiqueta = "Borrar datos",
                        descripcion = "Borrar datos",
                        onClick = {
                            menuAccionesAbierto = false
                            mostrarConfirmacionEliminar = true
                        }
                    )

                    AccionFlotante(
                        icono = Icons.Default.Save,
                        etiqueta = "Copia de seguridad",
                        descripcion = "Exportar o importar copia de perfil en JSON",
                        onClick = {
                            menuAccionesAbierto = false
                            mostrandoCopiaSeguridad = true
                        }
                    )

                    AccionFlotante(
                        icono = Icons.Default.FileDownload,
                        etiqueta = "Importar datos",
                        descripcion = "Importar datos",
                        onClick = {
                            menuAccionesAbierto = false
                            mostrandoImportacion = true
                        }
                    )

                    AccionFlotante(
                        icono = Icons.Default.PictureAsPdf,
                        etiqueta = "Generar reporte",
                        descripcion = "Generar reporte PDF",
                        onClick = {
                            menuAccionesAbierto = false
                            guardarEnDescargas(DescargaPerfil.INFORME)
                        }
                    )

                    AccionFlotante(
                        icono = IconosAcademicosGui.Favorite,
                        etiqueta = "Agradecimientos",
                        descripcion = "Agradecimientos y Movimiento Académico Estudiantil",
                        onClick = {
                            menuAccionesAbierto = false
                            mostrandoAgradecimientos = true
                        }
                    )

                    if (MOSTRAR_OPCION_ACERCA_DE) {
                        AccionFlotante(
                            icono = IconosAcademicosGui.CorporateFare,
                            etiqueta = "Acerca de",
                            descripcion = "Información del proyecto y su creador",
                            onClick = {
                                menuAccionesAbierto = false
                                mostrandoAcercaDe = true
                            }
                        )
                    }
                }
            }

            FloatingActionButton(

                onClick = {
                    menuAccionesAbierto = !menuAccionesAbierto
                },

                containerColor =
                    MaterialTheme.colorScheme.primary,

                contentColor =
                    MaterialTheme.colorScheme.onPrimary,

                shape =
                    CircleShape
            ) {

                Icon(

                    imageVector =
                        if (menuAccionesAbierto) Icons.Default.Close
                        else Icons.Default.Add,

                    contentDescription =
                        if (menuAccionesAbierto) "Cerrar menú de acciones"
                        else "Abrir menú de acciones",

                    modifier =
                        Modifier.size(22.dp)
                )
            }
        }

    }


    // ====================================================================
    // DIÁLOGO DATOS PERSONALES
    // ====================================================================

    if (mostrandoDatosPersonales) {

        var lineaSeleccionadaDialog by remember(
            estudiante.linea
        ) {
            mutableStateOf(
                estudiante.linea
            )
        }


        AlertDialog(

            onDismissRequest = {

                mostrandoDatosPersonales =
                    false
            },

            containerColor =
                MaterialTheme.colorScheme.surface,

            icon = {

                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },

            title = {

                Text(
                    "Configuración y perfil",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column(

                    verticalArrangement =
                        Arrangement.spacedBy(EstiloGui.espacio14)
                ) {

                    OutlinedTextField(

                        value = nombre,

                        onValueChange = {
                            nombre = it
                        },

                        label = {
                            Text("Nombre completo")
                        },

                        leadingIcon = {

                            Icon(
                                Icons.Default.Person,
                                contentDescription = null
                            )
                        },

                        singleLine = true,

                        shape =
                            EstiloGui.radio12,

                        modifier =
                            Modifier.fillMaxWidth()
                    )


                    OutlinedTextField(

                        value = codigoTexto,

                        onValueChange = {
                            codigoTexto = it
                        },

                        label = {
                            Text("Código estudiantil")
                        },

                        leadingIcon = {

                            Icon(
                                IconosAcademicosGui.School,
                                contentDescription = null
                            )
                        },

                        singleLine = true,

                        shape =
                            EstiloGui.radio14,

                        modifier =
                            Modifier.fillMaxWidth()
                    )


                    Spacer(
                        Modifier.height(2.dp)
                    )


                    // Tema claro / oscuro
                    val controlTema = com.renea.psicologiauv.ui.theme.LocalControlTema.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Modo oscuro",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = controlTema.alternar,
                            shape = EstiloGui.radio12,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (controlTema.oscuro) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (controlTema.oscuro) "Claro" else "Oscuro")
                        }
                    }

                    // Opción: Tema neutro
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tema neutro",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Blanco y negro sin colores de línea",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = controlTema.neutro,
                            onCheckedChange = { controlTema.alternarNeutro() }
                        )
                    }

                    Text(
                        text = "Línea profesional",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
                    ) {
                        val esSinLinea = lineaSeleccionadaDialog == "Ninguna" || lineaSeleccionadaDialog.isBlank()
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(54.dp)
                                .clickable {
                                    lineaSeleccionadaDialog = "Ninguna"
                                }
                        ) {
                            CirculoLinea(
                                icono = Icons.Default.Block,
                                color = MaterialTheme.colorScheme.outline,
                                tamano = 36.dp,
                                seleccionado = esSinLinea
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = "Sin línea",
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                fontWeight = if (esSinLinea) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 2
                            )
                        }

                        LINEAS_DISPONIBLES.forEach { linea ->
                            val seleccionada = linea.nombre == lineaSeleccionadaDialog
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(54.dp)
                                    .clickable {
                                        lineaSeleccionadaDialog =
                                            if (seleccionada) "Ninguna"
                                            else linea.nombre
                                    }
                            ) {
                                CirculoLinea(
                                    icono = linea.icono,
                                    color = linea.color,
                                    tamano = 36.dp,
                                    seleccionado = seleccionada
                                )
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = linea.nombre,
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            },

            confirmButton = {

                FilledTonalButton(

                    onClick = {

                        viewModel.guardarPerfil(nombre, codigoTexto.toIntOrNull(), lineaSeleccionadaDialog) {
                            mostrandoDatosPersonales = false
                        }
                    },

                    shape =
                        EstiloGui.radio14,

                    colors =
                        ButtonDefaults
                            .filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                ) {

                    Icon(
                        Icons.Default.Save,
                        contentDescription = null
                    )

                    Spacer(
                        Modifier.width(6.dp)
                    )

                    Text(
                        "Guardar",
                        fontWeight =
                            FontWeight.Bold
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        mostrandoDatosPersonales =
                            false
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }


    // ====================================================================
    // DIÁLOGO CONSEJERÍA ESTUDIANTIL
    // ====================================================================

    if (mostrandoReporteBugs) {

        AlertDialog(

            onDismissRequest = {
                mostrandoReporteBugs = false
            },

            containerColor = MaterialTheme.colorScheme.surface,

            shape = EstiloGui.radio26,

            icon = {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = IconosAcademicosGui.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            },

            title = {
                Text(
                    text = "Consejería e información",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio12),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "La Consejería Estudiantil es un espacio de escucha que puedes aprovechar para resolver tus asuntos psicológicos, académicos y socioeconómicos, de forma privada y respetuosa.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Puedes escribirles directamente al correo:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = {
                            abrirCorreo(contexto, "consejeriaestudiantil.psicologia@correounivalle.edu.co")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = EstiloGui.radio14,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "consejeriaestudiantil.psicologia@correounivalle.edu.co",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = EstiloGui.texto12,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    // Los accesos rápidos se conservan con su diseño actual,
                    // integrados al final del contenido de Consejería.
                    ModuloAccesosRapidos(contexto = contexto)
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        mostrandoReporteBugs = false
                    }
                ) {
                    Text("Cerrar", fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }


    if (MOSTRAR_OPCION_ACERCA_DE && mostrandoAcercaDe) {
        ModuloEmergente(onCerrar = { mostrandoAcercaDe = false }) {
            val colores = MaterialTheme.colorScheme
            TarjetaGui(
                modifier = Modifier.fillMaxWidth(),
                shape = EstiloGui.radio22,
                colors = CardDefaults.cardColors(containerColor = colores.surface),
                border = EstiloGui.borde(colores.outlineVariant, 0.65f),
                elevation = EstiloGui.elevacion3()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio16)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = IconosAcademicosGui.CorporateFare,
                            contentDescription = null,
                            tint = colores.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Acerca de",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colores.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { mostrandoAcercaDe = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar")
                        }
                    }
                    Text(
                        text = "Renea Dev",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = EstiloGui.radio16,
                        color = colores.primaryContainer.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, colores.primary.copy(alpha = 0.14f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
                        ) {
                            Text(
                                text = "Tecnología con propósito",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colores.onSurface
                            )
                            Text(
                                text = "PsicoRuta nace como una iniciativa académica y profesional orientada a resolver problemas reales mediante el diseño y la construcción de código traducido a herramientas útiles. Integra la psicología, la tecnología y la movilización social para facilitar el aprendizaje, fortalecer la autonomía y contribuir a la construcción de comunidad.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colores.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "Contacto y más información",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(EstiloGui.radio12)
                            .clickable {
                                try {
                                    contexto.startActivity(Intent(Intent.ACTION_SENDTO, "mailto:nehreah@gmail.com".toUri()))
                                } catch (_: Exception) {
                                    Toast.makeText(contexto, "No se pudo abrir una aplicación de correo.", Toast.LENGTH_SHORT).show()
                                }
                            }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = colores.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Correo electrónico", style = MaterialTheme.typography.labelMedium, color = colores.onSurfaceVariant)
                            Text("nehreah@gmail.com", color = colores.primary)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(EstiloGui.radio12)
                            .clickable { abrirEnlace(contexto, "https://nehreah.github.io/WebPage-CV/") }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = colores.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Página web", style = MaterialTheme.typography.labelMedium, color = colores.onSurfaceVariant)
                            Text("https://nehreah.github.io/WebPage-CV/", color = colores.primary)
                        }
                    }
                    TextButton(
                        onClick = { mostrandoAcercaDe = false },
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("Cerrar") }
                }
            }
        }
    }

    if (mostrandoAgradecimientos) {
        ModuloEmergente(onCerrar = { mostrandoAgradecimientos = false }) {
            val colores = MaterialTheme.colorScheme
            TarjetaGui(
                modifier = Modifier.fillMaxWidth(),
                shape = EstiloGui.radio22,
                colors = CardDefaults.cardColors(containerColor = colores.surface),
                border = EstiloGui.borde(colores.outlineVariant, 0.65f),
                elevation = EstiloGui.elevacion3()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio16)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = IconosAcademicosGui.Favorite,
                            contentDescription = null,
                            tint = colores.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Agradecimientos",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colores.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { mostrandoAgradecimientos = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar")
                        }
                    }

                    // Breve descripción de la app (2 líneas)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = EstiloGui.radio14,
                        color = colores.surfaceVariant.copy(alpha = 0.45f),
                        border = EstiloGui.borde(colores.outlineVariant, 0.35f)
                    ) {
                        Text(
                            text = "PsicoRuta es una aplicación independiente desarrollada para que los estudiantes de Psicología de la Universidad del Valle gestionen, planifiquen y proyecten su trayectoria académica con autonomía.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colores.onSurfaceVariant,
                            textAlign = TextAlign.Justify,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    // Movimiento Académico Estudiantil (MAE)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = EstiloGui.radio16,
                        color = colores.primaryContainer.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, colores.primary.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
                        ) {
                            Text(
                                text = "Movimiento Académico Estudiantil (MAE)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colores.primary
                            )
                            Text(
                                text = "Así como el movimiento social estudiantil busca transformar la sociedad a través de la movilización social, el Movimiento Académico Estudiantil busca transformar su entorno a través de la movilización académica: poner el conocimiento, la técnica y la ciencia al servicio del pueblo y de los estudiantes.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Justify,
                                color = colores.onSurface
                            )
                            Text(
                                text = "Agradecemos y honramos la memoria de todas las compañeras y compañeros que han dado su vida y sus esfuerzos a favor de la transformación social y el bienestar de la comunidad.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Justify,
                                color = colores.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Reconocimientos especiales",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colores.onSurface
                    )

                    // Andrea González Sánchez
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = EstiloGui.radio14,
                        color = colores.surface,
                        border = EstiloGui.borde(colores.outlineVariant, 0.6f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio4)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = colores.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Andrea González Sánchez",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colores.onSurface
                                )
                            }
                            Text(
                                text = "Por su acompañamiento y respaldo durante toda la construcción del proyecto. Gracias a su ayuda y aportes fue posible abrir el perfil de desarrollador bajo el cual se publicó la aplicación.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Justify,
                                color = colores.onSurfaceVariant
                            )
                        }
                    }

                    // Juan Camilo Pavi
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = EstiloGui.radio14,
                        color = colores.surface,
                        border = EstiloGui.borde(colores.outlineVariant, 0.6f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio4)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = IconosAcademicosGui.Psychology,
                                    contentDescription = null,
                                    tint = colores.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Juan Camilo Pavi",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colores.onSurface
                                )
                            }
                            Text(
                                text = "Beta tester estrella. Con su aguda mirada crítica, dedicación constante e incansable búsqueda de fallas y bugs, aportó la gran mayoría de ideas y recomendaciones que permitieron consolidar un sistema óptimo y confiable para los estudiantes.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Justify,
                                color = colores.onSurfaceVariant
                            )
                        }
                    }

                    TextButton(
                        onClick = { mostrandoAgradecimientos = false },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Cerrar")
                    }
                }
            }
        }
    }

    // ====================================================================
    // DIÁLOGO ELIMINACIÓN
    // ====================================================================

    if (mostrarConfirmacionEliminar) {

        AlertDialog(

            onDismissRequest = {

                mostrarConfirmacionEliminar =
                    false
            },

            containerColor =
                MaterialTheme.colorScheme.surface,

            icon = {

                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },

            title = {

                Text(
                    "Borrar datos",
                    fontWeight =
                        FontWeight.Bold
                )
            },

            text = {

                Text(
                    "Esta acción eliminará permanentemente los datos del estudiante. No se puede deshacer."
                )
            },

            confirmButton = {

                Button(

                    onClick = {

                        viewModel.restablecerPerfil {
                            mostrarConfirmacionEliminar = false
                            viewModel.avisar("Se restableció el perfil académico.")
                        }
                    },

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                        ),

                    shape =
                        EstiloGui.radio14
                ) {

                    Text(
                        "Eliminar definitivamente",
                        fontWeight =
                            FontWeight.SemiBold
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        mostrarConfirmacionEliminar =
                            false
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}


// ========================================================================
// TARJETA COPIA DE SEGURIDAD (JSON)
// ========================================================================

@Composable
internal fun TarjetaCopiaSeguridad(
    onCerrar: () -> Unit,
    onExportar: () -> Unit,
    onImportar: () -> Unit
) {
    val colores = MaterialTheme.colorScheme

    TarjetaGui(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio18,
        colors = CardDefaults.cardColors(containerColor = colores.surface),
        elevation = EstiloGui.elevacion2(),
        border = EstiloGui.borde(colores.outlineVariant, 0.65f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = EstiloGui.radio10,
                    color = colores.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            tint = colores.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Copia de seguridad (JSON)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface
                    )
                    Text(
                        text = "Exporta o restaura todo tu perfil",
                        style = MaterialTheme.typography.labelSmall,
                        color = colores.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onCerrar,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar copia de seguridad",
                        tint = colores.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(EstiloGui.radio10)
                        .background(colores.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                ) {
                    Text(
                        text = "Cómo funciona",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface
                    )
                    PasoSira("1", "Exportar: Guarda un archivo .json con tus notas, línea y horario en la carpeta Descargas.")
                    PasoSira("2", "Importar: Carga ese archivo .json para restaurar tu perfil en este o en otro dispositivo.")
                    PasoSira("3", "Tus datos viajan seguros y quedan respaldados localmente.")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio7)
                ) {
                    AccionSiraCompacta(
                        modifier = Modifier.weight(1f),
                        texto = "Exportar perfil",
                        icono = Icons.Default.Save,
                        onClick = onExportar
                    )
                    AccionSiraCompacta(
                        modifier = Modifier.weight(1f),
                        texto = "Importar perfil",
                        icono = Icons.Default.FileDownload,
                        onClick = onImportar
                    )
                }
            }
        }
    }
}

// ========================================================================
// TARJETA SIRA
// ========================================================================

@Composable
private fun TarjetaSira(
    onCerrar: () -> Unit,
    onAbrirSira: () -> Unit,
    onImportar: () -> Unit
) {
    val colores = MaterialTheme.colorScheme

    TarjetaGui(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio18,
        colors = CardDefaults.cardColors(containerColor = colores.surface),
        elevation = EstiloGui.elevacion2(),
        border = EstiloGui.borde(colores.outlineVariant, 0.65f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = EstiloGui.radio10,
                    color = colores.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = null,
                            tint = colores.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Importar datos desde SIRA",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface
                    )
                    Text(
                        text = "Importa tus notas académicas",
                        style = MaterialTheme.typography.labelSmall,
                        color = colores.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onCerrar,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar importar y exportar datos",
                        tint = colores.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            run {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(EstiloGui.radio10)
                            .background(colores.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                    ) {
                        Text(
                            text = "Cómo usarlo",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colores.onSurface
                        )
                        PasoSira("1", "Descarga tus notas en PDF desde el SIRA.")
                        PasoSira("2", "Haz clic en «Importar» y selecciona el archivo descargado.")
                        PasoSira("3", "¡Listo! Disfruta de la aplicación.")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio7)
                    ) {
                        AccionSiraCompacta(
                            modifier = Modifier.weight(1f),
                            texto = "Abrir SIRA",
                            icono = Icons.AutoMirrored.Filled.OpenInNew,
                            onClick = onAbrirSira
                        )
                        AccionSiraCompacta(
                            modifier = Modifier.weight(1f),
                            texto = "Importar datos",
                            icono = Icons.Default.FileDownload,
                            onClick = onImportar
                        )
                    }
                }
            }
        }
    }
}

// ========================================================================
// MÓDULO EMERGENTE (contenedor común)
// ========================================================================

@Composable
internal fun ModuloEmergente(
    onCerrar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
        ) {
            contenido()
        }
    }
}


// ========================================================================
// ASIGNATURAS QUE NO SINCRONIZARON CON EL PENSUM (tras importar notas)
// ========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaNoSincronizadas(
    asignaturas: List<AsignaturaNoSincronizada>,
    complementarias: List<com.renea.psicologiauv.model.Asignatura>,
    destinos: Map<String, DecisionComplementaria>,
    onElegirDestino: (codigo: String, nombre: String, posicion: Int?) -> Unit,
    onConfirmar: () -> Unit
) {
    val colores = MaterialTheme.colorScheme

    TarjetaGui(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio18,
        colors = CardDefaults.cardColors(containerColor = colores.surface),
        elevation = EstiloGui.elevacion2(),
        border = EstiloGui.borde(colores.outlineVariant, 0.65f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
        ) {
            Text(
                text = "Asignaturas sin sincronizar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colores.onSurface
            )
            Text(
                text = "Estas asignaturas no se sincronizaron con el pénsum. Puedes guardarlas como extracurriculares o asignarlas como electivas complementarias.",
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant
            )

            asignaturas.forEach { item ->
                val destino = destinos[item.codigo]
                val eleccion = destino?.posicion
                val nombre = destino?.nombre ?: item.nombre
                val notaTexto = when (val n = item.nota) {
                    is NotaImportada.Numerica -> "%.1f".format(n.valor)
                    is NotaImportada.Especial -> n.marca
                    null -> "En curso"
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(EstiloGui.radio14)
                        .background(colores.surfaceVariant.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                ) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { onElegirDestino(item.codigo, it, eleccion) },
                        label = { Text("Nombre de la asignatura") },
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = if (item.nota == null) "${item.codigo} · En curso" else "${item.codigo} · Nota: $notaTexto",
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio6),
                        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                    ) {
                        val opciones = listOf<Pair<String, Int?>>("Guardar como extracurricular" to null) +
                            listOf("Complementaria I", "Complementaria II")
                                .take(complementarias.size).mapIndexed { posicion, nombre -> nombre to posicion }
                        opciones.forEach { (etiqueta, posicion) ->
                            val seleccionada = eleccion == posicion
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (seleccionada) colores.primary else colores.surface)
                                    .border(
                                        1.dp,
                                        if (seleccionada) colores.primary else colores.outlineVariant,
                                        RoundedCornerShape(50)
                                    )
                                    .clickable { onElegirDestino(item.codigo, nombre, posicion) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = etiqueta,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal,
                                    color = if (seleccionada) colores.onPrimary else colores.onSurface
                                )
                            }
                        }
                    }
                    // Aviso si el espacio elegido ya tenía una asignatura con nota.
                    val ocupante = eleccion?.let { complementarias.getOrNull(it) }
                    if (ocupante != null && (ocupante.nota > 0f || ocupante.notaEspecial != null)) {
                        Text(
                            text = "Reemplazará a «${ocupante.nombre}».",
                            style = MaterialTheme.typography.bodySmall,
                            color = colores.error
                        )
                    }
                }
            }

            Button(
                onClick = onConfirmar,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = EstiloGui.radio14
            ) {
                Text("Continuar", fontWeight = FontWeight.Bold)
            }
        }
    }
}


// ========================================================================
// SEMESTRE DE CADA ELECTIVA PROFESIONAL (tras importar notas)
// ========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaSemestresElectivas(
    electivas: List<com.renea.psicologiauv.model.Asignatura>,
    semestresElegidos: Map<String, Int>,
    onSemestreSeleccionado: (codigo: String, semestre: Int) -> Unit,
    onListo: () -> Unit
) {
    val colores = MaterialTheme.colorScheme

    TarjetaGui(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio18,
        colors = CardDefaults.cardColors(containerColor = colores.surface),
        elevation = EstiloGui.elevacion2(),
        border = EstiloGui.borde(colores.outlineVariant, 0.65f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
        ) {
            Text(
                text = "Electivas profesionales",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colores.onSurface
            )
            Text(
                text = "Selecciona el semestre en el que cursaste cada electiva.",
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant
            )

            electivas.forEach { electiva ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(EstiloGui.radio14)
                        .background(colores.surfaceVariant.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                ) {
                    Text(
                        text = electiva.nombre,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface
                    )
                    if (electiva.nota <= 0f && electiva.notaEspecial == null) {
                        Text(
                            text = "En curso",
                            style = MaterialTheme.typography.bodySmall,
                            color = colores.onSurfaceVariant
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio6),
                        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                    ) {
                        (1..11).forEach { semestre ->
                            val seleccionado = (semestresElegidos[electiva.codigo] ?: electiva.semestre) == semestre
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (seleccionado) colores.primary
                                        else colores.surface
                                    )
                                    .border(
                                        1.dp,
                                        if (seleccionado) colores.primary
                                        else colores.outlineVariant,
                                        CircleShape
                                    )
                                    .clickable {
                                        onSemestreSeleccionado(electiva.codigo, semestre)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = semestre.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
                                    color = if (seleccionado) colores.onPrimary else colores.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onListo,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = EstiloGui.radio14
            ) {
                Text("Listo", fontWeight = FontWeight.Bold)
            }
        }
    }
}


// ========================================================================
// DIÁLOGO DE BIENVENIDA (primera apertura)
// ========================================================================

@Composable
private fun DialogoBienvenida(
    lineaActual: String,
    onLineaSeleccionada: (String) -> Unit,
    onComenzar: () -> Unit,
    onOmitir: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    var lineaElegida by rememberSaveable(lineaActual) {
        mutableStateOf(lineaActual.takeIf { it in listOf("Clínica", "NeuroClínica", "Social", "Organizacional", "Educativa") } ?: "Social")
    }

    Dialog(
        onDismissRequest = onOmitir,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(EstiloGui.radio28)
                .background(colores.surface)
                .border(
                    1.dp,
                    colores.outlineVariant.copy(alpha = 0.45f),
                    EstiloGui.radio28
                )
                .padding(22.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio14)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(EstiloGui.radio25)
                    .background(colores.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IconosAcademicosGui.School,
                    contentDescription = null,
                    tint = colores.onPrimaryContainer,
                    modifier = Modifier.size(39.dp)
                )
            }

            Text(
                text = "¡Bienvenido a PsicoRuta UV!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colores.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Aquí podrás seguir tu avance en el pénsum, tus prácticas y tu trabajo de grado.",
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(EstiloGui.radio14)
                    .background(colores.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
            ) {
                Text(
                    text = "Para empezar",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colores.onSurface
                )
                PasoSira("1", "Descarga tus notas en PDF desde el SIRA.")
                PasoSira("2", "Impórtalas en la app con un solo toque.")
                PasoSira("3", "¡Listo! Ya puedes comenzar a usar la aplicación.")
            }

            Text(
                text = "Elige tu línea profesional",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colores.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Puedes cambiarla más adelante en la configuración.",
                style = MaterialTheme.typography.bodySmall,
                color = colores.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            val opcionesLinea = listOf("Educativa", "Social", "Organizacional", "Clínica", "NeuroClínica")
            opcionesLinea.forEach { opcion ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(EstiloGui.radio12)
                        .background(if (lineaElegida == opcion) colores.primaryContainer else colores.surfaceVariant.copy(alpha = 0.35f))
                        .clickable {
                            lineaElegida = opcion
                            onLineaSeleccionada(opcion)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = lineaElegida == opcion,
                        onClick = {
                            lineaElegida = opcion
                            onLineaSeleccionada(opcion)
                        }
                    )
                    Text(
                        text = opcion,
                        color = if (lineaElegida == opcion) colores.onPrimaryContainer else colores.onSurface,
                        fontWeight = if (lineaElegida == opcion) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }

            Button(
                onClick = onComenzar,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = EstiloGui.radio16,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colores.primary,
                    contentColor = colores.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.FileDownload,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Importar mis datos", fontWeight = FontWeight.Bold)
            }

            TextButton(onClick = onOmitir) {
                Text("Más tarde")
            }
        }
    }
}


// ========================================================================
// ACCIÓN FLOTANTE (círculo del menú de acciones)
// ========================================================================

@Composable
private fun AccionFlotante(
    icono: ImageVector,
    etiqueta: String,
    descripcion: String,
    onClick: () -> Unit
) {
    val colores = MaterialTheme.colorScheme

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
    ) {
        FloatingActionButton(
            onClick = onClick,
            modifier = Modifier.size(46.dp),
            containerColor = colores.secondaryContainer,
            contentColor = colores.onSecondaryContainer,
            shape = CircleShape
        ) {
            Icon(
                imageVector = icono,
                contentDescription = descripcion,
                modifier = Modifier.size(20.dp)
            )
        }

        Surface(
            shape = EstiloGui.radio10,
            color = colores.surface,
            shadowElevation = 3.dp,
            border = EstiloGui.borde(colores.outlineVariant, 0.6f)
        ) {
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colores.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}


// ========================================================================
// ACCESOS RÁPIDOS — MÓDULO DESPLEGABLE
// ========================================================================

@Composable
private fun ModuloAccesosRapidos(
    contexto: Context
) {
    var accesosRapidosExpandidos by remember { mutableStateOf(false) }

    TarjetaGui(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio18,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = EstiloGui.elevacion3(),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio9)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(EstiloGui.radio12)
                    .clickable {
                        accesosRapidosExpandidos = !accesosRapidosExpandidos
                    }
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = EstiloGui.radio12,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.width(9.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Accesos rápidos",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Documentos y contactos importantes",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = if (accesosRapidosExpandidos) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = if (accesosRapidosExpandidos) {
                        "Contraer accesos rápidos"
                    } else {
                        "Expandir accesos rápidos"
                    },
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(25.dp)
                )
            }

            AnimatedVisibility(
                visible = accesosRapidosExpandidos,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(EstiloGui.radio14)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio7)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                    ) {
                        AccesoCuadrado(
                            icono = IconosAcademicosGui.Description,
                            titulo = "Res. 091",
                            modifier = Modifier.weight(1f),
                            onClick = { abrirEnlace(contexto, ENLACE_RESOLUCION_091) }
                        )

                        AccesoCuadrado(
                            icono = IconosAcademicosGui.Description,
                            titulo = "Acuerdo 009",
                            modifier = Modifier.weight(1f),
                            onClick = { abrirEnlace(contexto, ENLACE_ACUERDO_009) }
                        )

                        AccesoCuadrado(
                            icono = Icons.Default.GridView,
                            titulo = "Malla",
                            modifier = Modifier.weight(1f),
                            onClick = { abrirEnlace(contexto, ENLACE_MALLA_CURRICULAR) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                    ) {
                        AccesoCuadrado(
                            icono = Icons.Default.Email,
                            titulo = "Rep. Facultad",
                            modifier = Modifier.weight(1f),
                            onClick = { abrirCorreo(contexto, CORREO_REPRESENTANTE_FACULTAD) }
                        )

                        AccesoCuadrado(
                            icono = Icons.Default.Email,
                            titulo = "Dir. Programa",
                            modifier = Modifier.weight(1f),
                            onClick = { abrirCorreo(contexto, CORREO_DIRECCION_PROGRAMA) }
                        )

                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}


@Composable
private fun AccionSiraCompacta(
    modifier: Modifier = Modifier,
    texto: String,
    icono: ImageVector,
    onClick: () -> Unit
) {
    val colores = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.heightIn(min = 60.dp).clickable(role = Role.Button, onClick = onClick),
        shape = EstiloGui.radio10,
        color = colores.surfaceVariant,
        border = EstiloGui.borde(colores.outlineVariant, 0.7f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = colores.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.labelSmall,
                fontSize = EstiloGui.texto10,
                lineHeight = EstiloGui.texto12,
                color = colores.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ========================================================================
// PASO SIRA
// ========================================================================

@Composable
private fun PasoSira(
    numero: String,
    texto: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(22.dp),
            shape = RoundedCornerShape(7.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = numero,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

// ========================================================================
// HERO DE PERFIL
// ========================================================================

@Composable
private fun TarjetaPerfilHero(
    linea: LineaInfo?,
    nombre: String,
    codigo: String,
    progreso: Float,
    creditosCursados: Int,
    creditosCarrera: Int,
    mostrandoSelector: Boolean,
    onLineaClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onNavigate: (PantallasApp) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val temaLinea = com.renea.psicologiauv.ui.theme.LocalTemaLinea.current
    val controlTema = com.renea.psicologiauv.ui.theme.LocalControlTema.current
    val esOscuroNeutro = controlTema.oscuro && (controlTema.neutro || temaLinea.tipo == com.renea.psicologiauv.ui.theme.TipoLinea.NINGUNA)
    val colorAcento = MaterialTheme.colorScheme.primary
    val textoLinea = linea?.nombre ?: "Selecciona tu línea"
    val progresoAnimado by animateFloatAsState(
        targetValue = (progreso / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 850),
        label = "avancePerfilHero"
    )

    TarjetaGui(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio22,
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = EstiloGui.elevacion3(),
        border = BorderStroke(1.dp, scheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .ondasGui(colorAcento)
                .padding(horizontal = 14.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio14)
        ) {
            // El gráfico queda a la izquierda y funciona como acceso a la pantalla de avance.
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clickable { onNavigate(PantallasApp.AVANCE) },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 8.dp.toPx()
                    val inset = Offset(strokeWidth / 2, strokeWidth / 2)
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    drawArc(
                        color = if (esOscuroNeutro) Color.White.copy(alpha = 0.22f) else scheme.outlineVariant,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = inset,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = colorAcento,
                        startAngle = -90f,
                        sweepAngle = 360f * progresoAnimado,
                        useCenter = false,
                        topLeft = inset,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${progreso.toInt().coerceIn(0, 100)}%",
                        fontSize = EstiloGui.texto24,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = "Ver avance",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            // El bloque de datos queda centrado en el espacio disponible del hero.
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 2.dp, end = 34.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (codigo.isNotBlank()) "Código $codigo" else "Código no definido",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .clickable(onClick = onLineaClick),
                        shape = EstiloGui.radio16,
                        color = colorAcento.copy(alpha = .08f),
                        border = BorderStroke(1.dp, colorAcento.copy(alpha = 0.38f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio5)
                        ) {
                            Icon(
                                imageVector = if (linea != null) Icons.Default.Check else Icons.Default.Add,
                                contentDescription = null,
                                tint = colorAcento,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = textoLinea,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Cambiar línea",
                                tint = colorAcento,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = "$creditosCursados de $creditosCarrera créditos",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    if (mostrandoSelector) {
                        Text(
                            text = "Selecciona una nueva línea",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(32.dp)
                        .clickable(onClick = onSettingsClick),
                    shape = CircleShape,
                    color = scheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Editar datos personales",
                            tint = colorAcento,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// ========================================================================
// SELECTOR DE LÍNEA
// ========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaSelectorLinea(
    lineaSeleccionada: String,
    onSeleccionar: (String) -> Unit
) {
    TarjetaGui(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio18,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = EstiloGui.elevacion2(),
        border = EstiloGui.borde(MaterialTheme.colorScheme.outlineVariant, 0.35f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio7)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f), modifier = Modifier.size(38.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(IconosAcademicosGui.Psychology, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Línea profesional", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Elige el área que representa tu perfil o quítala para quedar sin línea.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
            ) {
                OpcionLineaCompacta("Sin línea", Icons.Default.Block, MaterialTheme.colorScheme.outline,
                    lineaSeleccionada == "Ninguna" || lineaSeleccionada.isBlank()) { onSeleccionar("Ninguna") }
                LINEAS_DISPONIBLES.forEach { linea ->
                    val seleccionada = linea.nombre == lineaSeleccionada
                    OpcionLineaCompacta(linea.nombre, linea.icono, linea.color, seleccionada) {
                        onSeleccionar(if (seleccionada) "Ninguna" else linea.nombre)
                    }
                }
            }
        }
    }
}

@Composable
private fun OpcionLineaCompacta(nombre: String, icono: ImageVector, color: Color, seleccionada: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.widthIn(min = 52.dp, max = 96.dp).semantics { stateDescription = if (seleccionada) "Seleccionada" else "No seleccionada" }.clip(EstiloGui.radio12).clickable(role = Role.Button, onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(42.dp).then(if (seleccionada) Modifier.border(1.5.dp, color, CircleShape).background(color.copy(alpha = 0.12f), CircleShape) else Modifier), contentAlignment = Alignment.Center) {
            CirculoLinea(icono, color, 34.dp)
        }
        Spacer(Modifier.height(3.dp))
        Text(nombre, modifier = Modifier.fillMaxWidth().background(if (seleccionada) color.copy(alpha = 0.12f) else Color.Transparent, RoundedCornerShape(8.dp)).padding(vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = EstiloGui.texto10, lineHeight = EstiloGui.texto12),
            textAlign = TextAlign.Center, fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal)
    }
}

// ========================================================================
// TÍTULO DE SECCIÓN
// ========================================================================



// ========================================================================
// ACCESO CUADRADO
// ========================================================================

@Composable
private fun AccesoCuadrado(
    icono: ImageVector,
    titulo: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.heightIn(min = 76.dp).clickable(onClick = onClick),
        shape = EstiloGui.radio16,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}


// ========================================================================
// HORARIO DEL ESTUDIANTE — MATRIZ SEMANAL
// ========================================================================

@Composable
private fun ModuloHorarioEstudiante(
    horario: List<AsignaturaHorario>,
    semestreActual: Int,
    hayGrupoMatriculado: Boolean,
    candidatoAGrado: Boolean,
    onImportarDatos: () -> Unit,
    onGestionarTareas: (AsignaturaHorario) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    var claseSeleccionada by remember { mutableStateOf<AsignaturaHorario?>(null) }
    // Con el 100 % de los créditos ya no hay horario que importar.
    if (candidatoAGrado) {
        TarjetaGui(
            modifier = Modifier.fillMaxWidth(),
            shape = EstiloGui.radio18,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
            ) {
                Icon(
                    IconosAcademicosGui.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Felicitaciones, has culminado tu proyecto con exito, eres candidato a grado.",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        return
    }

    if (!hayGrupoMatriculado) {
        TarjetaGui(
            modifier = Modifier.fillMaxWidth(),
            shape = EstiloGui.radio18,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
                ) {
                    Text(
                        "Ingresa tu tabulado con tus asignaturas de este semestre",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Button(onClick = onImportarDatos) {
                        Icon(Icons.Default.FileDownload, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Importar mis datos")
                    }
                }
            }
        }
        return
    }

    TarjetaGui(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio18,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = EstiloGui.elevacion2(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio9)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().clip(EstiloGui.radio12)
                    .clickable { expandido = !expandido }
                    .padding(horizontal = 4.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text("Horario de clases", style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Semestre $semestreActual · ${horario.size} sesiones encontradas",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(
                    imageVector = if (expandido) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expandido) "Contraer horario" else "Expandir horario",
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp)
                )
            }
            AnimatedVisibility(visible = expandido, enter = fadeIn(), exit = fadeOut()) {
                if (horario.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "No se encontraron horarios para tus asignaturas del semestre actual. Importa tus datos para cargar tu tabulado.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onImportarDatos) {
                            Icon(Icons.Default.FileDownload, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Importar mis datos")
                        }
                    }
                } else {
                    MatrizHorarioSemanal(horario = horario, onClaseClick = { claseSeleccionada = it })
                }
            }
        }
    }

    claseSeleccionada?.let { clase ->
        AlertDialog(
            onDismissRequest = { claseSeleccionada = null },
            title = { Text(clase.nombreAsignatura) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                    DatoHorario("Código", clase.codigo)
                    DatoHorario("Grupo", clase.grupo.ifBlank { "No especificado" })
                    DatoHorario("Día de clase", nombreDiaHorario(clase.diaClase))
                    DatoHorario("Horas de clase", clase.horasClase)
                    DatoHorario("Hora de inicio", horaLegible(clase.horaInicio))
                    DatoHorario("Espacio", clase.espacio)
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = { onGestionarTareas(clase); claseSeleccionada = null }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Agregar o eliminar tareas")
                    }
                }
            },
            confirmButton = { TextButton(onClick = { claseSeleccionada = null }) { Text("Cerrar") } }
        )
    }

}

@Composable
private fun MatrizHorarioSemanal(
    horario: List<AsignaturaHorario>,
    onClaseClick: (AsignaturaHorario) -> Unit
) {
    val dias = HorarioAcademico.dias
    val diaHoy = recordarDiaActual().value.codigo
    val scroll = rememberScrollState()
    val densidad = androidx.compose.ui.platform.LocalDensity.current

    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        val anchoColumna = (maxWidth / 3).coerceAtLeast(100.dp)
        androidx.compose.runtime.LaunchedEffect(diaHoy, maxWidth) {
            val indice = dias.indexOf(diaHoy)
            val anchoColumnaPx = with(densidad) { anchoColumna.toPx() }
            val centroColumna = indice * anchoColumnaPx + anchoColumnaPx / 2f
            val centroVisible = with(densidad) { maxWidth.toPx() / 2f }
            scroll.scrollTo((centroColumna - centroVisible).toInt().coerceAtLeast(0))
        }
        Column(Modifier.fillMaxWidth().horizontalScroll(scroll)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                dias.forEach { dia ->
                    val esHoy = dia == diaHoy
                    Box(
                        Modifier.width(anchoColumna).padding(3.dp)
                            .background(
                                if (esHoy) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                                EstiloGui.radio20
                            ).padding(vertical = 9.dp, horizontal = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            nombreDiaCortoHorario(dia) + if (esHoy) " · Hoy" else "",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (esHoy) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.Top) {
                dias.forEach { dia ->
                    val clases = horario.filter { it.diaClase == dia }
                        .sortedWith(compareBy<AsignaturaHorario> { it.horaInicio }.thenBy { it.horaFin }.thenBy { it.nombreAsignatura })
                    Column(
                        modifier = Modifier.width(anchoColumna).padding(horizontal = 2.dp, vertical = 3.dp),
                        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                    ) {
                        if (clases.isEmpty()) {
                            Box(
                                Modifier.fillMaxWidth().heightIn(min = 108.dp)
                                    .background(MaterialTheme.colorScheme.surface, EstiloGui.radio12)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, EstiloGui.radio12),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Sin actividades", style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center, modifier = Modifier.padding(5.dp))
                            }
                        } else {
                            clases.forEach { clase ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 108.dp).clickable { onClaseClick(clase) },
                                    shape = EstiloGui.radio12,
                                    color = if (dia == diaHoy) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surface,
                                    border = EstiloGui.borde(MaterialTheme.colorScheme.outlineVariant, 0.8f)
                                ) {
                                    Column(Modifier.padding(7.dp), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio4)) {
                                        Text(
                                            clase.nombreAsignatura,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (dia == diaHoy) MaterialTheme.colorScheme.onPrimaryContainer
                                                    else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 4,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Schedule, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(3.dp))
                                        Text(
                                            "${horaLegible(clase.horaInicio)}–${horaLegible(clase.horaFin)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Place, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(3.dp))
                                        Text(
                                            clase.espacio.ifBlank { "Sin espacio" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DatoHorario(etiqueta: String, valor: String) {
    Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio1)) {
        Text(etiqueta, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

private fun horaLegible(hora: Int): String = "%02d:00".format(hora)
private fun nombreDiaHorario(dia: String): String = when (dia) {
    "LUN" -> "Lunes"; "MAR" -> "Martes"; "MIE" -> "Miércoles"; "JUE" -> "Jueves"
    "VIE" -> "Viernes"; "SAB" -> "Sábado"; "DOM" -> "Domingo"; else -> dia
}
private fun nombreDiaCortoHorario(dia: String): String = when (dia) {
    "LUN" -> "Lunes"; "MAR" -> "Martes"; "MIE" -> "Miérc."; "JUE" -> "Jueves"
    "VIE" -> "Viernes"; "SAB" -> "Sábado"; "DOM" -> "Domingo"; else -> dia
}
