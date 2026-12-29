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
    archivo:File, disponible:Boolean, cancelar:()->Unit, repetir:()->Unit,
    confirmar:(List<Float>,Boolean)->Unit
){
    var original by remember{mutableStateOf<Bitmap?>(null)}
    var encontrado by remember{mutableStateOf<List<Float>?>(null)}
    var puntos by rememberSaveable{mutableStateOf(floatArrayOf())}
    var auto by rememberSaveable{mutableStateOf(true)}
    var previa by rememberSaveable{mutableStateOf(false)}
    var fallo by remember{mutableStateOf(false)}
    var corregida by remember{mutableStateOf<Bitmap?>(null)}
    var errorVista by remember{mutableStateOf(false)}
    var seleccion by rememberSaveable{mutableIntStateOf(0)}
    var arrastre by remember{mutableIntStateOf(-1)}
    BackHandler(enabled=disponible){if(previa)previa=false else cancelar()}
    LaunchedEffect(archivo){
        try{
            val (b,a)=withContext(Dispatchers.IO){
                require(archivo.length() in 1L..33554432L)
                val imagen=decodificar(archivo.readBytes(),1350)
                imagen to detectarFoto(imagen)
            }
            encontrado=a
            if(puntos.size!=8)puntos=(a ?: marco).toFloatArray()
            original=b
        }catch(e:CancellationException){throw e}
        catch(_:Exception){fallo=true}
    }
    val valido=marcoValido(puntos.toList())
    LaunchedEffect(previa,auto,original){
        corregida=null
        errorVista=false
        val foto=original ?: return@LaunchedEffect
        if(previa && valido){
            val coordenadas=puntos.toList()
            try{
                corregida=withContext(Dispatchers.Default){
                    val r=if(coordenadas==marco)foto else perspectiva(foto,coordenadas)
                    if(auto){
                        val destino=if(r===foto || !r.isMutable)r.copy(Bitmap.Config.ARGB_8888,true) else r
                        mejorarFoto(destino)
                        destino
                    }else r
                }
            }catch(e:CancellationException){throw e}
            catch(_:Exception){errorVista=true}
        }
    }
    val foto=original
    Column(Modifier.fillMaxSize()){
        Cabecera(if(previa)"Vista previa" else "Encuadrar hoja",{if(previa)previa=false else cancelar()}){
            TextButton(onClick=repetir,enabled=disponible){Text("Repetir")}
        }
        if(foto==null){
            Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){
                if(fallo)Text("Captura no disponible. Repite la foto.")else CircularProgressIndicator()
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
                    if(!previa){
                        Canvas(Modifier.fillMaxSize().pointerInput(foto){
                            detectDragGestures(onDragStart={pos->
                                seleccion=(0..3).minBy{hypot(pos.x-puntos[it*2]*size.width,pos.y-puntos[it*2+1]*size.height)}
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
        val compacto=androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp<540
        Column(Modifier.fillMaxWidth().heightIn(max=if(compacto)138.dp else 268.dp).verticalScroll(rememberScrollState()).padding(horizontal=14.dp,vertical=6.dp)){
            if(!previa){
                Text(when{
                    !valido->"Evita que los lados se crucen y amplía el área."
                    encontrado==null->"Sin bordes seguros. Arrastra las cuatro esquinas."
                    else->"Ajusta las esquinas arrastrando los puntos."
                },color=if(valido)MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),verticalAlignment=Alignment.CenterVertically){
                    TextButton(enabled=encontrado!=null,onClick={puntos=encontrado!!.toFloatArray()}){Text("Automático")}
                    TextButton(onClick={puntos=marco.toFloatArray()}){Text("Foto completa")}
                    TextButton(onClick={seleccion=(seleccion+1)%4}){Text("Esquina ${seleccion+1}/4")}
                    listOf("←","↑","→","↓").forEachIndexed{i,s->
                        IconButton(modifier=Modifier.semantics{contentDescription="Mover esquina ${seleccion+1} "+listOf("a la izquierda","arriba","a la derecha","abajo")[i]},onClick={
                            val k=seleccion*2+i%2
                            puntos=puntos.copyOf().apply{this[k]=(this[k]+(if(i<2)-.002f else .002f)).coerceIn(0f,1f)}
                        }){Text(s)}
                    }
                }
            }
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                Text("Mejorar luz y contraste",Modifier.weight(1f),style=MaterialTheme.typography.labelLarge)
                Switch(checked=auto,onCheckedChange={auto=it})
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                OutlinedButton(onClick={previa=!previa},enabled=previa || valido,modifier=Modifier.weight(1f)){Text(if(previa)"Ajustar" else "Vista previa")}
                Button(onClick={confirmar(puntos.toList(),auto)},enabled=disponible && valido && (!previa || corregida!=null),modifier=Modifier.weight(1.25f)){Text("Confirmar hoja")}
            }
        }
    }
}
