@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.renea.psicologiauv.mapa

import android.Manifest
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.ImageVector
import android.location.LocationManager
import androidx.core.location.LocationManagerCompat
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.platform.LocalConfiguration
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.renea.psicologiauv.model.AsignaturaHorario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.ceil

@Composable
internal fun MinimapaInicio(horario: List<AsignaturaHorario>, perfil: Int, solicitado: String?, catalogoLegible: Boolean, compacto: Boolean, consumido: () -> Unit) {
    val ctx = LocalContext.current
    val datos by produceState<Result<Campus>?>(null, ctx) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val bytes = ctx.assets.open("mapa/melendez.tsv").use { it.readBytes() }
                val hash = java.security.MessageDigest.getInstance("SHA-256").digest(bytes)
                    .joinToString("") { "%02x".format(it.toInt() and 255) }
                require(hash == Campus.SHA)
                Campus(bytes.decodeToString(throwOnInvalidSequence = true).reader())
            }
        }
    }
    val campus = datos?.getOrNull()
    if (campus == null) {
        Text(if (datos == null) "Cargando campus…" else "Mapa local no disponible")
        return
    }
    key(perfil, horario) { TarjetaCampus(campus, horario, perfil, solicitado, catalogoLegible, compacto, consumido) }
}

@Composable
private fun TarjetaCampus(campus: Campus, horario: List<AsignaturaHorario>, perfil: Int, solicitado: String?, catalogoLegible: Boolean, compacto: Boolean, consumido: () -> Unit) {
    val ctx = LocalContext.current
    var ilustrado by opcionAtlas()
    val paquete by MapasLocales.estado.collectAsState()
    val archivo = paquete.archivo?.takeIf { paquete.activo }
    var preferir by rememberSaveable { mutableStateOf(true) }
    var verPosicion by remember { mutableStateOf(false) }
    var porteriaMarcada by rememberSaveable { mutableStateOf<String?>(null) }
    val ventana = LocalView.current
    val prefs = remember { ctx.getSharedPreferences("mapa_local", Context.MODE_PRIVATE) }
    val prefAuto = "auto_$perfil"
    val prefPausa = "pausa_$perfil"
    var auto by remember { mutableStateOf(prefs.getBoolean(prefAuto,false)) }
    var pausa by remember { mutableStateOf(prefs.getString(prefPausa,null)) }
    var opciones by rememberSaveable { mutableStateOf(false) }
    var ampliado by rememberSaveable { mutableStateOf(false) }
    var completa by rememberSaveable { mutableStateOf(false) }
    var manual by rememberSaveable { mutableStateOf<String?>(null) }
    var navegar by rememberSaveable { mutableStateOf(false) }
    var consulta by rememberSaveable { mutableStateOf("") }
    var buscar by rememberSaveable { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    var reintento by remember { mutableIntStateOf(0) }
    var permitido by remember { mutableStateOf(permiso(ctx)) }
    var elegir by rememberSaveable { mutableStateOf<String?>(null) }
    var esperaPermiso by rememberSaveable { mutableStateOf(false) }
    var salirPor by rememberSaveable { mutableStateOf<String?>(null) }
    var frente by rememberSaveable { mutableStateOf(true) }
    var centrar by rememberSaveable { mutableStateOf(true) }
    var rechazo by rememberSaveable { mutableStateOf(false) }
    val proveedor = remember(ctx) { ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager }
    var encendido by remember { mutableStateOf(LocationManagerCompat.isLocationEnabled(proveedor)) }
    var activarAuto by rememberSaveable { mutableStateOf(false) }
    val permisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        permitido = permiso(ctx)
        rechazo = !permitido
        if (activarAuto && permitido) {
            auto = true
            prefs.edit().putBoolean(prefAuto,true).apply()
        }
        activarAuto = false
    }
    fun solicitar(automatico: Boolean) {
        activarAuto = automatico
        permisos.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION))
    }
    val ciclo by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    val activo = ciclo == Lifecycle.State.RESUMED && (visible || ampliado)
    var hora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activo) {
        while (activo) {
            permitido = permiso(ctx)
            val disponible = LocationManagerCompat.isLocationEnabled(proveedor)
            if (disponible != encendido) { encendido = disponible; reintento++ }
            val ahora = System.currentTimeMillis()
            if (ahora / 60000 != hora / 60000) hora = ahora
            delay(3500L)
        }
    }
    val clases = remember(horario) { horario.groupBy { codigo(it.espacio) } }
    val propios = remember(clases) { clases.keys.mapNotNull { campus.edificios[it] }.filterNot { it.id in Campus.enRevision } }
    val citas = remember(horario,hora) { proximas(horario,hora) }
    val actuales = remember(horario,hora) { enCurso(horario, hora) }
    val proxima = citas.firstOrNull()
    val conflicto = proxima != null && citas.takeWhile { it.inicio == proxima.inicio }
        .size > 1
    val sugerido = proxima?.takeUnless { conflicto }?.let { campus.edificios[codigo(it.clase.espacio)] }
        ?.takeUnless { it.id in Campus.enRevision }
    val destino = campus.edificios[manual] ?: sugerido
    val mostrar = (propios + listOfNotNull(destino)).distinctBy { it.id }
    val previa = catalogoLegible && proxima?.previa == true && !conflicto && proxima.clave != pausa && manual == null
    val enRuta = destino != null && destino.id !in Campus.enRevision && (navegar || (previa && auto && permitido))
    LaunchedEffect(enRuta, navegar) {
        if (enRuta && !navegar) { completa = false; centrar = true }
    }
    val sesion = if (navegar) "manual:$manual" else proxima?.clave.orEmpty()
    val entrada = if (navegar) campus.puertas.firstOrNull { it.nombre == salirPor } else null
    val seguir = enRuta && entrada == null
    fun detener() {
        if (proxima?.previa == true && destino == sugerido) {
            pausa = proxima.clave
            prefs.edit().putString(prefPausa,pausa).apply()
        }
        navegar = false
        manual = null
        salirPor = null
        verPosicion = false
        completa = false
        centrar = true
        reintento++
    }
    var avisoLlegada by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(avisoLlegada) {
        if (avisoLlegada != null) { delay(12000L); avisoLlegada = null }
    }
    val lectura = posicion(campus, activo && permitido && encendido && !opciones && (seguir || verPosicion),
        "$sesion/$reintento", if (seguir) destino?.let { campus.puntos[it.nodo] } else null) {
        if (seguir) {
            avisoLlegada = "Estás cerca del edificio ${destino?.id}. Verifica el acceso."
            detener()
        }
    }
    val gps = lectura?.punto
    val dentro = gps?.takeIf(campus::dentro)
    val ajuste = remember(lectura) { dentro?.takeIf { (lectura?.precision ?: 101f) <= 25f }?.let(campus::ajustar) }
    val origen = entrada?.nodo
    val estadoGps = when {
        !permitido -> if (rechazo) "Activa la ubicación precisa en los permisos de PsicoRuta." else "Activar mi ubicación"
        !encendido -> "Activa la ubicación del teléfono"
        lectura == null -> "Buscando señal GPS…"
        dentro == null -> "Fuera del campus"
        lectura.precision > 25f -> "Ubicación aproximada · ±${ceil(lectura.precision).toInt()} m"
        else -> "Mi ubicación · ±${ceil(lectura.precision).toInt()} m"
    }
    fun localizar() {
        verPosicion = !seguir
        if (!permiso(ctx)) {
            if (rechazo) ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:${ctx.packageName}")))
            else solicitar(false)
        } else if (!encendido) ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        centrar = true
        completa = false
        reintento++
    }
    val resultado by key(enRuta, origen, ajuste, destino, preferir) {
        produceState<Result<Ruta?>?>(null) {
            if (enRuta && origen == null && ajuste != null && destino != null) {
                value = withContext(Dispatchers.Default) {
                    Result.success(campus.desdeSendero(ajuste, destino.nodo, preferir) { !isActive })
                }
            } else if (enRuta && origen != null && destino != null) {
                value = withContext(Dispatchers.Default) {
                    Result.success(campus.ruta(origen, destino.nodo, preferir) { !isActive })
                }
            }
        }
    }
    val ruta = resultado?.getOrNull()
    fun seleccionar(e: Edificio?) {
        if (e != null) {
            if (e == destino && enRuta) { buscar = false; ampliado = true; return }
            verPosicion = false
            centrar = false
            completa = false
            salirPor = null
            manual = e.id
            navegar = false
            consulta = ""
            buscar = false
        }
        ampliado = true
    }
    LaunchedEffect(solicitado) {
        solicitado?.let { id ->
            val e = campus.edificios[id]
            seleccionar(e)
            if (e == null) { consulta = id; buscar = true }
            consumido()
        }
    }
    fun cerrarMapa() {
        opciones = false
        ampliado = false
        buscar = false
        consulta = ""
        if (!navegar) { manual = null; centrar = true; completa = false }
        verPosicion = false
        porteriaMarcada = null
    }
    val materia = proxima?.clase
    val titulo = when {
        manual != null -> "Edificio $manual"
        conflicto -> "Clases simultáneas"
        materia == null -> "Campus Meléndez"
        proxima.previa -> "Clase en ${proxima.minutos} min"
        else -> "Próxima clase"
    }
    val detalle = if (manual != null) destino?.nombre.orEmpty() else materia?.run {
        "$nombreAsignatura · $diaClase ${horaInicio.toString().padStart(2,'0')}:00–${horaFin.toString().padStart(2,'0')}:00 · " +
            if (espacio.isBlank() || espacio == "—" || espacio == "Sin espacio") "Aula por confirmar" else espacio
    } ?: "Busca un edificio por código o nombre"
    fun iniciar(id: String) {
        if (id in Campus.enRevision) { seleccionar(campus.edificios[id]); return }
        elegir = id
        buscar = false
        opciones = false
    }
    fun empezar(id: String, puerta: Entrada?) {
        if (id in Campus.enRevision) return
        porteriaMarcada = null
        verPosicion = false
        buscar = false
        manual = id
        salirPor = puerta?.nombre
        navegar = true
        elegir = null
        esperaPermiso = false
        ampliado = true
        completa = puerta != null
        centrar = puerta == null
        frente = true
        reintento++
    }
    fun marcar(e: Entrada) {
        if (destino != null && destino.id !in Campus.enRevision) empezar(destino.id, e)
        else {
            porteriaMarcada = e.nombre
            ampliado = true
            buscar = true
        }
    }
    @Composable
    fun panel(grande: Boolean) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f).padding(top=4.dp)) {
                Text(if (enRuta) "RUTA A PIE" else "CAMPUS MELÉNDEZ",
                    style=MaterialTheme.typography.labelMedium, color=MaterialTheme.colorScheme.primary)
                Text(titulo, style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.Bold)
            }
            IconButton(onClick={ buscar = !grande || !buscar; ampliado = true }) { Icon(Icons.Default.Search,"Buscar edificio") }
            if (grande) IconButton(onClick={ opciones = true }) { Icon(Icons.Default.Settings,"Opciones del mapa") }
            if (grande) IconButton(onClick={ cerrarMapa() }) { Icon(Icons.Default.Close,"Cerrar mapa") }
        }
        if (!enRuta) avisoLlegada?.let { Text(it,style=MaterialTheme.typography.labelLarge) }
        Text(detalle,style=MaterialTheme.typography.bodyMedium)
        actuales.forEach { clase ->
            Text("En curso · ${clase.nombreAsignatura} · ${clase.espacio} · hasta ${clase.horaFin}:00",
                style=MaterialTheme.typography.bodySmall)
        }
        if (destino != null && destino.id in Campus.enRevision) Text("Código en revisión. Ruta desactivada para este edificio.")
        porteriaMarcada?.let { nombre ->
            TextButton(onClick = { porteriaMarcada = null }) { Text("Entrada por $nombre · Quitar") }
        }
        if (!catalogoLegible) {
            Text("Horario guardado sin verificar. Seguimiento automático en pausa.",
                style=MaterialTheme.typography.bodySmall)
        }
        if (grande && buscar) {
            OutlinedTextField(consulta,{ consulta=it },Modifier.fillMaxWidth(),singleLine=true,
                label={ Text("Código o nombre") })
            val resultados = remember(consulta) { campus.buscar(consulta) }
            if (consulta.isBlank()) {
                Text("Porterías", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                FlowRow(Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    campus.puertas.forEachIndexed { i, e ->
                        val marcada = porteriaMarcada == e.nombre
                        FilterChip(selected = marcada, onClick = { marcar(e) },
                            label = { Text("${i + 1} · ${e.nombre}") })
                    }
                }
            }
            campus.puertas.filter { consulta.isNotBlank() && it.nombre.contains(consulta.trim(), true) }.forEach { e ->
                TextButton(onClick = { marcar(e) }) { Text("Portería · ${e.nombre}") }
            }
            if (resultados.isEmpty() && campus.puertas.none { it.nombre.contains(consulta.trim(), true) }) Text("Sin coincidencias en Meléndez")
            Column(Modifier.heightIn(max=210.dp).verticalScroll(rememberScrollState())) {
                resultados.forEach { e ->
                    TextButton(onClick={ seleccionar(e) },modifier=Modifier.fillMaxWidth()) {
                        Text("${e.id} · ${e.nombre}" + if (e in propios) " · Mis clases" else "",
                            Modifier.fillMaxWidth())
                    }
                }
            }
        }
        if (conflicto && manual == null) {
            Text("Elige una clase para ver su recorrido.")
            citas.takeWhile { it.inicio == proxima?.inicio }.forEach { c ->
                val e = campus.edificios[codigo(c.clase.espacio)]
                TextButton(onClick={seleccionar(e)},enabled=e!=null) {
                    Text("${c.clase.nombreAsignatura} · ${c.clase.espacio}")
                }
            }
        }

        // La misma acción de ubicación se presenta sobre la miniatura y en el panel ampliado.
        val mostrarControlUbicacion = entrada == null && !seguir
        val ubicacionActiva = verPosicion && permitido && encendido
        val alternarUbicacion: () -> Unit = {
            if (ubicacionActiva) verPosicion = false else localizar()
        }
        val mostrarComoLlegar = !enRuta && destino != null && destino.id !in Campus.enRevision
        @Composable
        fun BotonComoLlegar(modifier: Modifier = Modifier) {
            Button(onClick = {
                destino?.let { edificio ->
                    val fija = campus.puertas.find { it.nombre == porteriaMarcada }
                    if (fija != null) empezar(edificio.id, fija) else iniciar(edificio.id)
                }
            }, modifier = modifier, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                Icon(Icons.AutoMirrored.Filled.DirectionsWalk, null, Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text("Cómo llegar", style = MaterialTheme.typography.labelLarge)
            }
        }

        val caja = if (grande && ilustrado) Modifier.fillMaxWidth().aspectRatio(8f/9f)
            else Modifier.fillMaxWidth().height(if (grande) (LocalConfiguration.current.screenHeightDp.dp * .48f).coerceIn(220.dp, 540.dp) else 212.dp)
        Box(caja.clip(RoundedCornerShape(16.dp))) {
            Plano(campus,mostrar,destino,if(enRuta) ruta else null,dentro,grande,completa,
                Modifier.fillMaxSize(), centrar = centrar && entrada == null, orientar = enRuta && frente,
                precision = lectura?.precision, reinicio = reintento, ilustrado = ilustrado, detalle = archivo, alEntrada = ::marcar, alTocar = ::seleccionar)
            AtribucionMapa(Modifier.align(Alignment.BottomStart).padding(4.dp))
            if (!grande) {
                Row(Modifier.align(Alignment.TopEnd).padding(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (mostrarControlUbicacion) {
                        Surface(onClick = alternarUbicacion, shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                            Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Default.MyLocation, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(if (ubicacionActiva) "Ocultar ubicación" else "Mi ubicación",
                                    style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    Surface(onClick = { ampliado = true }, modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Fullscreen, "Abrir pantalla del mapa", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        @Composable
        fun ControlesMapa() {
            ControlPlano(if (completa) Icons.Default.ZoomIn else Icons.Default.ZoomOutMap,
                if (completa) "Vista cercana" else if (enRuta) "Ruta completa" else "Toda la universidad") { completa = !completa }
            ControlPlano(Icons.Default.MyLocation, "Centrar en mi ubicación") {
                if (entrada != null && destino != null) iniciar(destino.id) else localizar()
            }
            if (enRuta) ControlPlano(if (frente && !completa) Icons.Default.Navigation else Icons.Default.Explore,
                if (frente && !completa) "Norte arriba" else "Camino al frente") {
                frente = !frente || completa
                completa = false
                reintento++
            }
            Surface(shape=RoundedCornerShape(12.dp),
                color=MaterialTheme.colorScheme.surface.copy(alpha=.94f)) {
                Text(when {
                    completa && ruta != null -> "Ruta completa"
                    completa -> "Vista del campus"
                    enRuta && frente -> "Camino al frente"
                    else -> "Norte arriba"
                },Modifier.padding(horizontal=6.dp,vertical=6.dp), style=MaterialTheme.typography.labelMedium)
            }
        }
        if (grande) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ControlesMapa()
            }
        } else {
            FlowRow(Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically) {
                ControlesMapa()
                if (mostrarComoLlegar) BotonComoLlegar()
            }
            if (mostrarControlUbicacion && ubicacionActiva) {
                Text(estadoGps, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (enRuta) {
            Surface(shape=RoundedCornerShape(18.dp),color=MaterialTheme.colorScheme.surfaceContainerHigh) {
                Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    val camino = ruta
                    if (camino != null) {
                        val minutos = camino.minutosAPie()
                        val llegada = java.util.Date(hora + minutos * 60000L)
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                            DatoRuta("$minutos min","A pie")
                            DatoRuta("${camino.metros} m","Recorrido")
                            DatoRuta(android.text.format.DateFormat.getTimeFormat(ctx).format(llegada),"Llegada aprox.")
                        }
                        if (proxima != null && destino == sugerido && llegada.time > proxima.inicio)
                            Text("La llegada estimada es después del inicio de clase.")
                        HorizontalDivider()
                    }
                    Text("Desde · " + (entrada?.nombre ?: "Mi ubicación"), style=MaterialTheme.typography.titleSmall)
                    if (entrada != null) Text("Origen fijo · Cambia a Mi ubicación para seguir tus pasos.",
                        style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(when {
                        seguir && ajuste == null && dentro != null && (lectura?.precision ?: 100f) <= 25f -> "Acércate a un sendero o elige una entrada."
                        seguir && ajuste == null -> "$estadoGps. Puedes elegir una entrada."
                        camino == null && resultado == null -> "Calculando recorrido…"
                        camino == null -> "Sin ruta. Cambia el punto de partida."
                        destino != null -> campus.aviso(destino, camino)
                        else -> "Recorrido aproximado."

                    }, style=MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (grande && mostrarControlUbicacion) TextButton(onClick = alternarUbicacion) {
            Icon(Icons.Default.MyLocation,null,Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (ubicacionActiva) "Ocultar ubicación · $estadoGps" else "Mi ubicación")
        }
        if (manual != null && !navegar || enRuta && destino != null || grande && mostrarComoLlegar ||
            !grande && !enRuta && !mostrarComoLlegar) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp), verticalAlignment=Alignment.CenterVertically) {
                if (manual != null && !navegar) TextButton(onClick={manual=null; centrar=true}) { Text("Mis edificios") }
                if (enRuta && destino != null) {
                    TextButton(onClick={ iniciar(destino.id) }, modifier=Modifier.weight(1f)) { Text("Cambiar origen") }
                    FilledTonalButton(onClick={detener()}, modifier=Modifier.weight(1f), colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)) { Text("Detener ruta") }
                } else if (grande && mostrarComoLlegar) BotonComoLlegar(Modifier.weight(1f))
                else if (!grande && !mostrarComoLlegar) FilledTonalButton(onClick={ampliado=true},modifier=Modifier.weight(1f)) { Text("Explorar campus") }
            }
        }
        if (grande && destino != null) {
            clases[destino.id].orEmpty().forEach {
                val franja = if (it.horaFin > it.horaInicio) "${it.diaClase} ${it.horasClase}" else "Horario por confirmar"
                Text("$franja · ${it.nombreAsignatura} · Gr. ${it.grupo} · ${it.espacio}",
                    style=MaterialTheme.typography.bodySmall)
            }
        }
    }
    com.renea.psicologiauv.gui.TarjetaTematicaGui(
        modifier = Modifier.fillMaxWidth().onGloballyPositioned {
            val b = it.boundsInWindow()
            visible = b.height > 1f && b.bottom > 0f && b.top < ventana.height &&
                b.right > 0f && b.left < ventana.width
        }
    ) {
        Column(Modifier.fillMaxWidth().animateContentSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (compacto && !enRuta && !conflicto && avisoLlegada == null && catalogoLegible && !ampliado) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(.34f).height(112.dp).clip(RoundedCornerShape(14.dp))) {
                        Plano(campus, mostrar, destino, null, dentro, false, false,
                            Modifier.fillMaxSize(), centrar = true, precision = lectura?.precision, ilustrado = ilustrado, detalle = archivo, alTocar = ::seleccionar)
                        AtribucionMapa(Modifier.align(Alignment.BottomStart).padding(2.dp), compacta = true)
                    }
                    Column(Modifier.weight(.66f)) {
                        Text(titulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(detalle, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { if (destino == null) ampliado = true else iniciar(destino.id) }) {
                            Text(if (destino == null) "Explorar campus" else "Cómo llegar")
                        }
                    }
                }
            } else if (!ampliado) panel(false) else Spacer(Modifier.height(160.dp))
        }
    }
    if (ampliado) {
        fun cerrar() {
            if (opciones) opciones = false
            else if (buscar) { buscar=false; consulta="" }
            else cerrarMapa()
        }
        Dialog(onDismissRequest=::cerrar,properties=DialogProperties(usePlatformDefaultWidth=false)) {
            Surface(Modifier.fillMaxSize()) {
                Column(Modifier.safeDrawingPadding().verticalScroll(if (opciones) rememberScrollState() else rememberScrollState()).padding(16.dp),
                    verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    if (!opciones) {
                        panel(true)
                    } else {
                        TextButton(onClick = { opciones = false }) { Text("Volver al mapa") }
                        Text("Opciones del mapa", style = MaterialTheme.typography.headlineSmall)
                        Text("Ubicación y recorridos", style = MaterialTheme.typography.titleLarge)
                    if (enRuta && destino != null) {
                        TextButton(onClick={ iniciar(destino.id) }) { Text("Cambiar punto de partida") }
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth()) {
                        Text("Seguimiento automático 30 min antes",Modifier.weight(1f))
                        Switch(checked=auto && permitido,onCheckedChange={ valor ->
                            if (valor && !permiso(ctx)) solicitar(true)
                            else {
                                auto=valor; permitido=permiso(ctx)
                                prefs.edit().putBoolean(prefAuto,valor).apply()
                            }
                        })
                    }
                    Text("El GPS se usa solo con el mapa visible. Para iniciar fuera del campus, elige una entrada. " +
                        "Sin GPS puedes elegirla manualmente. No se guarda tu posición.",
                        style=MaterialTheme.typography.bodySmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Mapa sin conexión", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                        com.renea.psicologiauv.gui.IlustracionRuta(com.renea.psicologiauv.gui.ArteRuta.MAPA, Modifier.size(76.dp))
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Atlas ilustrado de Cali", Modifier.weight(1f))
                        Switch(checked = ilustrado, onCheckedChange = {
                            ilustrado = it
                            ctx.guardarAtlas(it)
                        })
                    }
                    ControlCartografia()
                    Text("Datos de © OpenStreetMap contributors · openstreetmap.org/copyright · ODbL 1.0")
                    }
                }
            }
        }
    }
    LaunchedEffect(esperaPermiso, permitido, encendido, elegir) {
        if (esperaPermiso && permitido && encendido) elegir?.let { empezar(it, null) }
    }
    elegir?.let { id ->
        campus.edificios[id]?.let { edificio ->
            OrigenRuta(campus, edificio, estadoGps, gps?.takeIf { (lectura?.precision ?: 100f) <= 25f }, preferir, { preferir = it }, { elegir = null; esperaPermiso = false; verPosicion = false }, {
                if (!permitido || !encendido) { esperaPermiso = true; localizar() } else empezar(id, null)
            }) { empezar(id, it) }
        }
    }

}

@Composable
private fun ControlCartografia() {
    val c = LocalContext.current.applicationContext
    val estado by MapasLocales.estado.collectAsState()
    val importar = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it != null) MapasLocales.importar(c,it)
    }
    var confirmar by remember { mutableStateOf(false) }
    HorizontalDivider()
    Text("Detalle de Meléndez",style=MaterialTheme.typography.titleMedium)
    Text(if (estado.archivo != null) "Detalle local instalado · 2,28 MB"
        else "Mapa básico incluido. El detalle añade canchas, calles y zonas verdes.")
    if (estado.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (estado.mensaje.isNotEmpty()) Text(estado.mensaje)
    if (estado.archivo != null) {
        Row(Modifier.fillMaxWidth()) {
            Text("Mostrar mapa detallado",Modifier.weight(1f))
            Switch(estado.activo,{ MapasLocales.activar(c,it) },enabled=!estado.ocupado)
        }
        TextButton(onClick={confirmar=true},enabled=!estado.ocupado) { Text("Eliminar detalle local") }
    } else {
        Row(Modifier.fillMaxWidth()) {
            Text("Descarga automática solo en redes sin costo medido", Modifier.weight(1f))
            Switch(estado.automatico,{ MapasLocales.automatico(c,it) },enabled=!estado.ocupado)
        }
        Button(onClick={MapasLocales.descargar(c)},enabled=!estado.ocupado) { Text("Descargar ahora · 2,28 MB") }
        TextButton(onClick={ importar.launch(arrayOf("*/*")) },enabled=!estado.ocupado) {
            Text("Importar archivo MBTiles")
        }
    }
    if (confirmar) AlertDialog(onDismissRequest={confirmar=false},
        title={Text("¿Eliminar el mapa detallado?")},
        text={Text("Se conserva el mapa básico y se desactiva la descarga automática.")},
        confirmButton={TextButton(onClick={confirmar=false;MapasLocales.borrar(c)}) { Text("Eliminar") }},
        dismissButton={TextButton(onClick={confirmar=false}) { Text("Cancelar") }})
}

@Composable
private fun AtribucionMapa(modifier: Modifier = Modifier, compacta: Boolean = false) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = .82f),
    ) {
        Text(
            "© OpenStreetMap contributors · ODbL",
            Modifier.padding(horizontal = if (compacta) 3.dp else 5.dp, vertical = 1.dp),
            style = if (compacta) MaterialTheme.typography.labelSmall.copy(
                fontSize = 5.5.sp, lineHeight = 7.sp, letterSpacing = 0.sp)
            else MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun ControlPlano(icono: ImageVector, descripcion: String, accion: () -> Unit) {
    Surface(onClick=accion, modifier=Modifier.size(48.dp), shape=RoundedCornerShape(16.dp),
        color=MaterialTheme.colorScheme.surface, shadowElevation=4.dp) {
        Box(contentAlignment=Alignment.Center) {
            Icon(icono, descripcion, tint=MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun DatoRuta(valor: String, etiqueta: String) {
    Column {
        Text(valor,style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.Bold, color=MaterialTheme.colorScheme.primary)
        Text(etiqueta,style=MaterialTheme.typography.labelSmall)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrigenRuta(campus: Campus, destino: Edificio, senal: String, gps: Punto?, preferir: Boolean, cambiar: (Boolean) -> Unit, cerrar: () -> Unit,
    ubicacion: () -> Unit, elegir: (Entrada) -> Unit) {
    val opciones by key(campus, destino, preferir) {
        produceState<List<Acceso>?>(null) {
            value = withContext(Dispatchers.Default) { campus.accesos(destino.nodo, preferir) { !isActive } }
        }
    }
    val colores = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest=cerrar, sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=20.dp),
            verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text("¿Desde dónde sales?",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
            Text("Destino · ${destino.id} · ${destino.nombre}",style=MaterialTheme.typography.bodyMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = preferir, onClick = { cambiar(true) }, label = { Text("Priorizar senderos") })
                FilterChip(selected = !preferir, onClick = { cambiar(false) }, label = { Text("Menor distancia") })
            }
            Surface(onClick=ubicacion, shape=RoundedCornerShape(18.dp), color=colores.primaryContainer,
                contentColor=colores.onPrimaryContainer) {
                Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.MyLocation,null)
                    Column(Modifier.weight(1f)) {
                        Text("Mi ubicación",style=MaterialTheme.typography.titleMedium)
                        Text(senal,style=MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Default.ChevronRight,null)
                }
            }
            val opcionesLista = opciones
            if (opcionesLista != null) {
                if (opcionesLista.isNotEmpty()) {
                    val recomendada = opcionesLista.first()
                    val ordenadas = opcionesLista.sortedBy { campus.puertas.indexOf(it.puerta) }
                    val cercana = gps?.let { punto ->
                        opcionesLista.minByOrNull { campus.puntos[it.puerta.nodo].distancia(punto) }
                    }
                    Text("Entradas del campus", style = MaterialTheme.typography.titleMedium)
                    ordenadas.forEach { acceso ->
                        val indice = campus.puertas.indexOf(acceso.puerta)
                        val esRecomendada = acceso == recomendada
                        val esCercana = acceso == cercana && !esRecomendada
                        Surface(
                            onClick = { elegir(acceso.puerta) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (esRecomendada) colores.primaryContainer else colores.surfaceContainerLow,
                            contentColor = if (esRecomendada) colores.onPrimaryContainer else colores.onSurface,
                        ) {
                            Row(Modifier.fillMaxWidth().heightIn(min = 52.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Column(Modifier.weight(1f)) {
                                    Text("${indice + 1} · ${acceso.puerta.nombre}",
                                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (esRecomendada || esCercana) {
                                        Text(if (esRecomendada) "Recomendada" else "Más cercana a tu ubicación",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colores.primary)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${acceso.camino.metros} m",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colores.primary, fontWeight = FontWeight.Bold)
                                    Text("${acceso.camino.minutosAPie()} min",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colores.onSurfaceVariant)
                                }
                                Icon(Icons.Default.ChevronRight, null)
                            }
                        }
                    }
                    Text("Distancias por los caminos del campus. Verifica el acceso peatonal y el horario de la portería.",
                        style = MaterialTheme.typography.bodySmall, color = colores.onSurfaceVariant)
                } else Text("No hay recorridos disponibles desde las entradas.")
            } else LinearProgressIndicator(Modifier.fillMaxWidth())
            TextButton(onClick=cerrar,modifier=Modifier.fillMaxWidth()) { Text("Cancelar") }
        }
    }
}
