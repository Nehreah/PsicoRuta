package libre.documentos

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
import androidx.compose.ui.input.pointer.pointerInput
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

private val trazos=mapOf(
    "Anterior" to "M15 5 L8 12 L15 19",
    "Siguiente" to "M9 5 L16 12 L9 19",
    "Deshacer" to "M9 4 L3 10 L9 16 M4 10 H14 Q21 10 21 20",
    "Rehacer" to "M15 4 L21 10 L15 16 M20 10 H10 Q3 10 3 20",
    "Editar" to "M4 16 L16 4 L20 8 L8 20 L4 20 Z M13 7 L17 11",
    "Anotar" to "M3 17 Q8 4 12 5 Q15 6 8 17 Q13 11 15 15 Q16 19 21 13 M3 21 H21",
    "Capas" to "M2 8 L12 3 L22 8 L12 13 Z M2 12 L12 17 L22 12 M2 16 L12 21 L22 16",
    "Filtros" to "M3 7 H10 M14 7 H21 M3 17 H6 M10 17 H21 M10 5 H14 V9 H10 Z M6 15 H10 V19 H6 Z",
    "Más" to "M4 11 H6 V13 H4 Z M11 11 H13 V13 H11 Z M18 11 H20 V13 H18 Z",
    "Nuevo" to "M12 4 V20 M4 12 H20",

    "Carpeta" to "M2 7 L2 5 Q2 4 4 4 H9 L12 7 H20 Q22 7 22 9 V19 Q22 20 20 20 H4 Q2 20 2 18 Z M7 11 H17 M7 15 H14",
    "Escanear" to "M3 9 V4 H8 M16 4 H21 V9 M21 15 V20 H16 M8 20 H3 V15 M2 12 H22",
    "Unir PDF" to "M3 4 H11 V11 H3 Z M13 4 H21 V11 H13 Z M7 14 H17 V21 H7 Z",
    "Dividir" to "M4 10 V3 H20 V10 M4 14 V21 H20 V14 M2 12 H6 M10 12 H14 M18 12 H22",
    "Comprimir" to "M3 3 L10 10 M4 10 H10 V4 M21 21 L14 14 M14 20 V14 H20",
    "Convertir" to "M3 8 H20 L15 3 M21 16 H4 L9 21",
    "Buscar" to "M17 10 A7 7 0 1 1 3 10 A7 7 0 1 1 17 10 M15 15 L21 21",
    "Volver" to "M21 12 H3 L11 4 M3 12 L11 20"
)
internal fun simbolo(nombre:String)=ImageVector.Builder(nombre,24.dp,24.dp,24f,24f).apply{
    addPath(pathData=PathParser().parsePathString(trazos.getValue(nombre)).toNodes(),stroke=SolidColor(Color.Black),strokeLineWidth=1.8f)
}.build()
@Composable internal fun Dibujo(nombre:String)=Icon(remember(nombre){simbolo(nombre)},if(nombre in listOf("Anterior","Siguiente","Deshacer","Rehacer","Buscar","Volver","Más"))nombre else null,Modifier.size(22.dp))

private class Locales:ActivityResultContracts.OpenMultipleDocuments(){
    override fun createIntent(context:android.content.Context,input:Array<String>)=
        super.createIntent(context,input).putExtra(Intent.EXTRA_LOCAL_ONLY,true)
}
private data class Pregunta(val titulo:String,val inicial:String,val aceptar:(String)->Unit)
private data class Trabajo(val p:Proyecto,val s:Salida,val rango:List<Int>)

@Composable
fun Documentos(privado:Boolean,salir:()->Unit){
    Dialog(onDismissRequest=salir,properties=DialogProperties(usePlatformDefaultWidth=false,dismissOnClickOutside=false)){
        Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background){
            Espacio(privado,salir)
        }
    }
}
@Composable
private fun Espacio(privado:Boolean,salir:()->Unit){
    val ctx=LocalContext.current
    val archivo=remember{Archivo(ctx.applicationContext)}
    val scope=rememberCoroutineScope()
    var lista by remember{mutableStateOf(emptyList<Proyecto>())}
    var id by rememberSaveable{mutableStateOf("")}
    var pag by rememberSaveable{mutableIntStateOf(0)}
    var abierto by remember{mutableStateOf<Proyecto?>(null)}
    var progreso by remember{mutableStateOf(false)}
    var tarea by remember{mutableStateOf<Job?>(null)}
    var estado by remember{mutableStateOf("")}
    var error by remember{mutableStateOf("")}
    var pregunta by remember{mutableStateOf<Pregunta?>(null)}
    var accion by rememberSaveable{mutableStateOf("")}
    var panel by rememberSaveable{mutableStateOf("")}
    var envio by remember{mutableStateOf<Trabajo?>(null)}
    var anterior by remember{mutableStateOf(emptyList<Proyecto>())}
    var siguiente by remember{mutableStateOf(emptyList<Proyecto>())}
    var revisar by rememberSaveable{mutableStateOf(false)}
    var foto by rememberSaveable{mutableStateOf("")}
    var pendiente by rememberSaveable{mutableStateOf(arrayListOf<Uri>())}
    val aviso=remember{SnackbarHostState()}
    fun ejecutar(nombre:String,bloque:suspend ()->Unit){
        if(tarea?.isActive==true)return
        estado=nombre
        progreso=nombre!="Guardando"
        tarea=scope.launch{
            val indicador=launch{ delay(320);progreso=true }
            try{bloque()}catch(e:CancellationException){throw e}
            catch(e:InvalidPasswordException){panel="clave"}
            catch(e:Exception){error=when(e){
                is IllegalArgumentException,is IllegalStateException->e.message?.take(130) ?: "Revisa el archivo"
                else->"Operación incompleta. Revisa el formato, los permisos y el espacio disponible."
            }}finally{indicador.cancel();progreso=false;estado=""}
        }
    }
    fun abrir(p:Proyecto?,n:Int=0){
        abierto=p
        id=p?.id.orEmpty()
        pag=n.coerceIn(0,maxOf(0,(p?.hojas?.size ?: 1)-1))
        panel=""
    }
    suspend fun guardar(p:Proyecto,n:Int,historial:Boolean=true){
        val actualizado=p.copy(ultima=n.coerceIn(0,maxOf(0,p.hojas.lastIndex)))
        withContext(Dispatchers.IO){archivo.guardar(actualizado)}
        val antes=abierto
        if(historial && antes!=null && antes.id==p.id){
            anterior=(anterior+antes).takeLast(24)
            siguiente=emptyList()
        }
        lista=listOf(actualizado)+lista.filterNot{it.id==p.id}
        abrir(actualizado,n)
    }
    fun cambiar(p:Proyecto,n:Int){ejecutar("Guardando"){if(p!=abierto)guardar(p,n)}}
    fun pedir(t:String,v:String,f:(String)->Unit){pregunta=Pregunta(t,v,f)}
    var listo by remember{mutableStateOf(false)}
    LaunchedEffect(Unit){
        ejecutar("Abriendo biblioteca"){
            lista=withContext(Dispatchers.IO){archivo.listar()}
            abierto=lista.find{it.id==id}
            if(abierto==null){id="";panel=""}else pag=pag.coerceIn(0,abierto!!.hojas.lastIndex)
            listo=true
            if(archivo.ilegibles>0)error="No se pudieron leer ${archivo.ilegibles} borradores. Se conservaron sus archivos."
        }
    }
    fun importar(uris:List<Uri>,clave:String=""){
        if(uris.isEmpty())return
        if(accion=="Unir PDF" && uris.size<2){error="Selecciona al menos dos PDF para unirlos.";return}
        pendiente=ArrayList(uris)
        val p=abierto ?: Proyecto(nombre="Documento "+(lista.size+1),hojas=emptyList())
        ejecutar("Importando"){
            val nuevo=withContext(Dispatchers.IO){
                val entrada=archivo.importar(p,uris,clave)
                if(accion=="Imagen"){
                    require(entrada.hojas.last().tipo=="imagen"){"Selecciona una imagen válida"}
                    val ruta=entrada.hojas.last().origen
                    val l=p.hojas.toMutableList()
                    l[pag]=l[pag].copy(capas=l[pag].capas+Capa("Imagen",ruta,listOf(.08f,.08f),35))
                    p.copy(hojas=l)
                }else entrada
            }
            guardar(nuevo,if(accion=="Imagen")pag else p.hojas.size)
            pendiente=arrayListOf()

            panel=when(accion){"Dividir","Comprimir","Convertir"->"salida";"OCR"->"OCR";"Unir PDF","Organizar","Añadir"->"Páginas";else->""}
        }
    }
    val imagen=rememberLauncherForActivityResult(Locales()){uris->if(uris.isNotEmpty())importar(uris.take(1))}
    val selector=rememberLauncherForActivityResult(Locales()){importar(it)}
    fun elegir(a:String){
        accion=a
        selector.launch(if(a=="Unir PDF" || a=="Dividir")arrayOf("application/pdf") else arrayOf("image/*","application/pdf","text/plain"))
    }
    fun uriFoto()=FileProvider.getUriForFile(ctx,ctx.packageName+".documentos",File(ctx.cacheDir,"tomas/$foto"))
    fun descartar(){
        revisar=false
        if(foto.isNotEmpty())File(ctx.cacheDir,"tomas/$foto").delete()
        foto=""
    }
    val camara=rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()){ok->
        if(ok && foto.isNotBlank())revisar=true else descartar()
    }
    fun escanear(){
        if((abierto?.hojas?.size ?: 0)>=300){error="Este documento ya tiene 300 páginas.";return}
        accion="Escanear"
        runCatching{
            val dir=File(ctx.cacheDir,"tomas").apply{mkdirs()}
            foto=uid()+".jpg"
            File(dir,foto).createNewFile()
            camara.launch(uriFoto())
        }.onFailure{descartar();error="No se pudo abrir la cámara. Puedes importar una imagen."}
    }
    val guardarComo=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){res->
        val uri=res.data?.data
        val trabajo=envio
        envio=null
        if(res.resultCode==android.app.Activity.RESULT_OK && uri!=null){
            if(trabajo==null)error="Se recuperó el proyecto. Repite la exportación."
            else ejecutar("Exportando"){
                val job=currentCoroutineContext()
                withContext(Dispatchers.IO){
                    val temporal=File.createTempFile("salida",".tmp",ctx.cacheDir)
                    try{
                        temporal.outputStream().buffered().use{out->
                            archivo.exportar(trabajo.rango.map{trabajo.p.hojas[it]},trabajo.s,out){n->
                                job.ensureActive()
                                scope.launch{if(job.isActive)estado="Exportando $n de "+trabajo.rango.size}
                            }
                        }
                        job.ensureActive()
                        require(temporal.length()>0)
                        withContext(Dispatchers.Main){estado="Guardando copia"}
                        temporal.inputStream().use{entrada->requireNotNull(ctx.contentResolver.openOutputStream(uri,"wt")).use{entrada.copyTo(it)}}
                    }finally{temporal.delete()}
                }
                panel=""
                scope.launch{
                    if(aviso.showSnackbar("Copia exportada","Compartir")==SnackbarResult.ActionPerformed){
                        runCatching{ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{
                            type=ctx.contentResolver.getType(uri) ?: "*/*"
                            putExtra(Intent.EXTRA_STREAM,uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        },"Compartir copia"))}.onFailure{error="No se pudo compartir"}
                    }
                }
            }
        }
    }
    fun volver(){
        when{
            estado!=""->Unit
            revisar->descartar()
            panel!=""->panel=""
            abierto!=null->{abrir(null);anterior=emptyList();siguiente=emptyList();accion=""}
            else->salir()
        }
    }
    androidx.activity.compose.BackHandler{volver()}
    Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding()){
        val p=abierto
        if(revisar && foto.isNotBlank()){
            key(foto){
                RevisionDeHoja(File(ctx.cacheDir,"tomas/$foto"),listo && estado.isEmpty(),::descartar,{descartar();escanear()}){puntos,auto->
                    val base=p ?: Proyecto(nombre="Documento "+(lista.size+1),hojas=emptyList())
                    val uri=uriFoto()
                    ejecutar("Confirmando hoja"){
                        val nuevo=withContext(Dispatchers.IO){
                            require(marcoValido(puntos))
                            val entrada=archivo.importar(base,listOf(uri),"")
                            val hoja=entrada.hojas.last()
                            require(hoja.tipo=="imagen"){"La captura no es una imagen"}
                            entrada.copy(hojas=base.hojas+hoja.recortar(puntos).aplicarFiltro(if(auto)"Automático" else "Original"))
                        }
                        guardar(nuevo,base.hojas.size)
                        descartar()
                    }
                }
            }
        }else if(p==null){
            Portada(lista,privado,::volver,{accion="";abrir(it,it.ultima)}, {a->
                when(a){
                    "Escanear"->escanear()
                    "Crear"->pedir("Nombre del documento","Documento "+(lista.size+1)){cambiar(Proyecto(nombre=it,hojas=listOf(Hoja())),0)}
                    else->elegir(a)
                }
            },{x->pedir("Eliminar proyecto y originales internos",""){ejecutar("Eliminando"){
                withContext(Dispatchers.IO){archivo.borrar(x)}
                lista=lista-x
            }}})
        }else{
            val h=p.hojas[pag.coerceIn(0,p.hojas.lastIndex)]
            fun modificar(v:Hoja)=cambiar(p.copy(hojas=p.hojas.toMutableList().apply{set(pag,v)}),pag)
            when(panel){
                "salida"->Exportar(p,accion,::volver){s,r->
                    val ext=when(s.formato){"Dividir"->"zip";"Comprimir","PDF plano"->"pdf";"PNG","JPG","WEBP"->if(r.size>1)"zip" else s.formato.lowercase();else->s.formato.lowercase()}
                    val mime=android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
                    envio=Trabajo(p,s,r)
                    guardarComo.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).apply{
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type=mime
                        putExtra(Intent.EXTRA_LOCAL_ONLY,true)
                        putExtra(Intent.EXTRA_TITLE,p.nombre.replace(Regex("[^a-zA-Z0-9 áéíóúñ_-]"),"_")+"."+ext)
                    })
                }
                "Páginas"->Organizar(archivo,p,pag,::volver,{abrir(p,it)},{actual,n->
                    ejecutar("Guardando"){guardar(actual,n);panel="Páginas"}
                },{elegir("Añadir")})
                else->Lienzo(archivo,p,pag,accion,anterior.isNotEmpty(),siguiente.isNotEmpty(),{pag=it},::volver,::modificar){a->
                    when(a){
                        "Exportar"->{accion="PDF";panel="salida"}
                        "Páginas"->panel=a
                        "Filtro global"->cambiar(p.copy(hojas=p.hojas.map{it.aplicarFiltro(h.filtro)}),pag)
                        "Duplicar página"->cambiar(p.copy(hojas=p.hojas.toMutableList().apply{add(pag+1,h)}),pag+1)
                        "Nueva hoja"->cambiar(p.copy(hojas=p.hojas.toMutableList().apply{add(pag+1,Hoja())}),pag+1)
                        "Escanear"->escanear()
                        "Añadir"->elegir(a)
                        "Imagen"->{accion=a;imagen.launch(arrayOf("image/*"))}
                        "Dos caras"->if(pag<p.hojas.lastIndex){
                            ejecutar("Componiendo caras"){
                                val nueva=withContext(Dispatchers.IO){
                                    val lienzo=android.graphics.Bitmap.createBitmap(1414,2000,android.graphics.Bitmap.Config.ARGB_8888)
                                    lienzo.eraseColor(android.graphics.Color.WHITE)
                                    val canvas=android.graphics.Canvas(lienzo)
                                    repeat(2){i->
                                        val b=archivo.imagen(p.hojas[pag+i],1400)
                                        val k=minOf(1260f/b.width,850f/b.height)
                                        val dx=(1414-b.width*k)/2
                                        val dy=500f+i*1000f-b.height*k/2
                                        canvas.drawBitmap(b,null,android.graphics.RectF(dx,dy,1414-dx,dy+b.height*k),null)
                                        b.recycle()
                                    }
                                    val out=java.io.ByteArrayOutputStream()
                                    check(lienzo.compress(android.graphics.Bitmap.CompressFormat.JPEG,94,out))
                                    lienzo.recycle()
                                    Hoja(archivo.fuente(p.id,out.toByteArray()),"imagen")
                                }
                                guardar(p.copy(hojas=p.hojas.take(pag)+nueva+p.hojas.drop(pag+2)),pag)
                            }
                        }else error="Añade otra página. Esta acción combina la actual y la siguiente."
                        "Libro"->{ val l=p.hojas.toMutableList();l.removeAt(pag);l.addAll(pag,listOf(h.copy(esquinas=listOf(0f,0f,.5f,0f,.5f,1f,0f,1f),texto=""),h.copy(esquinas=listOf(.5f,0f,1f,0f,1f,1f,.5f,1f),texto="")));cambiar(p.copy(hojas=l),pag) }
                        "Nombre"->pedir("Nombre del documento",p.nombre){cambiar(p.copy(nombre=it),pag)}
                        "Carpeta"->pedir("Carpeta o asignatura",p.carpeta){cambiar(p.copy(carpeta=it),pag)}
                        "Favorito"->cambiar(p.copy(estrella=!p.estrella),pag)
                        "Deshacer","Rehacer"->{
                            val atras=a=="Deshacer"
                            val destino=if(atras)anterior.lastOrNull() else siguiente.lastOrNull()
                            if(destino!=null)ejecutar(a){
                                guardar(destino,pag,false)
                                if(atras){anterior=anterior.dropLast(1);siguiente=siguiente+p}
                                else{siguiente=siguiente.dropLast(1);anterior=anterior+p}
                            }else error="Sin cambios para "+a.lowercase()
                        }
                        "Formulario"->ejecutar("Leyendo campos"){
                            val campos=withContext(Dispatchers.IO){archivo.campos(h)}
                            require(campos.isNotEmpty()){"Sin campos compatibles"}
                            pedir("Campo · "+campos.keys.joinToString(", ").take(120),campos.keys.first()){k->
                                if(k in campos)pedir("Valor de $k",h.campos[k] ?: campos[k].orEmpty()){v->
                                    val hojas=p.hojas.map{if(it.origen==h.origen)it.copy(campos=it.campos+(k to v),texto="",cajas=emptyList()) else it}
                                    ejecutar("Validando formulario"){
                                        withContext(Dispatchers.IO){archivo.editar(hojas[pag])}
                                        guardar(p.copy(hojas=hojas),pag)
                                    }
                                }else error="Campo inexistente"
                            }
                        }
                        "Corregir PDF"->pedir("Fragmento completo (fuente estándar)",""){antes->
                            pedir("Sustituir por texto de igual o menor ancho",antes){nuevo->
                                val v=h.copy(cambio=antes to nuevo,texto="",cajas=emptyList())
                                ejecutar("Verificando"){withContext(Dispatchers.IO){archivo.editar(v)}
                                    guardar(p.copy(hojas=p.hojas.toMutableList().apply{set(pag,v)}),pag)}
                            }
                        }
                        "Texto extraído"->ejecutar("Extrayendo"){
                            val t=withContext(Dispatchers.IO){archivo.extraer(h.copy(capas=h.capas.filter{it.modo=="Ocultar"}))}
                            pedir("Texto para búsqueda y exportación",t){modificar(h.conTextoNuevo(it))}
                        }
                        "OCR"->panel="OCR"
                        else->Unit
                    }
                }
            }
            if(panel=="OCR")AlertDialog(onDismissRequest=::volver,title={Text("Reconocer texto")},text={
                Column{listOf("spa" to "Español","eng" to "Inglés","spa+eng" to "Ambos idiomas").forEach{(lang,label)->
                    TextButton(onClick={
                        panel=""
                        ejecutar("OCR"){
                            val hojas=p.hojas.toMutableList()
                            for(i in hojas.indices){
                                estado="OCR · "+(i+1)+" de "+hojas.size
                                val texto=withContext(Dispatchers.IO){
                                    val actual=hojas[i]
                                    if(actual.directa() && archivo.extraer(actual).isNotBlank())actual
                                    else archivo.ocr(actual,lang)
                                }
                                hojas[i]=texto
                            }
                            guardar(p.copy(hojas=hojas),pag)
                        }
                    }){Text(label)}
                }}
            },confirmButton={TextButton(onClick=::volver){Text("Cancelar")}})
        }
        SnackbarHost(aviso,Modifier.align(Alignment.BottomCenter))
    }
    if(panel=="clave")Entrada("Contraseña del PDF","",true,{panel="";pendiente=arrayListOf()}){panel="";importar(pendiente,it)}
    pregunta?.let{q->Entrada(q.titulo,q.inicial,false,{pregunta=null}){pregunta=null;q.aceptar(it)}}
    if(error!="")AlertDialog(onDismissRequest={error=""},text={Text(error)},confirmButton={TextButton(onClick={error=""}){Text("Cerrar")}})
    if(estado=="Guardando" && !progreso) {
        Box(Modifier.fillMaxSize().pointerInput(Unit){awaitPointerEventScope{while(true)awaitPointerEvent().changes.forEach{it.consume()}}})
    }
    if(estado!="" && progreso)AlertDialog(onDismissRequest={},text={Column{Text(estado);LinearProgressIndicator(Modifier.fillMaxWidth())}},
        confirmButton={if(estado.startsWith("OCR") || estado.startsWith("Exportando"))TextButton(onClick={tarea?.cancel()}){Text("Cancelar")}})
}

@Composable internal fun Entrada(titulo:String,inicial:String,clave:Boolean=false,cerrar:()->Unit,aceptar:(String)->Unit){
    var v by remember(titulo,inicial){mutableStateOf(inicial)}
    val borrar=titulo.startsWith("Eliminar proyecto")
    AlertDialog(onDismissRequest=cerrar,title={Text(titulo)},text={
        if(borrar)Text("Esta acción no se puede deshacer. Las copias exportadas se conservan.")
        else OutlinedTextField(v,{v=it},Modifier.fillMaxWidth(),maxLines=8,visualTransformation=if(clave)PasswordVisualTransformation() else VisualTransformation.None)
    },confirmButton={TextButton(onClick={aceptar(v)},enabled=borrar || v.isNotBlank() || titulo.startsWith("Carpeta")){Text(if(borrar)"Eliminar" else "Aceptar")}},
        dismissButton={TextButton(onClick=cerrar){Text("Cancelar")}})
}

class ProveedorTomas : androidx.core.content.FileProvider()
