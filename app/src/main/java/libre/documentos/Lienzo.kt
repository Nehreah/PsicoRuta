package libre.documentos

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import android.graphics.Bitmap
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import kotlin.math.*

@Composable
internal fun Lienzo(archivo:Archivo,p:Proyecto,n:Int,inicial:String,puedeDeshacer:Boolean,puedeRehacer:Boolean,ir:(Int)->Unit,volver:()->Unit,modificar:(Hoja)->Unit,hacer:(String)->Unit){
    val h=p.hojas[n]
    var ajustes by androidx.compose.runtime.saveable.rememberSaveable(n,h){mutableIntStateOf(-1)}
    var modo by remember(n,h){mutableStateOf("")}
    var ventana by remember(p.id){mutableStateOf(if(inicial=="Anotar")"Anotar" else "Editar")}
    var seleccion by remember(n){mutableIntStateOf(h.capas.lastIndex)}
    val indice=seleccion.coerceIn(0,max(0,h.capas.lastIndex))
    val capa=h.capas.getOrNull(indice)
    fun reemplazar(l:Capa){ modificar(h.actualizar(indice,l)) }
    var color by remember{mutableIntStateOf(0)}
    var aviso by remember{mutableStateOf("")}
    var texto by remember(n,h){mutableStateOf("")}
    var tam by remember{mutableIntStateOf(18)}
    var puntos by remember(n,h){mutableStateOf(emptyList<Float>())}
    var esquinas by remember(n,h){mutableStateOf(marco)}
    var zoom by remember(n){mutableFloatStateOf(1f)}
    val scope=rememberCoroutineScope()
    val recorte=modo=="Recortar"
    androidx.activity.compose.BackHandler(enabled=modo.isNotEmpty()){modo="";puntos=emptyList()}
    val vista=if(recorte)h.copy(giro=0,esquinas=emptyList(),capas=emptyList(),filtro="Original",acabado=Acabado()) else h
    var b by remember(vista){mutableStateOf<Bitmap?>(null)}
    var fallo by remember(vista){mutableStateOf(false)}
    LaunchedEffect(vista){
        try{b=withContext(Dispatchers.IO){archivo.imagen(vista)}}
        catch(e:CancellationException){throw e}
        catch(_:Exception){fallo=true}
    }
    fun agregar(a:List<Float>){
        if(modo=="Ocultar" && (a.size<4 || abs(a[0]-a[2])<.003f || abs(a[1]-a[3])<.003f)){
            aviso="Marca un área más amplia.";return
        }
        seleccion=h.capas.size
        val ocultar=modo=="Ocultar"
        modificar(h.copy(capas=h.capas+Capa(modo,texto,a,tam,color),
            texto=if(ocultar)"" else h.texto,cajas=if(ocultar)emptyList() else h.cajas))
    }
    fun accion(a:String){
        when(a){
            "Texto","Marca"->modo="Escribir $a"
            "Tinta","Firma","Subrayar","Resaltar","Ocultar","Línea","Flecha","Rectángulo","Óvalo"->{modo=a;puntos=emptyList()}
            "Ajustes"->ajustes=if(h.filtro in perfiles)1 else 0
            "Contorno"->ajustes=2
            in perfiles->modificar(h.aplicarFiltro(a))
            "Girar"->if(h.capas.isEmpty())modificar(h.copy(giro=(h.giro+90)%360,cajas=emptyList(),acabado=h.acabado.girado())) else modo="Aviso"
            "Recortar"->if(h.capas.isEmpty()){zoom=1f;esquinas=h.esquinas.ifEmpty{marco};modo=a}else modo="Aviso"
            "Original","Automático","Texto nítido","Grises","Documento","Sombras","Aclarar","Oscurecer","Contraste"->modificar(h.aplicarFiltro(a))
            "Aplicar a todas"->modo="Confirmar filtro"
            "Fecha"->{texto=java.text.SimpleDateFormat("dd/MM/yyyy",java.util.Locale.ROOT).format(java.util.Date());modo="Texto"}
            "Restaurar"->modo="Restaurar"
            "Editar capa"->modo="Cambiar texto"
            "Quitar capa"->if(capa!=null){
                modificar(h.copy(capas=h.capas.toMutableList().apply{removeAt(indice)}))
            }
            "Mover capa"->modo=a
            "Duplicar"->if(capa!=null){
                seleccion=h.capas.size
                modificar(h.copy(capas=h.capas+capa.mover(capa.puntos[0]+.035f,capa.puntos[1]+.035f)))
            }
            "Al frente","Al fondo"->if(capa!=null){
                val nuevo=if(a=="Al frente")h.capas.lastIndex else 0
                seleccion=nuevo
                modificar(h.ordenarCapa(indice,nuevo))
            }
            "Negrita"->if(capa!=null)reemplazar(capa.copy(negrita=!capa.negrita))
            "Cursiva"->if(capa!=null)reemplazar(capa.copy(cursiva=!capa.cursiva))
            "Menor","Mayor"->if(capa!=null)reemplazar(capa.copy(tam=(capa.tam+if(a=="Menor")-3 else 3).coerceIn(6,100)))
            "Libro"->{
                if(h.capas.isEmpty()){
                    hacer("Libro")
                }else modo="Aviso"
            }
            "Zoom"->zoom=if(zoom>=2f)1f else zoom+.5f
            else->hacer(a)
        }
    }
    Column(Modifier.fillMaxSize()){
        Cabecera(p.nombre,volver){
            IconButton(onClick={hacer("Escanear")},enabled=modo.isEmpty() && p.hojas.size<300,
                modifier=Modifier.semantics{contentDescription="Escanear otra hoja en este proyecto"}){Dibujo("Escanear")}
            Button(onClick={hacer("Exportar")},enabled=modo.isEmpty()){Text("Exportar")}}
        Row(Modifier.fillMaxWidth().padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
            IconButton(onClick={hacer("Deshacer")},enabled=puedeDeshacer){Dibujo("Deshacer")}
            IconButton(onClick={ir(n-1)},enabled=n>0){Dibujo("Anterior")}
            TextButton(onClick={hacer("Páginas")}){Text("${n+1} / ${p.hojas.size}")}
            IconButton(onClick={ir(n+1)},enabled=n<p.hojas.lastIndex){Dibujo("Siguiente")}
            IconButton(onClick={hacer("Rehacer")},enabled=puedeRehacer){Dibujo("Rehacer")}
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(10.dp),contentAlignment=Alignment.Center){
            val img=b
            if(img==null){
                if(fallo)Text("No se pudo mostrar esta página.")else CircularProgressIndicator()
            }else{
                val ratio=img.width.toFloat()/img.height
                val ancho=minOf(maxWidth,maxHeight*ratio)*zoom
                Box(Modifier.horizontalScroll(rememberScrollState(),enabled=modo.isEmpty()).verticalScroll(rememberScrollState(),enabled=modo.isEmpty())){
                    Box(Modifier.requiredSize(ancho,ancho/ratio)){
                        Image(img.asImageBitmap(),"Página ${n+1}",Modifier.fillMaxSize())
                        Canvas(Modifier.fillMaxSize().pointerInput(modo,zoom,esquinas,h,indice,color,texto){
                            if(modo in listOf("Texto","Marca","Mover capa"))detectTapGestures{pos->
                                val x=(pos.x/size.width).coerceIn(0f,1f)
                                val y=(pos.y/size.height).coerceIn(0f,1f)
                                if(modo=="Mover capa"){
                                    capa?.let{reemplazar(it.mover(x,y))}
                                }else agregar(listOf(x,y))
                            }
                        }.pointerInput(modo,zoom,img,color){
                            var k=0
                            if(recorte || modo in listOf("Tinta","Firma","Resaltar","Ocultar","Subrayar","Línea","Flecha","Rectángulo","Óvalo")){
                                detectDragGestures(onDragStart={pos->
                                    val x=(pos.x/size.width).coerceIn(0f,1f)
                                    val y=(pos.y/size.height).coerceIn(0f,1f)
                                    if(recorte)k=(0..3).minBy{hypot(esquinas[2*it]-x,esquinas[2*it+1]-y)}
                                    else puntos=listOf(x,y)
                                },onDragCancel={puntos=emptyList()},onDragEnd={
                                    if(!recorte && puntos.size>=4)agregar(puntos)
                                    puntos=emptyList()
                                }){change,_->
                                    change.consume()
                                    val x=(change.position.x/size.width).coerceIn(0f,1f)
                                    val y=(change.position.y/size.height).coerceIn(0f,1f)
                                    if(recorte)esquinas=esquinas.toMutableList().apply{set(2*k,x);set(2*k+1,y)}
                                    else if(modo=="Tinta" || modo=="Firma"){
                                        if(puntos.size>=2 && (abs(puntos[puntos.size-2]-x)*size.width>=1f ||
                                            abs(puntos.last()-y)*size.height>=1f))puntos=puntos+listOf(x,y)
                                    }else if(puntos.size>=2)puntos=puntos.take(2)+listOf(x,y)
                                }
                            }
                        }){
                            val a=if(recorte)esquinas else puntos
                            fun pos(i:Int)=Offset(a[i]*size.width,a[i+1]*size.height)
                            if(recorte)for(i in 0..3){
                                drawLine(Color(0xff008577),pos(i*2),pos((i+1)%4*2),5f)
                                drawCircle(Color(0xff008577),15f,pos(i*2))
                            }else if(a.size==4 && modo in listOf("Resaltar","Ocultar","Rectángulo","Óvalo")){
                                val inicio=Offset(min(pos(0).x,pos(2).x),min(pos(0).y,pos(2).y))
                                val area=androidx.compose.ui.geometry.Size(abs(pos(0).x-pos(2).x),abs(pos(0).y-pos(2).y))
                                val borde=androidx.compose.ui.graphics.drawscope.Stroke(width=3f)
                                val tono=if(color==0)Color.DarkGray else Color(color)
                                when(modo){
                                    "Óvalo"->drawOval(tono,inicio,area,style=borde)
                                    "Rectángulo"->drawRect(tono,inicio,area,style=borde)
                                    "Ocultar"->drawRect(Color.Black,inicio,area)
                                    else->drawRect(if(color==0)Color(0x70ffcd00)else tono.copy(alpha=.45f),inicio,area)
                                }
                            }else for(i in 2 until a.size step 2)drawLine(if(color==0)Color.DarkGray else Color(color),pos(i-2),pos(i),4f)
                        }
                    }
                }
            }
        }
        if(aviso!="")AlertDialog(onDismissRequest={aviso=""},text={Text(aviso)},confirmButton={TextButton(onClick={aviso=""}){Text("Entendido")}})
        if(recorte)Fila(listOf("Aplicar","Detectar","Restablecer","Cancelar")){a->
            when(a){
                "Aplicar"->if(marcoValido(esquinas)){modo="";modificar(h.recortar(esquinas))}else aviso="Separa las esquinas y evita que se crucen."
                "Detectar"->b?.let{foto->scope.launch{
                    val previas=esquinas
                    val marcoNuevo=try{withContext(Dispatchers.Default){detectarFoto(foto)}}
                        catch(e:CancellationException){throw e}
                        catch(_:Exception){null}
                    if(b===foto && modo=="Recortar" && previas===esquinas){
                        if(marcoNuevo!=null)esquinas=marcoNuevo else aviso="Bordes inciertos. Ajusta las esquinas a mano."
                    }
                }}
                "Restablecer"->esquinas=marco
                else->modo=""
            }
        }else if(modo!=""){
            Row(verticalAlignment=Alignment.CenterVertically){
                Text(if(modo=="Aviso")"Quita las capas antes de cambiar la geometría." else "$modo · toca o arrastra en la hoja",Modifier.weight(1f).padding(12.dp))
                TextButton(onClick={modo=""}){Text("Cancelar")}
            }
        }else{
            val opciones=when(ventana){
                "Editar"->(if(h.textoBase!=null && h.capas.size==1 && h.capas.first().modo=="Texto")listOf("Editar texto") else emptyList())+listOf("Texto","Imagen","Fecha","Girar","Recortar","Contorno","Zoom","Corregir PDF","Formulario","Libro","Dos caras","Restaurar")
                "Anotar"->listOf("Tinta","Firma","Resaltar","Subrayar","Flecha","Rectángulo","Óvalo","Línea","Marca","Ocultar")
                "Filtros"->listOf("Ajustes","Aplicar a todas")+perfiles+listOf("Original","Automático","Texto nítido","Grises","Documento","Sombras","Contraste","Aclarar","Oscurecer")
                "Capas"->if(capa==null)emptyList() else buildList{
                    add("Mover capa")
                    if(capa.modo in listOf("Texto","Marca"))addAll(listOf("Editar capa","Negrita","Cursiva"))
                    if(capa.modo !in listOf("Resaltar","Ocultar"))addAll(listOf("Menor","Mayor"))
                    add("Duplicar")
                    if(capa.modo!="Ocultar")addAll(listOf("Al frente","Al fondo"))
                    add("Quitar capa")
                }
                else->listOf("Páginas","Dividir","Nueva hoja","Duplicar página","Añadir","Escanear","OCR","Texto extraído","Nombre","Carpeta","Favorito")
            }
            if(ventana=="Capas"){
                if(capa==null)Text("Añade texto, imágenes o anotaciones para crear capas.",Modifier.padding(12.dp))
                else Row(verticalAlignment=Alignment.CenterVertically){
                    IconButton(onClick={seleccion=indice-1},enabled=indice>0){Dibujo("Anterior")}
                    Text("${indice+1}/${h.capas.size} · ${capa.modo}",Modifier.weight(1f),style=MaterialTheme.typography.labelLarge)
                    IconButton(onClick={seleccion=indice+1},enabled=indice<h.capas.lastIndex){Dibujo("Siguiente")}
                    if(capa.modo !in listOf("Ocultar","Imagen"))Tono(capa.color){reemplazar(capa.copy(color=it))}
                }
            }
            Row(verticalAlignment=Alignment.CenterVertically){
                if(ventana=="Anotar" || ventana=="Editar")Tono(color){color=it}
                Box(Modifier.weight(1f)){
                    Fila(opciones.filter{it !in listOf("Corregir PDF","Formulario") || h.tipo=="pdf"},
                        activo=if(ventana=="Filtros")h.filtro else "",accion=::accion)
                }
            }
            HorizontalDivider()
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=4.dp),horizontalArrangement=Arrangement.SpaceEvenly){
                listOf("Editar","Anotar","Capas","Filtros","Más").forEach{t->
                    val activo=t==ventana
                    Surface(onClick={ventana=t},color=if(activo)MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,shape=MaterialTheme.shapes.medium){
                        Column(Modifier.widthIn(min=60.dp).heightIn(min=60.dp).padding(6.dp),horizontalAlignment=Alignment.CenterHorizontally){
                            Dibujo(t)
                            Text(t,style=MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
    if(ajustes>=0)PanelAcabado(h.filtro,h.acabado,inicio=ajustes,
        leer={archivo.imagen(h.copy(filtro="Original",capas=emptyList(),acabado=Acabado()),1050)},
        capas={bmp->archivo.dibujarCapas(bmp,h,1050)},
        cerrar={ajustes=-1},aplicar={f,a->ajustes=-1;modificar(h.copy(filtro=f,acabado=a))})
    if(modo=="Confirmar filtro" || modo=="Restaurar"){
        val global=modo=="Confirmar filtro"
        AlertDialog(onDismissRequest={modo=""},text={Text(if(global)"¿Aplicar el filtro ${h.filtro}, los ajustes y el contorno a las ${p.hojas.size} páginas?" else "¿Restaurar la hoja importada? Se quitarán las capas, ajustes y el OCR de esta hoja.")},
            confirmButton={TextButton(onClick={modo="";if(global)hacer("Filtro global")else modificar(h.textoBase?.let{hojaDeTexto(it)} ?: Hoja(h.origen,h.tipo,h.pagina,campos=h.campos))}){Text("Aplicar")}},
            dismissButton={TextButton(onClick={modo=""}){Text("Cancelar")}})
    }
    if(modo=="Cambiar texto" && capa!=null)Entrada("Editar capa",capa.datos,cerrar={modo=""}){v->
        reemplazar(capa.copy(datos=v))
        modo=""
    }
    if(modo.startsWith("Escribir"))Entrada("Texto · toca la hoja para ubicarlo","",cerrar={modo=""}){texto=it;modo=modo.substringAfter(" ")}
}

@Composable private fun Tono(actual:Int,seleccionar:(Int)->Unit){
    var abierto by remember{mutableStateOf(false)}
    Box{
        IconButton(onClick={abierto=true}){
            Box(Modifier.size(24.dp).background(if(actual==0)Color(0xff1a2740) else Color(actual),androidx.compose.foundation.shape.CircleShape)
                .border(1.dp,MaterialTheme.colorScheme.outline,androidx.compose.foundation.shape.CircleShape)
                .then(Modifier.semantics{contentDescription="Color de trazo o texto"}))
        }
        DropdownMenu(expanded=abierto,onDismissRequest={abierto=false}){
            listOf("Automático" to 0,"Negro" to -16777216,"Azul" to 0xff2159bb.toInt(),"Rojo" to 0xffb22d48.toInt(),
                "Verde" to 0xff107650.toInt(),"Violeta" to 0xff7444bd.toInt(),"Blanco" to -1).forEach{(nombre,valor)->
                DropdownMenuItem(text={Text(nombre)},onClick={abierto=false;seleccionar(valor)})
            }
        }
    }
}
