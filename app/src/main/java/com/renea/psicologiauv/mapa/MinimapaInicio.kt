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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.renea.psicologiauv.model.AsignaturaHorario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.ceil

@Composable
internal fun MinimapaInicio(horario: List<AsignaturaHorario>, perfil: Int, solicitado: String?, catalogoLegible: Boolean, compacto: Boolean, consumido: () -> Unit) {
    val ctx = LocalContext.current
    val datos by produceState<Result<Campus>?>(null, ctx) {
        value = withContext(Dispatchers.IO) {
            runCatching { Campus(ctx.assets.open("mapa/melendez.tsv").bufferedReader()) }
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
    val propios = remember(clases) { clases.keys.mapNotNull { campus.edificios[it] } }
    val citas = remember(horario,hora) { proximas(horario,hora) }
    val proxima = citas.firstOrNull()
    val conflicto = proxima != null && citas.takeWhile { it.inicio == proxima.inicio }
        .map { codigo(it.clase.espacio) }.distinct().size > 1
    val sugerido = proxima?.takeUnless { conflicto }?.let { campus.edificios[codigo(it.clase.espacio)] }
    val destino = campus.edificios[manual] ?: sugerido
    val mostrar = (propios + listOfNotNull(destino)).distinctBy { it.id }
    val previa = catalogoLegible && proxima?.previa == true && !conflicto && proxima.clave != pausa && manual == null
    val enRuta = destino != null && (navegar || (previa && auto && permitido))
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
        completa = false
        centrar = true
        reintento++
    }
    var avisoLlegada by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(avisoLlegada) {
        if (avisoLlegada != null) { delay(12000L); avisoLlegada = null }
    }
    val lectura = posicion(campus, activo && permitido && encendido && !opciones,
        "$sesion/$reintento", if (seguir) destino?.let { campus.puntos[it.nodo] } else null) {
        if (seguir) {
            avisoLlegada = "Estás cerca del edificio ${destino?.id}. Verifica el acceso."
            detener()
        }
    }
    val gps = lectura?.punto
    val dentro = gps?.takeIf(campus::dentro)
    val nodo = remember(lectura) { dentro?.takeIf { (lectura?.precision ?: 101f) <= 25f }?.let(campus::cercano) }
    val origen = entrada?.nodo ?: nodo
    val estadoGps = when {
        !permitido -> if (rechazo) "Activa la ubicación precisa en los permisos de PsicoRuta." else "Activar mi ubicación"
        !encendido -> "Activa la ubicación del teléfono"
        lectura == null -> "Buscando señal GPS…"
        dentro == null -> "Fuera del campus"
        lectura.precision > 25f -> "Ubicación aproximada · ±${ceil(lectura.precision).toInt()} m"
        else -> "Mi ubicación · ±${ceil(lectura.precision).toInt()} m"
    }
    fun localizar() {
        if (!permiso(ctx)) {
            if (rechazo) ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:${ctx.packageName}")))
            else solicitar(false)
        } else if (!encendido) ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        centrar = true
        completa = false
        reintento++
    }
    val ruta by key(enRuta, origen, destino) {
        produceState<Ruta?>(null) {
            if (enRuta && origen != null) {
                value = withContext(Dispatchers.Default) { campus.ruta(origen, destino.nodo) }
            }
        }
    }
    fun seleccionar(e: Edificio?) {
        if (e != null) {
            if (e == destino && enRuta) { buscar = false; ampliado = true; return }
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
        "$nombreAsignatura · $diaClase $horaInicio:00 · " +
            if (espacio.isBlank() || espacio == "—" || espacio == "Sin espacio") "Aula por confirmar" else espacio
    } ?: "Busca un edificio por código o nombre"
    fun iniciar(id: String) {
        elegir = id
        buscar = false
        opciones = false
    }
    fun empezar(id: String, puerta: Entrada?) {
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
        if (!catalogoLegible) {
            Text("Horario guardado sin verificar. Seguimiento automático en pausa.",
                style=MaterialTheme.typography.bodySmall)
        }
        if (grande && buscar) {
            OutlinedTextField(consulta,{ consulta=it },Modifier.fillMaxWidth(),singleLine=true,
                label={ Text("Código o nombre") })
            val resultados = remember(consulta) { campus.buscar(consulta) }
            if (resultados.isEmpty()) Text("Sin coincidencias en Meléndez")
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

        Box(Modifier.fillMaxWidth().height(if (grande) (LocalConfiguration.current.screenHeightDp.dp * .48f).coerceIn(220.dp, 540.dp) else 212.dp).clip(RoundedCornerShape(16.dp))) {
            Plano(campus,mostrar,destino,if(enRuta) ruta else null,dentro,grande,completa,
                Modifier.fillMaxSize(), centrar = centrar && entrada == null, orientar = enRuta && frente,
                precision = lectura?.precision, reinicio = reintento, alTocar = ::seleccionar)
            Column(Modifier.align(Alignment.TopEnd).padding(9.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            }
            Surface(Modifier.align(Alignment.BottomStart).padding(8.dp), shape=RoundedCornerShape(12.dp),
                color=MaterialTheme.colorScheme.surface.copy(alpha=.94f)) {
                Text(when {
                    completa && ruta != null -> "Ruta completa"
                    completa -> "Vista del campus"
                    enRuta && frente -> "Camino al frente"
                    else -> "Norte arriba"
                },Modifier.padding(horizontal=10.dp,vertical=6.dp), style=MaterialTheme.typography.labelMedium)
            }
        }
        Text("© OpenStreetMap contributors · ODbL",style=MaterialTheme.typography.labelSmall)
        if (enRuta) {
            Surface(shape=RoundedCornerShape(18.dp),color=MaterialTheme.colorScheme.surfaceContainerHigh) {
                Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    val camino = ruta
                    if (camino != null) {
                        val minutos = ceil(camino.metros / 75.0).toInt()
                        val llegada = java.util.Date(hora + minutos * 60000L)
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                            DatoRuta("$minutos min","A pie")
                            DatoRuta("${camino.metros} m","Recorrido")
                            DatoRuta(android.text.format.DateFormat.getTimeFormat(ctx).format(llegada),"Llegada aprox.")
                        }
                        HorizontalDivider()
                    }
                    Text("Desde · " + (entrada?.nombre ?: "Mi ubicación"), style=MaterialTheme.typography.titleSmall)
                    if (entrada != null) Text("Origen fijo · Cambia a Mi ubicación para seguir tus pasos.",
                        style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(when {
                        seguir && nodo == null && dentro != null && lectura.precision <= 25f -> "Acércate a un sendero o elige una entrada."
                        seguir && nodo == null -> "$estadoGps. Puedes elegir una entrada."
                        camino == null -> "Calculando recorrido…"
                        camino.servicio -> "Incluye vías de servicio. Verifica el paso peatonal."
                        else -> "Recorrido aproximado hasta el edificio."
                    }, style=MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (entrada == null) TextButton(onClick = { localizar() }) {
            Icon(Icons.Default.MyLocation,null,Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(estadoGps)
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp), verticalAlignment=Alignment.CenterVertically) {
            if (!grande) IconButton(onClick={ampliado=true}) { Icon(Icons.Default.Fullscreen,"Ampliar mapa") }
            if (manual != null && !navegar) TextButton(onClick={manual=null; centrar=true}) { Text("Mis edificios") }
            if (enRuta) {
                TextButton(onClick={ iniciar(destino.id) }, modifier=Modifier.weight(1f)) { Text("Cambiar origen") }
                FilledTonalButton(onClick={detener()}, modifier=Modifier.weight(1f), colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)) { Text("Detener ruta") }
            } else if (destino != null) Button(onClick={ iniciar(destino.id) }, modifier=Modifier.weight(1f)) {
                Icon(Icons.AutoMirrored.Filled.DirectionsWalk, null)
                Spacer(Modifier.width(6.dp))
                Text("Cómo llegar")
            } else if (!grande) FilledTonalButton(onClick={ampliado=true},modifier=Modifier.weight(1f)) { Text("Explorar campus") }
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
            if (compacto && !enRuta && !conflicto && avisoLlegada == null && catalogoLegible) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Plano(campus, mostrar, destino, null, dentro, false, false,
                        Modifier.weight(.34f).height(112.dp).clip(RoundedCornerShape(14.dp)), centrar = true, precision = lectura?.precision, alTocar = ::seleccionar)
                    Column(Modifier.weight(.66f)) {
                        Text(titulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(detalle, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { if (destino == null) ampliado = true else iniciar(destino.id) }) {
                            Text(if (destino == null) "Explorar campus" else "Cómo llegar")
                        }
                    }
                }
                Text("© OpenStreetMap contributors · ODbL", style = MaterialTheme.typography.labelSmall)
            } else panel(false)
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
                    if (enRuta) {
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
            OrigenRuta(campus, edificio, estadoGps, gps, { elegir = null; esperaPermiso = false }, {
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
private fun OrigenRuta(campus: Campus, destino: Edificio, senal: String, gps: Punto?, cerrar: () -> Unit,
    ubicacion: () -> Unit, elegir: (Entrada) -> Unit) {
    val opciones by produceState<List<Acceso>?>(null, campus, destino) {
        value = withContext(Dispatchers.Default) { campus.accesos(destino.nodo) }
    }
    val colores = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest=cerrar, sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=20.dp),
            verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text("¿Desde dónde sales?",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
            Text("Destino · ${destino.id} · ${destino.nombre}",style=MaterialTheme.typography.bodyMedium)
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
            val mejor = opciones?.firstOrNull()
            if (mejor != null) {
                Surface(onClick={ elegir(mejor.puerta) },shape=RoundedCornerShape(18.dp),color=colores.surfaceContainerHigh) {
                    Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically,
                        horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.AutoMirrored.Filled.DirectionsWalk,null,tint=colores.primary)
                        Column(Modifier.weight(1f)) {
                            Text("Entrada más cercana al destino",style=MaterialTheme.typography.titleSmall)
                            Text("${mejor.puerta.nombre} · ${mejor.camino.metros} m",style=MaterialTheme.typography.bodyMedium)
                        }
                        Icon(Icons.Default.ChevronRight,null)
                    }
                }
                val cercana = gps?.let { punto ->
                    opciones.orEmpty().minByOrNull { campus.puntos[it.puerta.nodo].distancia(punto) }
                }
                if (cercana != null && cercana != mejor) {
                    TextButton(onClick={ elegir(cercana.puerta) }) {
                        Text("Más cercana a mi posición · ${cercana.puerta.nombre} · ${cercana.camino.metros} m al destino")
                    }
                }
                Text("Otras entradas",style=MaterialTheme.typography.titleMedium)
                opciones.orEmpty().drop(1).filterNot { it == cercana }.forEach { acceso ->
                    Surface(onClick={ elegir(acceso.puerta) }, shape=RoundedCornerShape(12.dp),color=colores.surfaceContainerLow) {
                        Row(Modifier.fillMaxWidth().heightIn(min=48.dp).padding(horizontal=12.dp,vertical=8.dp),
                            verticalAlignment=Alignment.CenterVertically) {
                            Text(acceso.puerta.nombre,Modifier.weight(1f))
                            Text("${acceso.camino.metros} m",color=colores.primary)
                            Icon(Icons.Default.ChevronRight,null)
                        }
                    }
                }
                Text("Distancias por los caminos del campus. Verifica el acceso peatonal y el horario de la portería.",
                    style=MaterialTheme.typography.bodySmall,color=colores.onSurfaceVariant)
            } else if (opciones == null) LinearProgressIndicator(Modifier.fillMaxWidth())
            else Text("No hay recorridos disponibles desde las entradas.")
            TextButton(onClick=cerrar,modifier=Modifier.fillMaxWidth()) { Text("Cancelar") }
        }
    }
}
