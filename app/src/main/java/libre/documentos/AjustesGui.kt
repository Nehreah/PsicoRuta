package libre.documentos

import android.graphics.Bitmap
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import kotlin.math.roundToInt

@Composable private fun Nivel(nombre:String,valor:Int,maximo:Int=100,cambiar:(Int)->Unit){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
        Text(nombre,style=MaterialTheme.typography.labelLarge)
        Text(if(maximo==100)"$valor" else "${valor/10.0} %",style=MaterialTheme.typography.labelLarge)
    }
    Slider(valor.toFloat(),{cambiar(it.roundToInt())},valueRange=0f..maximo.toFloat())
}

@Composable internal fun PanelAcabado(inicial:String,inicialA:Acabado,inicio:Int=0,leer:()->Bitmap,
    capas:(Bitmap)->Unit={},cerrar:()->Unit,aplicar:(String,Acabado)->Unit){
    var modo by rememberSaveable{mutableStateOf(inicial)}
    var a by rememberSaveable{mutableStateOf(inicialA)}
    var tab by rememberSaveable{mutableIntStateOf(inicio)}
    var base by remember{mutableStateOf<Bitmap?>(null)}
    var antes by remember{mutableStateOf<Bitmap?>(null)}
    var imagen by remember{mutableStateOf<Bitmap?>(null)}
    var lista by remember{mutableStateOf<Pair<String,Acabado>?>(null)}
    var comparar by remember{mutableStateOf(false)}
    var error by remember{mutableStateOf(false)}
    val clave=modo to a
    LaunchedEffect(Unit){
        try{
            val par=withContext(Dispatchers.IO){
                val b=leer()
                b to b.copy(Bitmap.Config.ARGB_8888,true).also(capas)
            }
            antes=par.second
            base=par.first
        }catch(e:CancellationException){throw e}
        catch(_:Exception){error=true}
    }
    LaunchedEffect(base,clave){
        val b=base ?: return@LaunchedEffect
        error=false
        delay(140)
        try{
            imagen=withContext(Dispatchers.Default){
                b.copy(Bitmap.Config.ARGB_8888,true).also{out->
                    finalizarImagen(out,clave.first,clave.second){ensureActive();capas(out)}
                }
            }
            lista=clave
        }catch(e:CancellationException){throw e}
        catch(_:Exception){error=true}
    }
    androidx.compose.ui.window.Dialog(onDismissRequest=cerrar,
        properties=androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth=false)){
        Surface(Modifier.fillMaxSize()){
            Column(Modifier.safeDrawingPadding()){
                Cabecera("Ajustes y contorno",cerrar){
                    TextButton(onClick={aplicar(modo,a)},enabled=lista==clave && !error){Text("Aplicar")}
                }
                Box(Modifier.fillMaxWidth().weight(1.15f).background(MaterialTheme.colorScheme.surfaceVariant)
                    .pointerInput(Unit){detectTapGestures(onPress={
                        comparar=true
                        try{tryAwaitRelease()}finally{comparar=false}
                    })},contentAlignment=Alignment.Center){
                    if(error)Text("No se pudo generar la vista previa.")
                    else{
                        (if(comparar)antes else imagen)?.let{Image(it.asImageBitmap(),"Vista previa",Modifier.fillMaxSize())}
                        if(lista!=clave)LinearProgressIndicator(Modifier.align(Alignment.BottomCenter))
                    }
                }
                Text(if(comparar)"Antes del filtro" else "Mantén pulsada la imagen para comparar",
                    Modifier.align(Alignment.CenterHorizontally).padding(4.dp),style=MaterialTheme.typography.labelMedium)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.SpaceEvenly){
                    listOf("Filtros","Ajustes","Contorno").forEachIndexed{i,t->
                        FilterChip(tab==i,{tab=i},{Text(t)},Modifier.padding(horizontal=4.dp))
                    }
                }
                key(tab){
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)){
                        when(tab){
                            0->(perfiles+"Original").forEach{f->
                                FilterChip(modo==f,{modo=f;a=a.perfil(f)},{Text(f)},Modifier.fillMaxWidth())
                            }
                            1->if(modo !in perfiles){
                                Text("Activa un perfil para ajustar la imagen.")
                                TextButton(onClick={modo=INTELIGENTE;a=a.perfil(modo)}){Text("Usar documento inteligente")}
                            }else{
                                TextButton(onClick={a=a.perfil(modo)}){Text("Restablecer · $modo")}
                                Nivel("Blancura del papel",a.blanco){a=a.copy(blanco=it)}
                                Nivel("Contraste",a.contraste){a=a.copy(contraste=it)}
                                Nivel("Nitidez",a.nitidez){a=a.copy(nitidez=it)}
                                if(modo!="Blanco y negro")Nivel("Color",a.color){a=a.copy(color=it)}
                                Nivel("Compensar sombras",a.sombras){a=a.copy(sombras=it)}
                                Nivel("Atenuar tinta del reverso",a.reverso){a=a.copy(reverso=it)}
                                Nivel("Limpiar bordes",a.limpieza){a=a.copy(limpieza=it)}
                            }
                            else->{
                                formas.chunked(2).forEach{par->
                                    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                                        par.forEach{f->FilterChip(a.forma==f,{a=a.copy(forma=f)},{Text(f)})}
                                    }
                                }
                                when(a.forma){
                                    "Automático"->Text("Se estima cada curva por contraste. Si el fondo se confunde con el papel, usa Personalizado.")
                                    "Redondeado"->Nivel("Radio de las cuatro esquinas",a.radios.first(),250){r->a=a.copy(radios=List(4){r})}
                                    "Personalizado"->listOf("Superior izquierda","Superior derecha","Inferior derecha","Inferior izquierda").forEachIndexed{i,t->
                                        Nivel(t,a.radios[i],250){r->a=a.copy(radios=a.radios.toMutableList().apply{set(i,r)})}
                                    }
                                }
                                if(a.forma!="Rectangular"){
                                    Row(verticalAlignment=Alignment.CenterVertically){
                                        Text("Exterior transparente en PNG",Modifier.weight(1f))
                                        Switch(a.transparente,{a=a.copy(transparente=it)})
                                    }
                                    Text("En PDF y JPG el exterior queda blanco.",style=MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
