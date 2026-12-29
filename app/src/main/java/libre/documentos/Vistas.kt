package libre.documentos

import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import java.io.File
import kotlinx.coroutines.*

@Composable internal fun Cabecera(t:String,volver:()->Unit,accion:@Composable RowScope.()->Unit={}){
    Row(Modifier.fillMaxWidth().padding(end=8.dp),verticalAlignment=Alignment.CenterVertically){
        IconButton(onClick=volver){Dibujo("Volver")}
        Text(t,Modifier.weight(1f),style=MaterialTheme.typography.titleLarge,maxLines=1,overflow=TextOverflow.Ellipsis)
        accion()
    }
}
@Composable internal fun Portada(lista:List<Proyecto>,privado:Boolean,ver:Boolean,biblioteca:(Boolean)->Unit,
    volver:()->Unit,abrir:(Proyecto)->Unit,hacer:(String)->Unit,gestionar:(Proyecto,String)->Unit){
    var buscar by remember{mutableStateOf("")}
    var todas by rememberSaveable{mutableStateOf(false)}
    val scheme=MaterialTheme.colorScheme
    var favoritos by remember{mutableStateOf(false)}
    val items=remember(lista,ver,privado,buscar,favoritos){
        when{
            !ver && privado->emptyList()
            !ver->lista.take(3)
            else->lista.filter{p->(!favoritos || p.estrella) && (buscar.isBlank() || p.nombre.contains(buscar,true) ||
                p.carpeta.contains(buscar,true) || (!privado && p.hojas.any{h->h.capas.none{it.modo=="Ocultar"} &&
                    (h.texto.contains(buscar,true) || h.capas.any{it.modo=="Texto" && it.datos.contains(buscar,true)})}))}
        }
    }
    androidx.activity.compose.BackHandler(enabled=ver){biblioteca(false)}
    Column(Modifier.fillMaxSize().widthIn(max=760.dp)){
        Cabecera(if(ver)"Mi biblioteca" else "Documentos",{if(ver)biblioteca(false) else volver()}){
            if(!ver)TextButton(onClick={biblioteca(true)}){Text("Mi biblioteca")}
        }
        LazyColumn(Modifier.fillMaxWidth().weight(1f),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
            if(!ver){
                item{
                    Surface(onClick={hacer("Escanear")},shape=MaterialTheme.shapes.extraLarge,color=scheme.primary,contentColor=scheme.onPrimary){
                        Row(Modifier.fillMaxWidth().padding(20.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
                            Surface(shape=MaterialTheme.shapes.large,color=scheme.onPrimary.copy(alpha=.14f),contentColor=scheme.onPrimary){
                                Box(Modifier.padding(13.dp)){Dibujo("Escanear")}
                            }
                            Column(Modifier.weight(1f)){
                                Text("Escanear",style=MaterialTheme.typography.titleLarge)
                                Text("Una o varias hojas en un proyecto",style=MaterialTheme.typography.bodySmall)
                            }
                            Dibujo("Siguiente")
                        }
                    }
                }
                item{
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
                        listOf("Abrir archivo" to "Carpeta","Crear en blanco" to "Nuevo").forEach{(t,ico)->
                            Surface(onClick={hacer(if(ico=="Nuevo")"Crear" else "Abrir")},modifier=Modifier.weight(1f),shape=MaterialTheme.shapes.large,color=scheme.surfaceContainerHigh){
                                Row(Modifier.heightIn(min=58.dp).padding(10.dp),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
                                    Dibujo(ico);Text(t,style=MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
                item{
                    Text("PDF, imágenes, TXT y Word (.docx). De Word se importa el texto editable, sin imágenes ni diseño original.",
                        style=MaterialTheme.typography.bodySmall,color=scheme.onSurfaceVariant)
                }
                item{
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Text("Herramientas",Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
                        TextButton(onClick={todas=!todas}){Text(if(todas)"Menos" else "Ver todas")}
                    }
                }
                item{
                    BoxWithConstraints(Modifier.fillMaxWidth()){
                        val cols=if(maxWidth<310.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale>1.15f)2 else 4
                        Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
                            val accesos=listOf("Unir PDF","Dividir","Comprimir","Convertir")+if(todas)listOf("OCR","Editar PDF","Organizar","Anotar")else emptyList()
                            accesos.chunked(cols).forEach{grupo->
                                Row{grupo.forEach{a->
                                    val icono=when(a){"OCR"->"Buscar";"Editar PDF"->"Editar";"Organizar"->"Capas";else->a}
                                    Column(Modifier.weight(1f).clickable{hacer(a)}.padding(vertical=4.dp),horizontalAlignment=Alignment.CenterHorizontally){
                                        Surface(shape=MaterialTheme.shapes.large,color=scheme.secondaryContainer,contentColor=scheme.onSecondaryContainer){
                                            Box(Modifier.padding(13.dp)){Dibujo(icono)}
                                        }
                                        Spacer(Modifier.height(7.dp));Text(a,style=MaterialTheme.typography.labelMedium)
                                    }
                                }}
                            }
                        }
                    }
                }
                item{
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Text(if(privado)"Biblioteca privada" else "Recientes",Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
                        TextButton(onClick={biblioteca(true)}){Text(if(privado)"Abrir" else "Ver todos")}
                    }
                }
            }else item{
                OutlinedTextField(buscar,{buscar=it},Modifier.fillMaxWidth(),singleLine=true,label={Text(if(privado)"Nombre o carpeta" else "Nombre, carpeta o texto reconocido")})
                Text("Los cambios se guardan en este dispositivo. Toca un proyecto para continuar o abre su menú para compartirlo.",style=MaterialTheme.typography.bodySmall,color=scheme.onSurfaceVariant,modifier=Modifier.padding(top=8.dp))
                FilterChip(selected=favoritos,onClick={favoritos=!favoritos},label={Text("Favoritos")})
            }
            if(items.isEmpty())item{
                Text(when{
                    lista.isEmpty()->"Tus proyectos se guardarán aquí automáticamente."
                    !ver && privado->"Abre la biblioteca para consultar tus proyectos."
                    else->"Sin coincidencias"
                },style=MaterialTheme.typography.bodyMedium,color=scheme.onSurfaceVariant)
            }
            itemsIndexed(items,key={_,p->p.id}){_,p->
                var menu by remember{mutableStateOf(false)}
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    Row(Modifier.weight(1f).clickable{abrir(p)}.heightIn(min=62.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
                        Dibujo("Carpeta")
                        Column{
                            Text((if(p.estrella)"★  " else "")+p.nombre,style=MaterialTheme.typography.titleSmall,maxLines=2,overflow=TextOverflow.Ellipsis)
                            Text(listOf("${p.hojas.size} pág.",if(p.hojas.size>1)"Continuar en ${p.ultima+1}" else "",p.carpeta).filter{it.isNotBlank()}.joinToString(" · "),style=MaterialTheme.typography.bodySmall,color=scheme.onSurfaceVariant)
                        }
                    }
                    Box{
                        IconButton(onClick={menu=true}){Dibujo("Más")}
                        DropdownMenu(expanded=menu,onDismissRequest={menu=false}){
                            DropdownMenuItem(text={Text("Continuar editando")},onClick={menu=false;abrir(p)})
                            listOf("Compartir PDF","Exportar copia","Renombrar","Duplicar","Carpeta",
                                if(p.estrella)"Quitar de favoritos" else "Añadir a favoritos").forEach{a->
                                DropdownMenuItem(text={Text(a)},onClick={menu=false;gestionar(p,a)})
                            }
                            DropdownMenuItem(text={Text("Eliminar",color=scheme.error)},onClick={menu=false;gestionar(p,"Eliminar")})
                        }
                    }
                }
                HorizontalDivider(color=scheme.outlineVariant)
            }
        }
    }
}
@Composable internal fun Fila(items:List<String>,activo:String="",accion:(String)->Unit){
    key(items){
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=8.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)){
            items.forEach{item->
                if(activo.isBlank())TextButton(onClick={accion(item)},contentPadding=PaddingValues(horizontal=10.dp)){Text(item)}
                else FilterChip(selected=activo==item,onClick={accion(item)},label={Text(item)})
            }
        }
    }
}
internal val miniaturas=Dispatchers.IO.limitedParallelism(1)
@Composable internal fun Organizar(archivo:Archivo,p:Proyecto,n:Int,volver:()->Unit,ver:(Int)->Unit,cambiar:(Proyecto,Int)->Unit,agregar:()->Unit){
    var rango by rememberSaveable(p.id){mutableStateOf("")}
    val orden=runCatching{indices(rango,p.hojas.size)}.getOrNull()
    Column{
        Cabecera("Páginas",volver){TextButton(onClick=agregar){Text("+ Archivo")}}
        OutlinedTextField(rango,{rango=it},Modifier.fillMaxWidth().padding(horizontal=12.dp),label={Text("Orden o extracción · 3,1-2")},isError=orden==null)
        Fila(listOf("Aplicar orden","Intercalar","Invertir","Impares","Pares","Añadir hoja")){a->
            val hojas=when(a){
                "Aplicar orden"->orden?.map{p.hojas[it]} ?:return@Fila
                "Añadir hoja"->p.hojas+Hoja()
                "Invertir"->p.hojas.reversed()
                "Impares"->{rango=p.hojas.indices.filter{it%2==0}.joinToString(","){(it+1).toString()};return@Fila}
                "Pares"->{rango=p.hojas.indices.filter{it%2==1}.joinToString(","){(it+1).toString()};return@Fila}
                else->{val m=(p.hojas.size+1)/2;(0 until m).flatMap{listOfNotNull(p.hojas[it],p.hojas.getOrNull(m+it))}}
            }
            rango="";cambiar(p.copy(hojas=hojas),0)
        }
        LazyColumn(Modifier.weight(1f)){
            itemsIndexed(p.hojas){i,h->
                Row(Modifier.fillMaxWidth().padding(horizontal=10.dp),verticalAlignment=Alignment.CenterVertically){
                    val mini by produceState<android.graphics.Bitmap?>(null,h){
                        value=null
                        value=withContext(miniaturas){runCatching{archivo.imagen(h,120)}.getOrNull()}
                    }
                    Box(Modifier.size(44.dp,60.dp).clickable{ver(i)}){
                        mini?.let{Image(it.asImageBitmap(),"Página "+(i+1),Modifier.fillMaxSize())}
                    }
                    TextButton(onClick={ver(i)},modifier=Modifier.weight(1f)){Text("${i+1} · ${h.tipo} ${h.pagina+1}",color=if(i==n)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)}
                    listOf("↑","↓","+","×").forEachIndexed{j,t->
                        IconButton(modifier=Modifier.semantics{contentDescription=listOf("Subir","Bajar","Duplicar","Eliminar")[j]+" página "+(i+1)},enabled=when(j){0->i>0;1->i<p.hojas.lastIndex;3->p.hojas.size>1;else->true},onClick={
                            val l=p.hojas.toMutableList()
                            when(j){0->java.util.Collections.swap(l,i,i-1);1->java.util.Collections.swap(l,i,i+1);2->l.add(i,h);else->l.removeAt(i)}
                            rango="";cambiar(p.copy(hojas=l),when(j){0->i-1;1,2->i+1;else->i.coerceAtMost(l.lastIndex)})
                        }){Text(t)}
                    }
                }
            }
        }
    }
}
@Composable internal fun Exportar(archivo:Archivo,p:Proyecto,inicial:String,volver:()->Unit,enviar:(Salida,List<Int>)->Unit){
    var formato by rememberSaveable(p.id){mutableStateOf(when(inicial){"Comprimir","Dividir"->inicial;"Convertir"->"PNG";else->"PDF"})}
    if(formato=="Dividir"){
        Division(archivo,p,{if(inicial=="Dividir")volver() else formato="PDF"},enviar)
        return
    }
    var papel by rememberSaveable(p.id){mutableStateOf("Original")}
    var num by rememberSaveable(p.id){mutableStateOf(false)}
    var calidad by rememberSaveable(p.id){mutableFloatStateOf(if(inicial=="Comprimir")52f else 86f)}
    var rango by rememberSaveable(p.id){mutableStateOf("")}
    val r=runCatching{indices(rango,p.hojas.size)}.getOrNull()
    Column(Modifier.verticalScroll(rememberScrollState())){
        Cabecera("Exportar copia",volver)
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
            Text("Formato · $formato",style=MaterialTheme.typography.titleMedium)
            Fila(listOf("PDF","PDF plano","Dividir","Comprimir"),formato){formato=it;if(it=="Comprimir")calidad=52f}
            Fila(listOf("PNG","JPG","WEBP","TXT","MD","HTML"),formato){formato=it}
            OutlinedTextField(rango,{rango=it},Modifier.fillMaxWidth(),label={Text("Páginas · vacío para todas")},isError=r==null)
            if(formato in listOf("PDF","PDF plano","Comprimir","Dividir")){
                Text("Papel · $papel")
                Fila(listOf("Original","A4","Carta"),papel){papel=it}
                Row(verticalAlignment=Alignment.CenterVertically){Checkbox(num,{num=it});Text("Numerar páginas")}
            }
            if(formato !in listOf("TXT","MD","HTML","PNG")){
                Text("Calidad de imagen · ${calidad.toInt()} %")
                Slider(calidad,{calidad=it},valueRange=35f..100f)
            }
            val detalle=when(formato){
                "Dividir"->"ZIP con un PDF por página."
                "Comprimir"->"Se vuelven a generar las imágenes. El tamaño podría aumentar si el original ya está optimizado."
                "PNG","WEBP","JPG"->if((r?.size ?: 0)>1)"Se guardarán las imágenes en un ZIP." else "Se exportará una imagen."
                "TXT","MD","HTML"->"Solo texto. Para páginas fotografiadas, ejecuta OCR primero."
                else->""
            }
            if(detalle.isNotEmpty())Text(detalle,style=MaterialTheme.typography.bodySmall)
            if(formato in listOf("PDF","PDF plano","Comprimir","Dividir"))Text("Las páginas con capas, recortes, filtros, OCR, numeración o cambio de papel se convierten en imagen. La búsqueda añadida es aproximada. PDF plano descarta el texto y los formularios. Se omiten las firmas digitales, los enlaces y los adjuntos.",style=MaterialTheme.typography.bodySmall)
            if(p.protegido)Text("La copia se guardará sin contraseña.",color=MaterialTheme.colorScheme.error)
            if(p.hojas.any{h->h.capas.any{it.modo=="Ocultar"}})Text("Revisa las zonas cubiertas. No se certifica la anonimización.",color=MaterialTheme.colorScheme.error)
            Button(onClick={r?.let{enviar(Salida(formato,calidad.toInt(),papel,num),it)}},enabled=r!=null,modifier=Modifier.fillMaxWidth()){Text(if(r==null)"Revisa el rango" else "Guardar copia · ${r.size} pág.")}
        }
    }
}

@Composable internal fun NombreInicial(p:Proyecto,escaneo:Boolean,alGuardar:(String,Boolean)->Unit,alCerrar:()->Unit){
    var nombre by rememberSaveable(p.id){mutableStateOf(p.nombre)}
    val valido=runCatching{nombreProyecto(nombre)}.isSuccess
    AlertDialog(onDismissRequest=alCerrar,title={Text("Nombre del proyecto")},text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
            OutlinedTextField(nombre,{if(it.length<=96)nombre=it},label={Text("Nombre")},singleLine=true,
                modifier=Modifier.fillMaxWidth(),isError=!valido)
            Text("Guardado en Mi biblioteca. Los cambios se guardan automáticamente en este dispositivo.",
                style=MaterialTheme.typography.bodyMedium)
            if(escaneo)OutlinedButton(onClick={alGuardar(nombre,true)},enabled=valido,modifier=Modifier.fillMaxWidth()){
                Text("Guardar y escanear otra hoja")
            }
        }
    },confirmButton={Button(onClick={alGuardar(nombre,false)},enabled=valido){Text("Continuar")}},
        dismissButton={TextButton(onClick=alCerrar){Text("Usar nombre inicial")}})
}
