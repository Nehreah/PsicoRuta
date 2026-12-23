package com.renea.psicologiauv.gui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.TokensVisuales

private const val ARCHIVO = "borradores_grado"
internal fun borrarCuadernosGrado(ctx: Context) {
    ctx.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).edit().clear().apply()
}

internal data class OpcionGrado(val titulo: String, val interes: String, val pista: String)
internal val tiposGrado = listOf(
    OpcionGrado("Estudio empírico", "Quiero analizar datos, relatos u observaciones.",
        "Define qué datos necesitas, cómo accederás a ellos y cómo los analizarás. Consulta con tu director la vinculación a un proyecto de investigación."),
    OpcionGrado("Monografía", "Quiero contrastar ideas o teorías.",
        "Elige un concepto y dos perspectivas. ¿En qué punto difieren y qué argumento defenderás?"),
    OpcionGrado("Revisión actualizada de literatura", "Quiero comparar lo que han encontrado otros estudios.",
        "Anota bases de datos, términos de búsqueda y criterios para decidir qué estudios incluirás."),
    OpcionGrado("Sistematización de práctica", "Quiero reconstruir una experiencia de práctica.",
        "Delimita un episodio, los registros disponibles y el aprendizaje que quieres explicar."),
    OpcionGrado("Publicación de artículo en revista indexada", "Quiero comunicar resultados de investigación en un artículo.",
        "Identifica el aporte de tus resultados, la revista y sus criterios. Confirma con tu director los requisitos de esta modalidad.")
)
private val revisiones = listOf(
    "Mi pregunta es concreta y pertinente para Psicología.",
    "El objetivo y el método responden a la pregunta.",
    "El alcance es viable y las fuentes están citadas.",
    "Revisé ética, autoría y presentación con mi director.",
    "Revisé el documento, las fechas y los trámites del Programa."
)
private val pasos = listOf("Idea", "Pregunta", "Modalidad", "Plan", "Revisión")
private val campos = linkedMapOf("tema" to "Tema", "contexto" to "Contexto o población",
    "pregunta" to "Pregunta", "objetivo" to "Objetivo general", "modalidad" to "Modalidad tentativa",
    "metodo" to "Método y fuentes", "asesoria" to "Para la próxima asesoría")

internal fun sugerirPregunta(tema: String, contexto: String, enfoque: String = "Describir"): String? {
    val t = tema.trim().trimEnd('.', '?')
    val c = contexto.trim().trimEnd('.', '?')
    if (t.isBlank() || c.isBlank()) return null
    return when (enfoque) {
        "Explorar" -> "¿Qué significados se atribuyen a $t en $c?"
        "Revisar estudios" -> "¿Qué se ha investigado sobre $t en $c?"
        else -> "¿Cómo se manifiesta $t en $c?"
    }
}

internal fun resumenGrado(datos: Map<String,String>): String =
    campos.mapNotNull { (id,titulo) ->
        datos[id]?.trim()?.takeIf { it.isNotEmpty() }?.let { "$titulo\n$it" }
    }.joinToString("\n\n")

@Composable
fun PantallaGuiaTrabajoGrado(modifier: Modifier = Modifier, perfil: Int = 0) {
    val ctx = LocalContext.current
    val prefs = remember(ctx) { ctx.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE) }
    val prefijo = "p${perfil}_"
    val datos = remember(perfil) {
        mutableStateMapOf<String,String>().apply {
            prefs.all.forEach { (k,v) -> if (k.startsWith(prefijo) && v is String) put(k.removePrefix(prefijo),v) }
        }
    }
    fun guardar(id: String, valor: String) {
        datos[id] = valor
        prefs.edit().putString(prefijo + id, valor).apply()
    }
    val paso = datos["paso"]?.toIntOrNull()?.coerceIn(pasos.indices) ?: 0
    var consulta by rememberSaveable(perfil) { mutableStateOf(false) }
    var limpiar by remember { mutableStateOf(false) }
    val foco = LocalFocusManager.current
    val scroll = rememberScrollState()
    fun ir(i: Int) {
        foco.clearFocus()
        guardar("paso",i.toString())
    }
    LaunchedEffect(paso) { scroll.scrollTo(0) }
    Column(modifier.fillMaxSize().imePadding()) {
        Column(Modifier.padding(horizontal = TokensVisuales.margenPantalla)) {
            Text("Cómo hacer tu trabajo de grado", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                listOf("Mi proyecto","Consultar guía").forEachIndexed { i, texto ->
                    FilterChip(selected = consulta == (i == 1), onClick = { foco.clearFocus(); consulta = i == 1 },
                        modifier = Modifier.weight(1f).heightIn(min=48.dp), label = { Text(texto) })
                }
            }
        }
        if (consulta) {
            ConsultaGrado(Modifier.weight(1f))
            return@Column
        }
        val lista = revisiones.indices.count { datos["rev$it"] == "1" }
        val hechos = listOf(listOf("tema","contexto"), listOf("pregunta","objetivo"),listOf("modalidad"),
            listOf("metodo","asesoria")).map { ids -> ids.all { !datos[it].isNullOrBlank() } } + (lista == revisiones.size)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)
            .padding(horizontal=TokensVisuales.margenPantalla, vertical=8.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            FondoRuta {
                Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("Paso ${paso+1} de 5   ·   ${hechos.count { it }} completos",style=MaterialTheme.typography.labelLarge)
                    Text(listOf("¿Qué te interesa estudiar?", "De tu idea a una pregunta", "¿Qué quieres hacer?",
                        "¿Cómo lo investigarás?", "Prepara tu asesoría")[paso],style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
                    LinearProgressIndicator(progress = { hechos.count { it } / 5f }, modifier = Modifier.fillMaxWidth())
                    Text("Avance de tu borrador personal",style=MaterialTheme.typography.bodySmall)
                }
            }
            val carril = rememberScrollState()
            LaunchedEffect(paso) { if (paso >= 3) carril.scrollTo(carril.maxValue) else carril.scrollTo(0) }
            Row(Modifier.fillMaxWidth().horizontalScroll(carril),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                pasos.forEachIndexed { i,nombre ->
                    FilterChip(selected = paso == i, onClick = { ir(i) },
                        label = { Text(if (hechos[i]) "✓ $nombre" else "${i+1}. $nombre") })
                }
            }
            @Composable fun campo(id: String, ejemplo: String) {
                OutlinedTextField(value=datos[id].orEmpty(), onValueChange={ guardar(id,it) },
                    modifier=Modifier.fillMaxWidth(), shape=RoundedCornerShape(14.dp), minLines=2, maxLines=7,
                    label={ Text(campos.getValue(id)) },placeholder={ Text(ejemplo) })
            }
            when (paso) {
                0 -> {
                    Text("Empieza con un fenómeno que te genere curiosidad. Luego delimita dónde o con quién lo estudiarías.")
                    campo("tema","la adaptación a la vida universitaria")
                    campo("contexto","estudiantes de primer semestre")
                    if (sugerirPregunta(datos["tema"].orEmpty(),datos["contexto"].orEmpty()) != null)
                        PistaGrado("Tu idea", "${datos["tema"]} · ${datos["contexto"]}")
                    Text("Puedes cambiar tus respuestas en cualquier momento. Evita registrar información sensible de participantes.",
                        style=MaterialTheme.typography.bodySmall)
                }
                1 -> {
                    val enfoque = datos["enfoque"] ?: "Describir"
                    val sugerencia = sugerirPregunta(datos["tema"].orEmpty(),datos["contexto"].orEmpty(),enfoque)
                    if (sugerencia != null) {
                        Text("Prueba distintas formas de preguntar. Tu texto se conserva al cambiar de enfoque.")
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                            listOf("Describir", "Explorar", "Revisar estudios").forEach { opcion ->
                                FilterChip(selected=enfoque==opcion, onClick={guardar("enfoque",opcion)}, label={ Text(opcion) })
                            }
                        }
                        PistaGrado("Una posible pregunta",sugerencia)
                        if (datos["pregunta"].isNullOrBlank()) OutlinedButton(onClick={guardar("pregunta",sugerencia)}) {
                            Text("Usar como punto de partida")
                        }
                    } else TextButton(onClick={ ir(0) }) { Text("Completar mi idea para ver una sugerencia") }
                    campo("pregunta","¿Cómo describen los estudiantes su adaptación al primer semestre?")
                    campo("objetivo","Comprender cómo describen los estudiantes su adaptación.")
                    PistaGrado("Comprueba la relación","Lee ambos textos. Si cumples tu objetivo, ¿podrás responder a tu pregunta?")
                }
                2 -> {
                    Text("Elige la intención que mejor describe tu proyecto. Puedes explorar las opciones antes de decidir.")
                    Column(Modifier.selectableGroup(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        tiposGrado.forEach { tipo ->
                            val activo = datos["modalidad"] == tipo.titulo
                            TarjetaTematicaGui(Modifier.fillMaxWidth().selectable(activo, role=Role.RadioButton,
                                onClick={ guardar("modalidad",tipo.titulo) }),
                                if (activo) VarianteTarjetaGui.DESTACADA else VarianteTarjetaGui.PRINCIPAL) {
                                Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically,
                                    horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                                    RadioButton(activo,null)
                                    Column {
                                        Text(tipo.interes, fontWeight=FontWeight.SemiBold)
                                        Text(tipo.titulo,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.primary)
                                    }
                                }
                                if (activo) Text(tipo.pista,Modifier.padding(start=14.dp,end=14.dp,bottom=12.dp))
                            }
                        }
                    }
                    Text("Confirma la modalidad y sus requisitos con tu director.",style=MaterialTheme.typography.bodySmall)
                }
                3 -> {
                    datos["pregunta"]?.takeIf { it.isNotBlank() }?.let { PistaGrado("Tu pregunta",it) }
                    val tipo = tiposGrado.find { it.titulo == datos["modalidad"] }
                    if (tipo != null) PistaGrado(tipo.titulo,tipo.pista)
                    else TextButton(onClick={ir(2)}) { Text("Explorar modalidades") }
                    campo("metodo","¿Qué información necesitas y cómo la analizarás?")
                    campo("asesoria","¿Qué te gustaría decidir con tu director?")
                }
                else -> {
                    val texto = resumenGrado(datos)
                    if (texto.isNotBlank()) {
                        PistaGrado("Mi borrador",texto)
                        OutlinedButton(onClick={
                            val portapapeles = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            portapapeles.setPrimaryClip(ClipData.newPlainText("Mi proyecto",texto))
                            Toast.makeText(ctx,"Borrador copiado",Toast.LENGTH_SHORT).show()
                        }) { Text("Copiar borrador") }
                    } else Text("Aún no has escrito tu idea. Toca el primer paso para empezar.")
                    Text("Antes de entregar · $lista de ${revisiones.size}",style=MaterialTheme.typography.titleMedium)
                    revisiones.forEachIndexed { i,item ->
                        val marcado = datos["rev$i"] == "1"
                        Row(Modifier.fillMaxWidth().heightIn(min=48.dp).toggleable(marcado,role=Role.Checkbox,
                            onValueChange={guardar("rev$i",if(it) "1" else "0")}),verticalAlignment=Alignment.CenterVertically) {
                            Checkbox(marcado,null)
                            Text(item,Modifier.padding(start=10.dp).weight(1f))
                        }
                    }
                    Text("Esta revisión personal no certifica la aprobación de una etapa.",style=MaterialTheme.typography.bodySmall)
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                if (paso>0) OutlinedButton(onClick={ir(paso-1)},modifier=Modifier.weight(1f)){ Text("Anterior") }
                Button(onClick={ir(if(paso==4) hechos.indexOf(false).takeIf { it in 0..3 } ?: 0 else paso+1)},
                    modifier=Modifier.weight(1f)){ Text(if(paso==4) "Editar borrador" else "Siguiente") }
            }
            if (paso != 4) TextButton(onClick={ir(4)},modifier=Modifier.fillMaxWidth()){ Text("Ver mi borrador") }
            Text("Se guarda en este dispositivo con tu código de estudiante. Copia el borrador si vas a cambiar de código o de celular. La copia de seguridad académica no lo incluye.",
                style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick={limpiar=true}){ Text("Borrar borrador",color=MaterialTheme.colorScheme.error) }
        }
    }
    if (limpiar) AlertDialog(onDismissRequest={limpiar=false},title={ Text("¿Borrar este borrador?") },
        text={Text("Se eliminarán tus respuestas y las marcas de revisión. Tus notas académicas se conservarán.")},
        confirmButton={TextButton(onClick={
            val editor = prefs.edit()
            datos.keys.forEach { editor.remove(prefijo+it) }
            editor.apply()
            datos.clear()
            limpiar=false
        }){Text("Borrar")}}, dismissButton={TextButton(onClick={limpiar=false}){Text("Cancelar")}})
}

@Composable
private fun PistaGrado(titulo: String, texto: String) {
    Surface(Modifier.fillMaxWidth(), shape=RoundedCornerShape(14.dp),color=MaterialTheme.colorScheme.secondaryContainer) {
        Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(titulo,style=MaterialTheme.typography.titleSmall,fontWeight=FontWeight.Bold)
            Text(texto,style=MaterialTheme.typography.bodyMedium)
        }
    }
}
