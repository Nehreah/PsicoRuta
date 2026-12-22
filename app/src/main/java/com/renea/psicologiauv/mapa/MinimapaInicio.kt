package com.renea.psicologiauv.mapa

import android.Manifest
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
    var activarAuto by rememberSaveable { mutableStateOf(false) }
    val permisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        permitido = permiso(ctx)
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
            hora = System.currentTimeMillis()
            delay(60000L - hora % 60000L)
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
    val enRuta = destino != null && (navegar || previa)
    val sesion = if (navegar) "manual:$manual" else proxima?.clave.orEmpty()
    var entrada by remember(sesion) { mutableStateOf<Entrada?>(null) }
    var usarGps by remember(sesion) { mutableStateOf(false) }
    val seguir = enRuta && entrada == null && (usarGps || (previa && auto))
    fun detener() {
        if (proxima?.previa == true && destino == sugerido) {
            pausa = proxima.clave
            prefs.edit().putString(prefPausa,pausa).apply()
        }
        navegar = false
        manual = null
        usarGps = false
        entrada = null
    }
    var avisoLlegada by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(avisoLlegada) {
        if (avisoLlegada != null) { delay(12000L); avisoLlegada = null }
    }
    val gps = posicion(
        campus,
        activo && permitido && !opciones && (!enRuta || seguir),
        "$sesion/$reintento",
        if (enRuta) destino?.let { campus.puntos[it.nodo] } else null
    ) {
        if (enRuta) {
            avisoLlegada = "Estás cerca del edificio ${destino?.id}. Verifica el acceso."
            detener()
        }
    }
    val dentro = gps?.takeIf { campus.dentro(it) }
    val nodo = remember(dentro) { dentro?.let(campus::cercano) }
    val recomendada by produceState<Entrada?>(null, destino, enRuta) {
        value = if (destino != null && enRuta) withContext(Dispatchers.Default) {
            campus.puertas.minByOrNull { campus.ruta(it.nodo,destino.nodo)?.metros ?: Int.MAX_VALUE }
        } else null
    }
    val puerta = remember(entrada,gps,destino,recomendada) {
        entrada ?: gps?.takeIf { dentro == null }?.let { p ->
            campus.puertas.minByOrNull { campus.puntos[it.nodo].distancia(p) }
        } ?: campus.puertas.firstOrNull { it.nombre == prefs.getString("puerta_$perfil",null) }
            ?: recomendada
    }
    val origen = if (entrada != null) entrada?.nodo else nodo ?: puerta?.nodo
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
        if (!navegar) manual = null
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
    val estado = if (!enRuta) "" else {
        val desde = if (entrada == null && nodo != null) "Mi ubicación" else "Desde ${puerta?.nombre.orEmpty()}"
        ruta?.let { "$desde · ${it.metros} m · ≈ ${ceil(it.metros/75.0).toInt()} min" } ?: "Calculando recorrido…"
    }
    fun iniciar(id: String) {
        manual = id
        navegar = true
        ampliado = true
        buscar = false
        opciones = false
    }
    LaunchedEffect(navegar, sesion) {
        if (navegar && permitido && entrada == null) usarGps = true
    }
    @Composable
    fun panel(grande: Boolean) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            Text(titulo,Modifier.weight(1f).padding(top=9.dp),style=MaterialTheme.typography.titleMedium)
            TextButton(onClick={ buscar = !grande || !buscar; ampliado = true }) { Text("Buscar") }
            if (grande) TextButton(onClick={ cerrarMapa() }) { Text("Cerrar") }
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
                Modifier.fillMaxSize(),
                ::seleccionar)
            Surface(
                onClick = { completa = !completa },
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                tonalElevation = 2.dp,
                shadowElevation = 1.dp
            ) {
                Text(
                    if (completa) "Vista cercana" else "Toda la universidad",
                    Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Text("© OpenStreetMap contributors · ODbL · Meléndez",style=MaterialTheme.typography.labelSmall)
        if (enRuta) {
            Text(estado, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            ruta?.let { camino ->
                val llegada = java.util.Date(hora + ceil(camino.metros / 75.0).toLong() * 60000L)
                Text("Llegada estimada · " + android.text.format.DateFormat.getTimeFormat(ctx).format(llegada))
            }
            Text("Ruta aproximada hasta las inmediaciones. " +
                if (ruta?.servicio == true) "Incluye vías de servicio. Verifica el paso peatonal." else "Verifica el acceso.",
                style=MaterialTheme.typography.bodySmall)
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            if (!grande) TextButton(onClick={ampliado=true}) { Text("Ampliar") }
            if (manual != null && !navegar) TextButton(onClick={manual=null}) { Text("Mis edificios") }
            if (enRuta) FilledTonalButton(onClick={detener()}, colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)) { Text("Detener ruta") }
            else if (destino != null) Button(onClick={
                iniciar(destino.id)
            }) { Text("Cómo llegar") }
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
                        Modifier.weight(.34f).height(112.dp).clip(RoundedCornerShape(14.dp)), ::seleccionar)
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
                        OutlinedButton(onClick = { opciones = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (enRuta) "Punto de partida y opciones" else "Opciones del mapa")
                        }
                    } else {
                        TextButton(onClick = { opciones = false }) { Text("Volver al mapa") }
                        Text("Opciones del mapa", style = MaterialTheme.typography.headlineSmall)
                        Text("Ubicación y recorridos", style = MaterialTheme.typography.titleLarge)
                    if (enRuta) {
                        Text("Punto de partida",style=MaterialTheme.typography.titleMedium)
                        TextButton(onClick={
                            entrada=null; usarGps=true; reintento++; opciones=false
                            if (!permiso(ctx)) solicitar(false)
                        }) { Text(if (gps != null && dentro == null) "Actualizar ubicación" else "Mi ubicación") }
                        if (seguir && nodo == null) Text(when {
                            !permitido -> "Sin permiso preciso. Elige una entrada."
                            gps != null && dentro == null -> "Ruta desde la entrada. La ubicación se vuelve a comprobar con el mapa visible."
                            else -> "Sin posición precisa en un sendero. Puedes elegir una entrada."
                        })
                        campus.puertas.forEach { e ->
                            TextButton(onClick={
                                usarGps=false; entrada=e; opciones=false
                                prefs.edit().putString("puerta_$perfil",e.nombre).apply()
                            }) { Text(if (e == puerta && (entrada != null || nodo == null)) "Desde ${e.nombre}" else e.nombre) }
                        }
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
                    Text("El GPS se usa solo con el mapa visible. Si estás fuera, se propone una entrada. " +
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
