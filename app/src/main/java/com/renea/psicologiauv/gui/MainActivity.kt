package com.renea.psicologiauv.gui

import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.IconButton
import com.renea.psicologiauv.ui.theme.TokensVisuales
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.renea.psicologiauv.aplicacion.EstadoPerfil
import com.renea.psicologiauv.aplicacion.SesionApp
import com.renea.psicologiauv.data.ModoTema
import com.renea.psicologiauv.ui.app.ActualizacionesPlay
import com.renea.psicologiauv.ui.theme.PsicologiaUVTheme
import com.renea.psicologiauv.ui.theme.ondasFondoTematico


// ========================================================================
// MAIN ACTIVITY
// ========================================================================

class MainActivity : ComponentActivity() {

    private val sesion: SesionApp by viewModels { SesionApp.Factory(applicationContext) }
    private lateinit var actualizaciones: ActualizacionesPlay

    override fun onResume() {
        super.onResume()
        actualizaciones.consultar()
    }

    override fun onDestroy() {
        actualizaciones.cerrar()
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val lanzador = activityResultRegistry.register(
            "actualizacion_play", this, ActivityResultContracts.StartIntentSenderForResult()
        ) { }
        actualizaciones = ActualizacionesPlay(applicationContext, lanzador)

        setContent {
            val ajustes by sesion.preferencias.estado.collectAsStateWithLifecycle()
            val perfil = sesion.perfil.estado.collectAsStateWithLifecycle()
            val viewModel = remember(sesion) { ControlV(sesion, perfil, applicationContext) }
            val temaNeutro = ajustes.temaNeutro
            val oscuro = when (ajustes.tema) {
                ModoTema.SISTEMA -> androidx.compose.foundation.isSystemInDarkTheme()
                ModoTema.CLARO -> false
                ModoTema.OSCURO -> true
            }

            // Todas las pantallas leen el modo desde la configuración: se la reescribe con el modo elegido.
            val configuracionBase = androidx.compose.ui.platform.LocalConfiguration.current
            val configuracionTema = remember(configuracionBase, oscuro) {
                android.content.res.Configuration(configuracionBase).apply {
                    uiMode = (uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK.inv()) or
                            (if (oscuro) android.content.res.Configuration.UI_MODE_NIGHT_YES
                            else android.content.res.Configuration.UI_MODE_NIGHT_NO)
                }
            }

            // Íconos de las barras del sistema acordes al tema elegido.
            androidx.compose.runtime.DisposableEffect(oscuro) {
                enableEdgeToEdge(
                    statusBarStyle = androidx.activity.SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { oscuro },
                    navigationBarStyle = androidx.activity.SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { oscuro }
                )
                onDispose { }
            }

            val controlTema = remember(oscuro, temaNeutro) {
                com.renea.psicologiauv.ui.theme.ControlTema(
                    oscuro = oscuro,
                    alternar = { sesion.preferencias.elegirTema(if (oscuro) ModoTema.CLARO else ModoTema.OSCURO) },
                    neutro = temaNeutro,
                    alternarNeutro = { sesion.preferencias.temaNeutro(!temaNeutro) }
                )
            }

            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalConfiguration provides configuracionTema,
                com.renea.psicologiauv.ui.theme.LocalControlTema provides controlTema
            ) {
                val lineaParaTema = if (temaNeutro) null else viewModel.programa.estudiante?.linea
                PsicologiaUVTheme(linea = lineaParaTema, darkTheme = oscuro) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
                            when {
                                !ajustes.avisoAceptado -> AvisoInicialPsicoRuta(sesion.preferencias::aceptarAviso)
                                perfil.value is EstadoPerfil.Disponible -> PsicologiaUVApp(
                                    viewModel = viewModel,
                                    mostrarBienvenidaInicial = ajustes.bienvenidaPendiente,
                                    onBienvenidaTerminada = sesion.preferencias::finalizarBienvenida
                                )
                                else -> RecuperarPerfilClasico(perfil.value, viewModel)
                            }
                        }
                        if (actualizaciones.lista) {
                            AvisoActualizacionLista(
                                onReiniciar = actualizaciones::reiniciar,
                                error = actualizaciones.error,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }
}




// ========================================================================
// AVISO DE ACTUALIZACIÓN LISTA: Play ya la descargó; falta reiniciar la app.
// ========================================================================

@Composable
private fun AvisoActualizacionLista(
    onReiniciar: () -> Unit,
    error: Boolean,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(colores.inverseSurface)
            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (error) "No se pudo instalar. Puedes reintentar." else "Actualización lista para instalar",
            style = MaterialTheme.typography.bodyMedium,
            color = colores.inverseOnSurface,
            modifier = Modifier.weight(1f)
        )
        androidx.compose.material3.TextButton(onClick = onReiniciar) {
            Text(
                text = "Reiniciar",
                color = colores.inversePrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ========================================================================
// AVISO DE USO: se presenta en la primera apertura y queda disponible
// como confirmación inicial, sin sustituir una política de privacidad web.
// ========================================================================

@Composable
private fun AvisoInicialPsicoRuta(
    onContinuar: () -> Unit
) {
    var confirmacionLectura by rememberSaveable { mutableStateOf(false) }
    val colores = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colores.background)
            // Fuera de cualquier Scaffold: gestionamos los insets del sistema
            // para que el contenido no quede oculto bajo la barra de estado,
            // la barra de navegación o los recortes de pantalla (Android 15+).
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(colores.surface)
                .border(1.dp, colores.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                .padding(22.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(colores.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = colores.onPrimaryContainer,
                    modifier = Modifier.size(39.dp)
                )
            }

            Text(
                text = "PsicoRuta UV",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colores.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Antes de comenzar",
                style = MaterialTheme.typography.titleMedium,
                color = colores.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Una herramienta educativa para consultar y organizar información académica.",
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            AvisoItem(
                icono = Icons.Filled.School,
                titulo = "Uso informativo",
                descripcion = "Contrasta la información académica importante con las fuentes y los canales oficiales de la Universidad. La aplicación no los sustituye."
            )
            AvisoItem(
                icono = Icons.Filled.PrivacyTip,
                titulo = "Privacidad",
                descripcion = "Evita introducir datos personales sensibles o información que no sea necesaria. La política de privacidad completa está disponible en la ficha de la aplicación en Google Play."
            )
            AvisoItem(
                icono = Icons.Filled.Save,
                titulo = "Copias de seguridad",
                descripcion = "Tus datos se guardan estrictamente de forma local por privacidad y NO se suben a la nube. Desinstalar la app o perder el dispositivo borrará tus datos locales de forma definitiva. Exporta periódicamente una copia de seguridad y guárdala en un lugar seguro."
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colores.surfaceVariant.copy(alpha = 0.55f))
                    .clickable { confirmacionLectura = !confirmacionLectura }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = confirmacionLectura,
                    onCheckedChange = { confirmacionLectura = it }
                )
                Text(
                    text = "He leído y comprendido este aviso.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = onContinuar,
                enabled = confirmacionLectura,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colores.primary,
                    contentColor = colores.onPrimary
                )
            ) {
                Text("Continuar", fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Este aviso no sustituye la política de privacidad completa.",
                style = MaterialTheme.typography.labelSmall,
                color = colores.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AvisoItem(
    icono: ImageVector,
    titulo: String,
    descripcion: String
) {
    val colores = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(colores.primaryContainer.copy(alpha = 0.75f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = colores.onPrimaryContainer,
                modifier = Modifier.size(21.dp)
            )
        }
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colores.onSurface
            )
            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = colores.onSurfaceVariant
            )
        }
    }
}


// ========================================================================
// PANTALLAS DE LA APP
// ========================================================================

enum class PantallasApp(
    val leyenda: String,
    val icono: ImageVector
) {

    USUARIO(
        leyenda = "Perfil",
        icono = Icons.Filled.Person
    ),

    PENSUM(
        leyenda = "Pensum",
        icono = Icons.Filled.Home
    ),

    GRADO(
        leyenda = "Grado",
        icono = Icons.Filled.School
    ),

    TRABAJO_GRADO(
        leyenda = "Trabajo de grado",
        icono = Icons.Filled.Description
    ),

    AVANCE(
        leyenda = "Avance",
        icono = Icons.AutoMirrored.Filled.TrendingUp
    ),

    PRACTICAS(
        leyenda = "Prácticas",
        icono = Icons.Filled.Work
    ),

    PRACTICAS_INTRO(
        leyenda = "Prácticas profesionales",
        icono = Icons.Filled.Work
    ),

    REGLAMENTO_TRABAJO_GRADO(
        leyenda = "Reglamento de trabajo de grado",
        icono = Icons.Filled.Description
    ),

    LINEA_SOCIAL("Psicología Social", IconosAcademicosGui.Groups),
    LINEA_ORGANIZACIONAL("Psicología Organizacional", IconosAcademicosGui.CorporateFare),
    LINEA_EDUCATIVA("Psicología Educativa", IconosAcademicosGui.School),
    LINEA_CLINICA_NEURO("Psicología Clínica y Neuropsicología", IconosAcademicosGui.Psychology)
}


// ========================================================================
// APP PRINCIPAL
// ========================================================================

@Composable
fun PsicologiaUVApp(
    viewModel: ControlV,
    mostrarBienvenidaInicial: Boolean = false,
    onBienvenidaTerminada: () -> Unit = {}
) {

    var historial by rememberSaveable { mutableStateOf(NavegacionAcademica.inicio()) }
    val destinoActual = PantallasApp.valueOf(historial.last())
    val estadoVistas = rememberSaveableStateHolder()

    fun navegar(destino: PantallasApp) {
        historial = NavegacionAcademica.abrir(historial, destino)
    }

    BackHandler(enabled = historial.size > 1) {
        historial = NavegacionAcademica.volver(historial)
    }

    // ====================================================================
    // SCAFFOLD
    // ====================================================================

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (viewModel.programa.estudiante != null && NavegacionAcademica.mostrarBarra(destinoActual)) {
                BarraNavegacionAcademicaGui(destinoActual, onSeleccionar = { destino ->
                    historial = NavegacionAcademica.seleccionar(historial, destino)
                })
            }
        }
    ) { paddingInterno ->

        val estudiante =
            viewModel.programa.estudiante


        // ================================================================
        // SIN ESTUDIANTE
        // ================================================================

        if (estudiante == null) {

            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(paddingInterno),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text =
                        "No se pudo cargar la información del estudiante.",

                    color =
                        MaterialTheme.colorScheme.onBackground,

                    style =
                        MaterialTheme.typography.bodyMedium
                )
            }

            return@Scaffold
        }


        // ================================================================
        // PÁGINAS
        // ================================================================

        // Fondo temático global: ondas vectoriales de la paleta activa.
        val temaPantalla = com.renea.psicologiauv.ui.theme.LocalTemaLinea.current
        val temaOscuro = com.renea.psicologiauv.ui.theme.LocalControlTema.current.oscuro
        val fondoTematico = if (temaOscuro) temaPantalla.fondoOscuro else temaPantalla.fondoClaro

        Box(
            modifier = Modifier
                .padding(paddingInterno)
                .fillMaxSize()
                // Scaffold ya reserva las barras del sistema o la barra inferior.
                .consumeWindowInsets(paddingInterno)
                .background(fondoTematico)
                .ondasFondoTematico()
        ) {

            // Navegación directa: cada pantalla ocupa el espacio disponible
            // sin pasar por un Pager intermedio. Las pantallas secundarias
            // tienen un pequeño encabezado propio para que el botón de regreso
            // quede cerca del contenido y no flotando a distancia.
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                if (destinoActual != PantallasApp.USUARIO) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = TokensVisuales.margenPantalla),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BotonNavegacionSuperiorGui(
                            icono = IconosAcademicosGui.Home,
                            descripcion = "Volver al perfil principal",
                            onClick = { historial = NavegacionAcademica.inicio() }
                        )
                        // Los detalles y enlaces contextuales pueden volver sin perder el origen.
                        if (!NavegacionAcademica.mostrarBarra(destinoActual) || historial.size > 2) {
                            BotonNavegacionSuperiorGui(
                                icono = Icons.AutoMirrored.Filled.ArrowBack,
                                descripcion = "Volver a la pantalla anterior",
                                onClick = { historial = NavegacionAcademica.volver(historial) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    estadoVistas.SaveableStateProvider(destinoActual.name) {
                        when (destinoActual) {

                        // ====================================================
                        // PERFIL
                        // ====================================================

                        PantallasApp.USUARIO -> {

                            PantallaPerfil(
                                viewModel = viewModel,
                                mostrarBienvenidaInicial = mostrarBienvenidaInicial,
                                onBienvenidaTerminada = onBienvenidaTerminada,
                                onNavigate = { destino ->
                                    navegar(if (destino == PantallasApp.PRACTICAS) PantallasApp.PRACTICAS_INTRO else destino)
                                }
                            )
                        }


                        // ====================================================
                        // PENSUM
                        // ====================================================

                        PantallasApp.PENSUM -> {

                            PantallaPensum(
                                estudiante = estudiante,
                                viewModel = viewModel,
                                onNavigate = { destino ->
                                    navegar(destino)
                                }
                            )
                        }


                        // ====================================================
                        // GRADO
                        // ====================================================

                        PantallasApp.GRADO -> {

                            PantallaGrado(
                                programa =
                                    viewModel.programa
                            )
                        }


                        // ====================================================
                        // TRABAJO DE GRADO
                        // ====================================================

                        PantallasApp.TRABAJO_GRADO -> {

                            PantallaTrabajoGrado(
                                programa = viewModel.programa,
                                onVerReglamento = {
                                    navegar(PantallasApp.REGLAMENTO_TRABAJO_GRADO)
                                }
                            )
                        }


                        // ====================================================
                        // REGLAMENTO DEL TRABAJO DE GRADO
                        // ====================================================

                        PantallasApp.REGLAMENTO_TRABAJO_GRADO -> {

                            PantallaReglamentoTrabajoGrado()
                        }


                        // ====================================================
                        // AVANCE
                        // ====================================================

                        PantallasApp.AVANCE -> {

                            PantallaAvance(
                                programa =
                                    viewModel.programa,

                                viewModel =
                                    viewModel
                            )
                        }


                        // ====================================================
                        // PRÁCTICAS
                        // ====================================================

                        PantallasApp.PRACTICAS_INTRO -> {

                            PantallaPracticasIntro(
                                programa = viewModel.programa,
                                onEvaluar = {
                                    navegar(PantallasApp.PRACTICAS)
                                },
                                onLineaSeleccionada = { linea -> navegar(linea.destinoInformativo()) }
                            )
                        }

                        PantallasApp.LINEA_SOCIAL -> PantallaLineaInformativa(LineaInformativaPracticas.SOCIAL)
                        PantallasApp.LINEA_ORGANIZACIONAL -> PantallaLineaInformativa(LineaInformativaPracticas.ORGANIZACIONAL)
                        PantallasApp.LINEA_EDUCATIVA -> PantallaLineaInformativa(LineaInformativaPracticas.EDUCATIVA)
                        PantallasApp.LINEA_CLINICA_NEURO -> PantallaLineaInformativa(LineaInformativaPracticas.CLINICA_NEUROPSICOLOGIA)

                        PantallasApp.PRACTICAS -> {

                            PantallaPracticas(
                                programa =
                                    viewModel.programa,
                                viewModel =
                                    viewModel
                            )
                        }


                        }
                    }
                }
            }
        }
    }
}

/** Botón visual compacto con área táctil completa, independiente del tema activo. */
@Composable
private fun BotonNavegacionSuperiorGui(
    icono: ImageVector,
    descripcion: String,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, modifier = Modifier.size(TokensVisuales.objetivoTactilMinimo)) {
        Box(
            Modifier.size(32.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(TokensVisuales.bordeSutil, MaterialTheme.colorScheme.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, contentDescription = descripcion, tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(TokensVisuales.iconoSecundario))
        }
    }
}
