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
internal data class Trabajo(val id:String,val s:Salida,val rango:List<Int>):java.io.Serializable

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
    var biblioteca by rememberSaveable{mutableStateOf(false)}
    var nombrar by rememberSaveable{mutableStateOf("")}
    var compartir by remember{mutableStateOf<Proyecto?>(null)}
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
    var envio by rememberSaveable{mutableStateOf<Trabajo?>(null)}
    var destinoPendiente by rememberSaveable{mutableStateOf<Uri?>(null)}
    var entradas by rememberSaveable{mutableStateOf(arrayListOf<Uri>())}
    var sustituta by rememberSaveable{mutableStateOf<Uri?>(null)}
    var anterior by remember{mutableStateOf(emptyList<Proyecto>())}
    var siguiente by remember{mutableStateOf(emptyList<Proyecto>())}
    var revisar by rememberSaveable{mutableStateOf(false)}
    var reducida by rememberSaveable{mutableStateOf(false)}
    var orden by rememberSaveable{mutableStateOf(arrayListOf<Uri>())}
    var foto by rememberSaveable{mutableStateOf("")}
    var pendiente by rememberSaveable{mutableStateOf(arrayListOf<Uri>())}
    val aviso=remember{SnackbarHostState()}
    fun ejecutar(nombre:String,bloque:suspend ()->Unit){
        if(estado.isNotEmpty())return
        estado=nombre
        progreso=nombre!="Guardando"
        tarea=scope.launch{
            val indicador=launch{ delay(320);progreso=true }
            try{bloque()}catch(e:CancellationException){throw e}
            catch(e:InvalidPasswordException){
                if(nombre=="Importando")panel="clave" else error="El PDF requiere una contraseña. Vuelve a importarlo."
            }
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
        val antes=abierto
        withContext(Dispatchers.IO){archivo.guardar(actualizado,antes)}
        if(antes==null && accion!="Crear")nombrar=actualizado.id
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
            try{lista=withContext(Dispatchers.IO){archivo.listar(foto)}}
            catch(e:Exception){listo=true;entradas=arrayListOf();throw e}
            abierto=lista.find{it.id==id}
            if(archivo.fueRecuperado(id)){
                // El orden puede haber cambiado. Exigir una selección nueva antes de enviar la copia.
                envio=null
                destinoPendiente=null
                entradas=arrayListOf()
                panel=""
                accion=""
                pag=abierto?.ultima ?: 0
            }
            if(abierto==null){
                if(id.isNotBlank()){
                    entradas=arrayListOf()
                    error="No se pudo recuperar el proyecto abierto. Revisa la biblioteca."
                }
                id="";if(panel!="union" && panel!="clave")panel=""}else pag=pag.coerceIn(0,abierto!!.hojas.lastIndex)
            listo=true
            if(archivo.ilegibles>0 || archivo.recuperados>0)error=listOfNotNull(
                error.takeIf{it.isNotBlank()},
                if(archivo.recuperados>0)"Proyectos recuperados desde la copia de seguridad: ${archivo.recuperados}. Comprueba las páginas antes de compartir." else null,
                if(archivo.ilegibles>0)"Proyectos ilegibles: ${archivo.ilegibles}. Se conservaron sus archivos." else null
            ).joinToString("\n")
        }
    }
    fun importar(uris:List<Uri>,clave:String=""){
        if(uris.isEmpty())return
        if(accion in listOf("Añadir","Imagen") && abierto==null){error="Vuelve a abrir el documento antes de añadir archivos.";return}
        if(uris.size>300){error="Elige como máximo 300 archivos.";return}
        if(accion=="Unir PDF" && uris.size<2){error="Selecciona al menos dos PDF o imágenes.";return}
        pendiente=if(accion=="Unir PDF")arrayListOf() else ArrayList(uris)
        val previo=abierto
        val p=previo ?: Proyecto(nombre=nombreDisponible("Documento",lista),hojas=emptyList())
        ejecutar("Importando"){
            val nuevo=withContext(Dispatchers.IO){
                val base=if(previo==null && uris.size==1){
                    val sugerencia=runCatching{
                        ctx.contentResolver.query(uris.first(),arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),null,null,null)?.use{
                            if(it.moveToFirst())it.getString(0) else null
                        }?.substringBeforeLast('.')?.trim()
                    }.getOrNull()
                    p.copy(nombre=nombreDisponible(sugerencia.orEmpty(),lista))
                }else p
                val entrada=archivo.importar(if(accion=="Imagen")p.copy(hojas=emptyList()) else base,uris,clave,soloImagen=accion=="Imagen")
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
            orden=arrayListOf()

            panel=when(accion){"Dividir","Comprimir","Convertir","Unir PDF"->"salida";"OCR"->"OCR";"Organizar","Añadir"->"Páginas";else->""}
        }
    }
    val imagen=rememberLauncherForActivityResult(Locales()){uris->entradas=ArrayList(uris.take(1))}
    val selector=rememberLauncherForActivityResult(Locales()){archivos->
        if(accion=="Unir PDF"){
            val unidos=(orden+archivos).distinct()
            if(unidos.size>300)error="Máximo 300 archivos. Se conserva la selección anterior."
            else orden=ArrayList(unidos)
            if(orden.isEmpty())panel=""
        }else if(accion=="Dividir" && archivos.size>1)error="Elige un solo PDF para dividir."
        else if(archivos.size>300)error="Elige como máximo 300 archivos."
        else entradas=ArrayList(archivos)
    }
    LaunchedEffect(entradas,listo,estado){
        if(listo && estado.isEmpty() && entradas.isNotEmpty()){
            val lote=entradas
            entradas=arrayListOf()
            importar(lote)
        }
    }
    fun elegir(a:String){
        accion=a
        if(a=="Unir PDF")panel="union"
        try{selector.launch(when(a){
            "Unir PDF"->arrayOf("application/pdf","image/*")
            "Dividir"->arrayOf("application/pdf")
            else->arrayOf("image/*","application/pdf","text/plain",WORD)
        })}catch(e:Exception){
            if(orden.isEmpty() && panel=="union")panel=""
            error="No se pudo abrir el selector de archivos."
        }
    }
    fun uriFoto()=FileProvider.getUriForFile(ctx,ctx.packageName+".documentos",File(ctx.cacheDir,"tomas/$foto"))
    fun descartar(){
        revisar=false
        reducida=false
        if(foto.isNotEmpty())File(ctx.cacheDir,"tomas/$foto").delete()
        foto=""
    }
    var recuperando by remember{mutableStateOf(false)}
    var enCamara by rememberSaveable{mutableStateOf(false)}
    val camara=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){res->
        enCamara=false
        if(foto.isNotBlank() && res.resultCode==android.app.Activity.RESULT_OK){
            val f=File(ctx.cacheDir,"tomas/$foto")
            revisar=true
            recuperando=true
            scope.launch{
                try{reducida=recuperarToma(ctx,f,res.data)}
                catch(e:CancellationException){throw e}
                catch(e:Exception){registrarFallo("Recuperación",e)}
                finally{recuperando=false}
            }
        }else descartar()
    }
    val alternativa=rememberLauncherForActivityResult(Locales()){uris->
        sustituta=uris.firstOrNull()
    }
    LaunchedEffect(sustituta,listo,estado){
        if(listo && estado.isEmpty())sustituta?.let{uri->
            sustituta=null
            ejecutar("Leyendo imagen"){
                val destino=File(ctx.cacheDir,"tomas/"+uid()+".jpg")
                try{
                    withContext(Dispatchers.IO){
                        requireNotNull(ctx.contentResolver.openInputStream(uri)).use{entrada->
                            destino.outputStream().use{out->
                                val buf=ByteArray(65536)
                                var tam=0L
                                while(true){
                                    val n=entrada.read(buf)
                                    if(n<0)break
                                    tam+=n
                                    require(tam<=134217728){"La imagen supera 128 MiB"}
                                    out.write(buf,0,n)
                                }
                            }
                        }
                        abrirToma(destino,128).recycle()
                    }
                    descartar()
                    foto=destino.name
                    revisar=true
                }catch(e:Exception){destino.delete();throw e}
            }
        }
    }
    fun escanear(){
        if((abierto?.hojas?.size ?: 0)>=300){error="Este documento ya tiene 300 páginas.";return}
        accion="Escanear"
        runCatching{
            val dir=File(ctx.cacheDir,"tomas").apply{mkdirs()}
            foto=uid()+".jpg"
            File(dir,foto).createNewFile()
            val uri=uriFoto()
            enCamara=true
            camara.launch(Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).apply{
                putExtra(android.provider.MediaStore.EXTRA_OUTPUT,uri)
                clipData=android.content.ClipData.newRawUri("captura",uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            })
        }.onFailure{enCamara=false;descartar();error="No se pudo abrir la cámara. Puedes importar una imagen."}
    }
    val guardarComo=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){res->
        destinoPendiente=if(res.resultCode==android.app.Activity.RESULT_OK)res.data?.data else null
        if(destinoPendiente==null){
            envio=null
            if(res.resultCode==android.app.Activity.RESULT_OK)error="Android no devolvió un destino válido. Repite la exportación."
        }
    }
    LaunchedEffect(destinoPendiente,listo,estado){
        val uri=destinoPendiente
        if(listo && estado.isEmpty() && uri!=null){
            val trabajo=envio
            val proyecto=abierto
            envio=null
            destinoPendiente=null
            if(trabajo==null || proyecto==null || proyecto.id!=trabajo.id || trabajo.rango.any{it !in proyecto.hojas.indices})error="Se recuperó el proyecto. Repite la exportación."
            else ejecutar("Exportando"){
                val job=currentCoroutineContext()
                withContext(Dispatchers.IO){
                    val temporal=File.createTempFile("salida",".tmp",ctx.cacheDir)
                    try{
                        temporal.outputStream().buffered().use{out->
                            archivo.exportar(trabajo.rango.map{proyecto.hojas[it]},trabajo.s,out){n->
                                job.ensureActive()
                                scope.launch{if(job.isActive && estado.startsWith("Exportando"))estado="Exportando $n de "+trabajo.rango.size}
                            }
                        }
                        job.ensureActive()
                        require(temporal.length()>0)
                        withContext(Dispatchers.Main){estado="Guardando copia"}
                        temporal.inputStream().use{entrada->
                            val destino=try{ctx.contentResolver.openOutputStream(uri,"wt")}
                                catch(_:java.io.FileNotFoundException){ctx.contentResolver.openOutputStream(uri,"rwt")}
                            requireNotNull(destino){"El destino no permite escribir."}.use{out->
                                check(entrada.copyTo(out,65536)==temporal.length()){"La copia quedó incompleta."}
                            }
                        }
                    }finally{temporal.delete()}
                }
                if(!trabajo.s.nombreParte.startsWith("paginas_"))panel=""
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
            recuperando->Unit
            revisar->descartar()
            panel=="union"->{orden=arrayListOf();pendiente=arrayListOf();panel=""}
            panel=="clave" && accion=="Unir PDF"->panel="union"
            panel!=""->panel=""
            abierto!=null->{
                val actual=requireNotNull(abierto)
                fun cerrarProyecto(){
                    abrir(null)
                    anterior=emptyList()
                    siguiente=emptyList()
                    accion=""
                    biblioteca=true
                }
                if(actual.ultima==pag)cerrarProyecto()
                else ejecutar("Guardando"){
                    val ultimo=actual.copy(ultima=pag)
                    try{
                        withContext(Dispatchers.IO){archivo.guardar(ultimo,actual)}
                        lista=listOf(ultimo)+lista.filterNot{it.id==ultimo.id}
                    }finally{cerrarProyecto()}
                }
            }
            else->salir()
        }
    }
    androidx.activity.compose.BackHandler{volver()}
    Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding()){
        val p=abierto
        if(recuperando || (!listo && estado.isNotEmpty())){
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }else if(revisar && foto.isNotBlank()){
            key(foto){
                RevisionDeHoja(File(ctx.cacheDir,"tomas/$foto"),listo && estado.isEmpty(),reducida,{runCatching{alternativa.launch(arrayOf("image/*"))}.onFailure{error="No se pudo abrir el selector de imágenes."}},::descartar,{descartar();escanear()}){puntos,filtro,orientacion,acabado->
                    val base=p ?: Proyecto(nombre=nombreDisponible("Escaneo",lista),hojas=emptyList())
                    val toma=File(ctx.cacheDir,"tomas/$foto")
                    ejecutar("Confirmando hoja"){
                        val nuevo=withContext(Dispatchers.IO){archivo.agregarToma(base,toma,puntos,filtro,orientacion,acabado)}
                        guardar(nuevo,base.hojas.size)
                        descartar()
                    }
                }
            }
        }else if(panel=="union"){
            OrdenUnion(orden,::volver,{orden=ArrayList(it)},{elegir("Unir PDF")},{importar(orden)})
        }else if(p==null){
            Portada(lista,privado,biblioteca,{biblioteca=it},::volver,{accion="";abrir(it,it.ultima)}, {a->
                when(a){
                    "Escanear"->escanear()
                    "Crear"->{accion="Crear";pedir("Nombre del proyecto",nombreDisponible("Documento",lista)){cambiar(Proyecto(nombre=it.trim(),hojas=listOf(Hoja())),0)}}
                    else->elegir(a)
                }
            },{x,a->
                fun actualizar(v:Proyecto){ejecutar("Guardando"){
                    withContext(Dispatchers.IO){archivo.guardar(v,x)}
                    lista=listOf(v)+lista.filterNot{it.id==v.id}
                }}
                when(a){
                    "Eliminar"->pedir("Eliminar proyecto y archivos internos",x.nombre){ejecutar("Eliminando"){
                        withContext(Dispatchers.IO){archivo.borrar(x)}
                        lista=lista-x
                    }}
                    "Exportar copia"->{abrir(x,x.ultima);accion="PDF";panel="salida"}
                    "Compartir PDF"->compartir=x
                    "Renombrar"->pedir("Nombre del proyecto",x.nombre){actualizar(x.copy(nombre=it.trim()))}
                    "Carpeta"->pedir("Carpeta o asignatura",x.carpeta){actualizar(x.copy(carpeta=it.trim()))}
                    "Duplicar"->pedir("Nombre de la copia",nombreDisponible("Copia de "+x.nombre,lista)){nombre->
                        ejecutar("Duplicando proyecto"){
                            val copia=withContext(Dispatchers.IO){archivo.duplicar(x,nombre)}
                            lista=listOf(copia)+lista
                        }
                    }
                    "Quitar de favoritos","Añadir a favoritos"->actualizar(x.copy(estrella=!x.estrella))
                }
            })
        }else{
            val h=p.hojas[pag.coerceIn(0,p.hojas.lastIndex)]
            fun modificar(v:Hoja)=cambiar(p.copy(hojas=p.hojas.toMutableList().apply{set(pag,v)}),pag)
            when(panel){
                "salida"->Exportar(archivo,p,accion,::volver){s,r->
                    val ext=when(s.formato){"Dividir","Corte"->"zip";"Comprimir","PDF plano"->"pdf";"PNG","JPG","WEBP"->if(r.size>1)"zip" else s.formato.lowercase();else->s.formato.lowercase()}
                    val mime=android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
                    envio=Trabajo(p.id,s,ArrayList(r))
                    try{guardarComo.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).apply{
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type=mime
                        putExtra(Intent.EXTRA_LOCAL_ONLY,true)
                        putExtra(Intent.EXTRA_TITLE,p.nombre.replace(Regex("[^a-zA-Z0-9 áéíóúñ_-]"),"_")+(if(s.nombreParte.isBlank())"" else "_"+s.nombreParte)+"."+ext)
                    })}catch(e:Exception){envio=null;error="No se pudo abrir el selector de destino."}
                }
                "Páginas"->Organizar(archivo,p,pag,::volver,{abrir(p,it)},{actual,n->
                    ejecutar("Guardando"){guardar(actual,n);panel="Páginas"}
                },{elegir("Añadir")})
                else->Lienzo(archivo,p,pag,accion,anterior.isNotEmpty(),siguiente.isNotEmpty(),{pag=it},::volver,::modificar){a->
                    when(a){
                        "Exportar","Dividir"->{accion=if(a=="Dividir")"Dividir" else "PDF";panel="salida"}
                        "Páginas"->panel=a
                        "Filtro global"->cambiar(p.copy(hojas=p.hojas.map{it.copy(filtro=h.filtro,acabado=h.acabado)}),pag)
                        "Duplicar página"->cambiar(p.copy(hojas=p.hojas.toMutableList().apply{add(pag+1,h)}),pag+1)
                        "Nueva hoja"->cambiar(p.copy(hojas=p.hojas.toMutableList().apply{add(pag+1,Hoja())}),pag+1)
                        "Escanear"->escanear()
                        "Añadir"->elegir(a)
                        "Imagen"->{accion=a;runCatching{imagen.launch(arrayOf("image/*"))}.onFailure{error="No se pudo abrir el selector de imágenes."}}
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
                        "Libro"->{
                            val mitades=runCatching{h.dividirLibro()}.getOrNull()
                            if(mitades==null)error="Revisa el encuadre antes de dividir la hoja."
                            else cambiar(p.copy(hojas=p.hojas.take(pag)+mitades+p.hojas.drop(pag+1)),pag)
                        }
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
                                val v=h.corregir(antes,nuevo)
                                ejecutar("Verificando"){withContext(Dispatchers.IO){archivo.editar(v)}
                                    guardar(p.copy(hojas=p.hojas.toMutableList().apply{set(pag,v)}),pag)}
                            }
                        }
                        "Editar texto"->pedir("Editar texto de la página",h.capas.single().datos){valor->
                            ejecutar("Guardando"){
                                val paginas=withContext(Dispatchers.Default){hojasTexto(valor,301-p.hojas.size)}
                                val nuevas=paginas.mapIndexed{i,parte->
                                    if(i==0)h.copy(capas=listOf(h.capas.single().copy(datos=parte.capas.single().datos)),texto="",cajas=emptyList()) else parte
                                }
                                guardar(p.copy(hojas=p.hojas.take(pag)+nuevas+p.hojas.drop(pag+1)),pag)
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
            if(panel=="OCR" && nombrar!=p.id)AlertDialog(onDismissRequest=::volver,title={Text("Reconocer texto")},text={
                Column{
                    var reemplazarTexto by rememberSaveable(p.id){mutableStateOf(false)}
                    Text("Se omitirán las páginas con zonas ocultas.")
                    if(p.hojas.any{it.texto.isNotBlank()})Row(verticalAlignment=Alignment.CenterVertically){
                        Checkbox(reemplazarTexto,{reemplazarTexto=it})
                        Text("Reemplazar texto reconocido o editado")
                    }
                    listOf("spa" to "Español","eng" to "Inglés","spa+eng" to "Ambos idiomas").forEach{(lang,label)->
                    TextButton(onClick={
                        panel=""
                        ejecutar("OCR"){
                            val hojas=p.hojas.toMutableList()
                            for(i in hojas.indices){
                                estado="OCR · "+(i+1)+" de "+hojas.size
                                val texto=withContext(Dispatchers.IO){
                                    val actual=hojas[i]
                                    if(actual.capas.any{it.modo=="Ocultar"} || (!reemplazarTexto && actual.texto.isNotBlank()))actual
                                    else if(actual.directa() && archivo.extraer(actual).isNotBlank())actual
                                    else archivo.ocr(actual,lang).takeIf{it.texto.isNotBlank()} ?: actual
                                }
                                hojas[i]=texto
                            }
                            if(hojas!=p.hojas)guardar(p.copy(hojas=hojas),pag)
                            else scope.launch{aviso.showSnackbar("No se encontró texto nuevo.")}
                        }
                    }){Text(label)}
                }}
            },confirmButton={TextButton(onClick=::volver){Text("Cancelar")}})
        }
        SnackbarHost(aviso,Modifier.align(Alignment.BottomCenter))
    }
    abierto?.takeIf{it.id==nombrar && estado.isEmpty()}?.let{p->
        NombreInicial(p,accion=="Escanear",alGuardar={nombre,otra->
            ejecutar("Guardando"){
                val v=p.copy(nombre=nombreProyecto(nombre))
                if(v.nombre!=p.nombre)withContext(Dispatchers.IO){archivo.guardar(v,p)}
                abierto=v
                lista=listOf(v)+lista.filterNot{it.id==v.id}
                nombrar=""
                if(otra)escanear()
            }
        },alCerrar={nombrar=""})
    }
    compartir?.let{p->
        AlertDialog(onDismissRequest={compartir=null},title={Text("Compartir PDF")},text={
            Text("Se compartirá una copia de «${p.nombre}» sin contraseña. El proyecto editable seguirá en tu biblioteca. Se omiten los enlaces y adjuntos del PDF."+
                if(p.hojas.any{h->h.capas.any{it.modo=="Ocultar"}})" Revisa antes las zonas ocultas." else "")
        },confirmButton={TextButton(onClick={
            compartir=null
            ejecutar("Preparando PDF"){
                val job=currentCoroutineContext()
                val copia=withContext(Dispatchers.IO){
                    val dir=File(ctx.cacheDir,"copias-editor/"+uid())
                    check(dir.mkdirs())
                    try{
                        val nombre=p.nombre.replace(Regex("[^a-zA-Z0-9 áéíóúñÁÉÍÓÚÑ_-]"),"_").take(90).ifBlank{"Documento"}
                        File(dir,"$nombre.pdf").also{f->
                            f.outputStream().buffered().use{out->archivo.exportar(p.hojas,Salida(),out){job.ensureActive()}}
                        }
                    }catch(e:Exception){dir.deleteRecursively();throw e}
                }
                try{
                val uri=FileProvider.getUriForFile(ctx,ctx.packageName+".documentos",copia)
                val enviar=Intent(Intent.ACTION_SEND).apply{
                    type="application/pdf"
                    putExtra(Intent.EXTRA_STREAM,uri)
                    clipData=android.content.ClipData.newRawUri("PDF",uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                ctx.startActivity(Intent.createChooser(enviar,"Compartir copia"))
                }catch(e:Exception){
                    copia.delete()
                    copia.parentFile?.delete()
                    throw e
                }
            }
        }){Text("Compartir")}},dismissButton={TextButton(onClick={compartir=null}){Text("Cancelar")}})
    }
    if(panel=="clave")Entrada("Contraseña del PDF","",true,{panel=if(accion=="Unir PDF")"union" else "";pendiente=arrayListOf()}){panel=if(accion=="Unir PDF")"union" else "";importar(if(accion=="Unir PDF")orden else pendiente,it)}
    pregunta?.let{q->Entrada(q.titulo,q.inicial,false,{pregunta=null}){pregunta=null;q.aceptar(it)}}
    if(error!="")AlertDialog(onDismissRequest={error=""},text={Text(error)},confirmButton={TextButton(onClick={error=""}){Text("Cerrar")}})
    if(estado=="Guardando" && !progreso) {
        Box(Modifier.fillMaxSize().pointerInput(Unit){awaitPointerEventScope{while(true)awaitPointerEvent().changes.forEach{it.consume()}}})
    }
    if(estado!="" && progreso)AlertDialog(onDismissRequest={},text={Column{Text(estado);LinearProgressIndicator(Modifier.fillMaxWidth())}},
        confirmButton={if(estado.startsWith("OCR") || estado.startsWith("Exportando") || estado=="Preparando PDF")TextButton(onClick={tarea?.cancel()}){Text("Cancelar")}})
}

@Composable internal fun Entrada(titulo:String,inicial:String,clave:Boolean=false,cerrar:()->Unit,aceptar:(String)->Unit){
    var v by remember(titulo,inicial){mutableStateOf(inicial)}
    val borrar=titulo.startsWith("Eliminar proyecto")
    val nombre=titulo.startsWith("Nombre ")
    val valido=when{
        borrar || titulo.startsWith("Carpeta")->true
        nombre->runCatching{nombreProyecto(v)}.isSuccess
        else->v.isNotBlank()
    }
    AlertDialog(onDismissRequest=cerrar,title={Text(titulo)},text={
        if(borrar)Text("Se eliminará «$inicial» de la biblioteca. Esta acción no se puede deshacer. Las copias exportadas se conservan.")
        else OutlinedTextField(v,{if(!nombre || it.length<=96)v=it},Modifier.fillMaxWidth(),singleLine=nombre,maxLines=if(nombre)1 else 8,visualTransformation=if(clave)PasswordVisualTransformation() else VisualTransformation.None)
    },confirmButton={TextButton(onClick={aceptar(if(nombre)nombreProyecto(v) else v)},enabled=valido){Text(if(borrar)"Eliminar" else "Aceptar")}},
        dismissButton={TextButton(onClick=cerrar){Text("Cancelar")}})
}

class ProveedorTomas : androidx.core.content.FileProvider()
