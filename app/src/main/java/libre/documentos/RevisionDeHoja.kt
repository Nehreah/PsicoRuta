package libre.documentos

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.*
import kotlin.math.*

@Composable
internal fun RevisionDeHoja(
    archivo:File, disponible:Boolean, reducida:Boolean, galeria:()->Unit, cancelar:()->Unit, repetir:()->Unit,
    confirmar:(List<Float>,String,Int,Acabado)->Unit
){
    var original by remember{mutableStateOf<Bitmap?>(null)}
    var encontrado by remember{mutableStateOf<List<Float>?>(null)}
    var puntos by rememberSaveable{mutableStateOf(floatArrayOf())}
    var filtro by rememberSaveable{mutableStateOf(INTELIGENTE)}
    var acabado by rememberSaveable{mutableStateOf(Acabado())}
    var ajustes by rememberSaveable{mutableStateOf(false)}
    var orientacion by rememberSaveable{mutableIntStateOf(1)}
    var manual by rememberSaveable{mutableStateOf(false)}
    var transformando by remember{mutableStateOf(false)}
    val scope=rememberCoroutineScope()
    var previa by rememberSaveable{mutableStateOf(false)}
    var fallo by remember{mutableStateOf("")}
    var intento by remember{mutableIntStateOf(0)}
    var buscando by remember{mutableStateOf(true)}
    var corregida by remember{mutableStateOf<Bitmap?>(null)}
    var errorVista by remember{mutableStateOf(false)}
    var seleccion by rememberSaveable{mutableIntStateOf(0)}
    var arrastre by remember{mutableIntStateOf(-1)}
    val libre=disponible && !transformando && arrastre<0
    fun transformar(o:Int){
        if(original==null)return
        if(!libre || buscando || transformando || previa || arrastre>=0)return
        transformando=true
        scope.launch{
            try{
                val nueva=combinarOrientacion(orientacion,o)
                // Volver a leer la captura evita acumular pérdidas tras varios giros.
                val imagen=withContext(Dispatchers.IO){orientar(abrirToma(archivo,1350),nueva)}
                puntos=transformarMarco(puntos.toList(),o).toFloatArray()
                encontrado=encontrado?.let{transformarMarco(it,o)}
                seleccion=esquinaOrientada(seleccion,o)
                acabado=acabado.copy(radios=List(4){j->acabado.radios[(0..3).first{esquinaOrientada(it,o)==j}]})
                orientacion=nueva
                original=imagen
            }catch(e:CancellationException){throw e}
            catch(e:Exception){registrarFallo("Orientación",e);fallo="No se pudo transformar la foto. Se conservó el encuadre."}
            finally{transformando=false}
        }
    }
    BackHandler(enabled=disponible){if(previa)previa=false else cancelar()}
    LaunchedEffect(archivo,intento){
        fallo=""
        buscando=true
        val imagen=try{
            withContext(Dispatchers.IO){orientar(abrirToma(archivo,1350),orientacion)}
        }catch(e:CancellationException){throw e}
        catch(e:Exception){
            registrarFallo("Lectura",e)
            fallo=(e as? IllegalArgumentException)?.message?.takeIf{it.isNotBlank()} ?: "No se pudo acceder a la captura. Reintenta o elige otra imagen."
            return@LaunchedEffect
        }
        if(puntos.size!=8)puntos=guiaManual.toFloatArray()
        try{
            val resultado=withContext(Dispatchers.Default){detectarFoto(imagen)}
            encontrado=resultado
            if(!manual && !previa)puntos=(resultado ?: guiaManual).toFloatArray()
        }catch(e:CancellationException){throw e}
        catch(e:Exception){registrarFallo("Detección",e)}
        finally{buscando=false;original=imagen}
    }
    val valido=marcoValido(puntos.toList())
    LaunchedEffect(previa,filtro,original,acabado){
        corregida=null
        errorVista=false
        val foto=original ?: return@LaunchedEffect
        if(previa && valido){
            val coordenadas=puntos.toList()
            val efecto=filtro
            try{
                corregida=withContext(Dispatchers.Default){
                    val r=if(coordenadas==marco)foto else perspectiva(foto,coordenadas)
                    if(efecto!="Original" || acabado.forma!="Rectangular"){
                        val destino=if(r===foto || !r.isMutable)r.copy(Bitmap.Config.ARGB_8888,true) else r
                        finalizarImagen(destino,efecto,acabado)
                        destino
                    }else r
                }
            }catch(e:CancellationException){throw e}
            catch(_:Exception){errorVista=true}
        }
    }
    val foto=original
    if(ajustes && foto!=null && valido){
        PanelAcabado(filtro,acabado,leer={
            if(puntos.toList()==marco)foto.copy(Bitmap.Config.ARGB_8888,true)
            else perspectiva(foto,puntos.toList())
        },cerrar={ajustes=false},aplicar={f,a->
            ajustes=false;filtro=f;acabado=a;previa=true
        })
    }
    Column(Modifier.fillMaxSize()){
        Cabecera(if(previa)"Vista previa" else "Encuadrar hoja",{if(disponible){if(previa)previa=false else cancelar()}}){
            TextButton(onClick=repetir,enabled=disponible){Text("Repetir")}
        }
        if(foto==null){
            Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){
                if(fallo.isNotBlank())Column(Modifier.padding(24.dp)){
                    Text(fallo)
                    Button(onClick={intento++}){Text("Reintentar lectura")}
                    OutlinedButton(onClick=galeria,enabled=disponible){Text("Elegir imagen")}
                }else Column(horizontalAlignment=Alignment.CenterHorizontally){
                    CircularProgressIndicator()
                    Text("Buscando los bordes de la hoja…",Modifier.padding(16.dp))
                }
            }
            return@Column
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().background(Color(0xff17191e)).padding(18.dp),contentAlignment=Alignment.Center){
            val b=if(previa)corregida else foto
            if(b==null){
                if(errorVista)Text("Vuelve al encuadre y revisa los puntos.",color=Color.White)else CircularProgressIndicator()
            }else{
                val ratio=b.width.toFloat()/b.height
                val ancho=minOf(maxWidth,maxHeight*ratio)
                Box(Modifier.size(ancho,ancho/ratio)){
                    Image(b.asImageBitmap(),"Captura",Modifier.fillMaxSize())
                    if(!previa && !transformando){
                        Canvas(Modifier.fillMaxSize().pointerInput(foto){
                            detectDragGestures(onDragStart={pos->
                                seleccion=(0..3).minBy{hypot(pos.x-puntos[it*2]*size.width,pos.y-puntos[it*2+1]*size.height)}
                                manual=true
                                arrastre=seleccion
                            },onDragCancel={arrastre=-1},onDragEnd={arrastre=-1}){c,delta->
                                c.consume()
                                val k=seleccion*2
                                val anchoFoto=size.width
                                val altoFoto=size.height
                                puntos=puntos.copyOf().apply{
                                    this[k]=(this[k]+delta.x/anchoFoto).coerceIn(0f,1f)
                                    this[k+1]=(this[k+1]+delta.y/altoFoto).coerceIn(0f,1f)
                                }
                            }
                        }){
                            fun vert(i:Int)=Offset(puntos[i*2]*size.width,puntos[i*2+1]*size.height)
                            val tinta=if(valido)Color(0xff57ecc7)else Color(0xffff725e)
                            val zona=Path().apply{
                                fillType=PathFillType.EvenOdd
                                addRect(androidx.compose.ui.geometry.Rect(Offset.Zero,size))
                                moveTo(vert(0).x,vert(0).y)
                                for(i in 1..3)lineTo(vert(i).x,vert(i).y)
                                close()
                            }
                            drawPath(zona,Color.Black.copy(alpha=.55f))
                            for(i in 0..3){
                                drawLine(Color.Black.copy(alpha=.6f),vert(i),vert((i+1)%4),4.dp.toPx())
                                drawLine(tinta,vert(i),vert((i+1)%4),2.dp.toPx())
                            }
                            for(i in 0..3){
                                drawCircle(Color.Black,11.dp.toPx(),vert(i))
                                drawCircle(if(i==seleccion)tinta else Color.White,9.dp.toPx(),vert(i))
                                drawCircle(Color.Black,3.dp.toPx(),vert(i))
                            }
                        }
                    }
                }
                if(arrastre>=0 && !previa){
                    val k=arrastre*2
                    val lado=min(100,min(b.width,b.height))
                    val x=(puntos[k]*b.width).toInt()
                    val y=(puntos[k+1]*b.height).toInt()
                    val dx=(x-lado/2).coerceIn(0,b.width-lado)
                    val dy=(y-lado/2).coerceIn(0,b.height-lado)
                    Canvas(Modifier.align(if(puntos[k]<.5f)Alignment.TopEnd else Alignment.TopStart).size(94.dp)){
                        drawImage(b.asImageBitmap(),androidx.compose.ui.unit.IntOffset(dx,dy),androidx.compose.ui.unit.IntSize(lado,lado),
                            androidx.compose.ui.unit.IntOffset.Zero,androidx.compose.ui.unit.IntSize(size.width.toInt(),size.height.toInt()))
                        val centro=Offset((x-dx)*size.width/lado,(y-dy)*size.height/lado)
                        drawCircle(Color.Black,7.dp.toPx(),centro,style=Stroke(3.dp.toPx()))
                        drawCircle(Color.White,7.dp.toPx(),centro,style=Stroke(1.dp.toPx()))
                        drawRect(Color.White,style=Stroke(2.dp.toPx()))
                    }
                }
            }
        }
        if(transformando)LinearProgressIndicator(Modifier.fillMaxWidth())
        val compacto=androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp<540
        Column(Modifier.fillMaxWidth().heightIn(max=if(compacto)108.dp else 252.dp).verticalScroll(rememberScrollState()).padding(horizontal=14.dp,vertical=6.dp)){
            if(fallo.isNotEmpty())Text(fallo,color=MaterialTheme.colorScheme.error)
            if(reducida || archivo.length()>33554432L)Text(if(reducida)"La cámara solo devolvió una miniatura. Repite la toma para mejorar la calidad." else "Se guardará una copia optimizada por tamaño.",style=MaterialTheme.typography.bodySmall)
            if(!previa){
                Text(when{
                    buscando->"Buscando bordes. Puedes ajustar las esquinas."
                    !valido->"Evita que los lados se crucen y amplía el área."
                    manual->"Encuadre manual. Ajusta los puntos antes de confirmar."
                    encontrado==null->"No se distinguió la hoja. Ajusta las cuatro esquinas de la guía."
                    else->"Bordes detectados. Arrastra los puntos para corregirlos."
                },color=if(valido)MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),verticalAlignment=Alignment.CenterVertically){
                    TextButton(enabled=libre && encontrado!=null,onClick={manual=false;puntos=encontrado!!.toFloatArray()}){Text("Usar bordes")}
                    TextButton(enabled=libre,onClick={manual=true;puntos=marco.toFloatArray()}){Text("Foto completa")}
                    TextButton(enabled=libre,onClick={seleccion=(seleccion+1)%4}){Text("Esquina ${seleccion+1}/4")}
                    listOf("←","↑","→","↓").forEachIndexed{i,s->
                        IconButton(enabled=libre,modifier=Modifier.semantics{contentDescription="Mover esquina ${seleccion+1} "+listOf("a la izquierda","arriba","a la derecha","abajo")[i]},onClick={
                            manual=true
                            val k=seleccion*2+i%2
                            puntos=puntos.copyOf().apply{this[k]=(this[k]+(if(i<2)-.002f else .002f)).coerceIn(0f,1f)}
                        }){Text(s)}
                    }
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                    listOf(8,6,2,4).forEachIndexed{i,o->
                        val titulo=listOf("↶ 90°","↷ 90°","↔","↕")[i]
                        val detalle=listOf("Izquierda","Derecha","Horizontal","Vertical")[i]
                        val descripcion=if(i<2)"Girar 90 grados a la "+detalle.lowercase() else "Voltear "+detalle.lowercase()
                        Surface(onClick={transformar(o)},enabled=libre,shape=MaterialTheme.shapes.medium,
                            color=MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier=Modifier.weight(1f).semantics{contentDescription=descripcion}){
                            Column(Modifier.padding(vertical=6.dp),horizontalAlignment=Alignment.CenterHorizontally){
                                Text(titulo,style=MaterialTheme.typography.titleMedium,color=MaterialTheme.colorScheme.primary)
                                Text(detalle,style=MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                TextButton(enabled=libre && valido,onClick={ajustes=true}){Text("Ajustes y contorno")}
                (perfiles+listOf("Original","Texto nítido","Automático")).forEach{modo->
                    FilterChip(selected=filtro==modo,enabled=libre,onClick={
                        if(filtro!=modo){corregida=null;filtro=modo;acabado=acabado.perfil(modo)}
                    },label={Text(modo)})
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=6.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            OutlinedButton(onClick={previa=!previa},enabled=libre && (previa || valido),modifier=Modifier.weight(1f)){Text(if(previa)"Ajustar" else "Vista previa")}
            Button(onClick={confirmar(puntos.toList(),filtro,orientacion,acabado)},enabled=libre && !buscando && valido && (!previa || corregida!=null),modifier=Modifier.weight(1.25f)){Text("Confirmar hoja")}
        }
    }
}
