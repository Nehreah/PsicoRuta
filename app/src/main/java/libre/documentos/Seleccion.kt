package libre.documentos

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable internal fun OrdenUnion(
    uris:List<Uri>, volver:()->Unit, cambiar:(List<Uri>)->Unit, agregar:()->Unit, unir:()->Unit
){
    val ctx=LocalContext.current
    Column(Modifier.fillMaxSize()){
        Cabecera("Unir PDF e imágenes",volver)
        Text("Los archivos se unirán de arriba hacia abajo. Cada PDF conserva el orden interno de sus páginas.",
            Modifier.padding(horizontal=16.dp,vertical=8.dp),style=MaterialTheme.typography.bodyMedium)
        OutlinedButton(onClick=agregar,modifier=Modifier.padding(horizontal=16.dp)){Text("+ Añadir archivos")}
        LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(12.dp)){
            itemsIndexed(uris,key={_,u->u.toString()}){i,uri->
                val nombre by produceState("Archivo ${i+1}",uri){
                    value=withContext(Dispatchers.IO){
                        runCatching{
                            ctx.contentResolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use{
                                if(it.moveToFirst())it.getString(0) else null
                            }
                        }.getOrNull() ?: "Archivo ${i+1}"
                    }
                }
                Row(Modifier.fillMaxWidth().padding(vertical=8.dp),verticalAlignment=Alignment.CenterVertically){
                    Text("${i+1}.  ",style=MaterialTheme.typography.titleMedium,color=MaterialTheme.colorScheme.primary)
                    Text(nombre,Modifier.weight(1f),maxLines=3,overflow=TextOverflow.Ellipsis)
                    listOf("↑","↓","×").forEachIndexed{j,label->
                        IconButton(modifier=Modifier.semantics{contentDescription=listOf("Subir","Bajar","Quitar")[j]+" "+nombre},
                            enabled=when(j){0->i>0;1->i<uris.lastIndex;else->true},
                            onClick={cambiar(when(j){
                                0->uris.moverArchivo(i,i-1)
                                1->uris.moverArchivo(i,i+1)
                                else->uris.filterIndexed{k,_->k!=i}
                            })}){Text(label)}
                    }
                }
                HorizontalDivider()
            }
        }
        Button(onClick=unir,enabled=uris.size>=2,modifier=Modifier.fillMaxWidth().padding(16.dp)){
            Text(if(uris.size<2)"Añade al menos dos archivos" else "Unir ${uris.size} archivos")
        }
    }
}

@Composable internal fun Division(archivo:Archivo,p:Proyecto,volver:()->Unit,enviar:(Salida,List<Int>)->Unit){
    val n=p.hojas.size
    var modo by rememberSaveable(p.id){mutableIntStateOf(0)}
    var entrada by rememberSaveable(p.id){mutableStateOf("")}
    var inicio by rememberSaveable(p.id){mutableStateOf(if(n>=4)"4" else "2")}
    val lista=remember(entrada,n){runCatching{seleccionPaginas(entrada,n)}.getOrNull()}
    var revisar by rememberSaveable(p.id){mutableStateOf(false)}
    var separados by rememberSaveable(p.id){mutableStateOf(false)}
    fun actualizar(paginas:List<Int>){
        entrada=paginas.joinToString(", "){(it+1).toString()}
        if(paginas.isEmpty())revisar=false
    }
    if(revisar && !lista.isNullOrEmpty()){
        BackHandler{revisar=false}
        Column(Modifier.fillMaxSize()){
            Cabecera("Orden de extracción",{revisar=false})
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                FilterChip(!separados,{separados=false},{Text("Un solo PDF")})
                FilterChip(separados,{separados=true},{Text("PDF separados")})
            }
            Text(if(separados)"Un PDF por página en un ZIP, numerados en este orden." else "Las páginas se guardarán de arriba hacia abajo.",
                Modifier.padding(horizontal=16.dp,vertical=6.dp),style=MaterialTheme.typography.bodyMedium)
            Row(Modifier.horizontalScroll(rememberScrollState())){
                TextButton({revisar=false}){Text("Editar selección")}
                TextButton({actualizar(lista.reversed())},enabled=lista.size>1){Text("Invertir orden")}
            }
            LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(horizontal=12.dp)){
                itemsIndexed(lista,key={_,pagina->pagina}){pos,pagina->
                    val h=p.hojas[pagina]
                    val mini by produceState<android.graphics.Bitmap?>(null,h){
                        value=null
                        value=withContext(miniaturas){runCatching{archivo.imagen(h,144)}.getOrNull()}
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically){
                        Box(Modifier.size(40.dp,54.dp),contentAlignment=Alignment.Center){
                            mini?.let{Image(it.asImageBitmap(),null,Modifier.fillMaxSize())} ?: Text("PDF")
                        }
                        Text("${pos+1}.  Pág. ${pagina+1}",Modifier.weight(1f).padding(start=6.dp),style=MaterialTheme.typography.titleSmall)
                        listOf("↑","↓","×").forEachIndexed{j,label->
                            IconButton(modifier=Modifier.semantics{contentDescription=listOf("Subir","Bajar","Quitar")[j]+" página ${pagina+1}"},
                                enabled=when(j){0->pos>0;1->pos<lista.lastIndex;else->true},
                                onClick={actualizar(when(j){
                                    0->lista.moverArchivo(pos,pos-1)
                                    1->lista.moverArchivo(pos,pos+1)
                                    else->lista-pagina
                                })}){Text(label)}
                        }
                    }
                    HorizontalDivider()
                }
            }
            if(p.hojas.any{it.tipo=="pdf"})Text("Se omiten enlaces y adjuntos del PDF.",Modifier.padding(horizontal=16.dp),style=MaterialTheme.typography.bodySmall)
        if(p.protegido)Text("La copia se guardará sin contraseña.",Modifier.padding(horizontal=16.dp),color=MaterialTheme.colorScheme.error)
            Button(onClick={
                val salida=if(separados)Salida(formato="Dividir",paginas=lista,nombreParte="seleccion")
                    else Salida(nombreParte="seleccion")
                enviar(salida,lista)
            },modifier=Modifier.fillMaxWidth().padding(12.dp)){
                Text(if(separados)"Guardar ${lista.size} PDF en ZIP" else "Guardar en un PDF")
            }
        }
        return
    }
    val corte=inicio.trim().toIntOrNull()
    val grupos=corte?.takeIf{it in 2..n}?.let{cortar(n,it)}
    Column(Modifier.fillMaxSize()){
        Cabecera("Dividir y extraer",volver)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=12.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)){
            listOf("Extraer páginas","Dividir en dos").forEachIndexed{i,s->
                FilterChip(selected=modo==i,onClick={modo=i},label={Text(s)},enabled=i!=1 || n>1)
            }
        }
        if(modo==1){
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                Text("El segundo PDF comienza en la página indicada. El documento tiene $n páginas.")
                OutlinedTextField(inicio,{inicio=it},singleLine=true,isError=grupos==null,label={Text("Dividir a partir de la página")},modifier=Modifier.fillMaxWidth())
                if(grupos==null)Text("Elige una página entre 2 y $n.",color=MaterialTheme.colorScheme.error)
                grupos?.forEachIndexed{i,r->
                    OutlinedButton(onClick={enviar(Salida(nombreParte=etiquetaParte(r)),r.toList())},modifier=Modifier.fillMaxWidth()){
                        Text("Guardar PDF ${i+1} · págs. ${r.first+1}–${r.last+1}")
                    }
                }
            }
        }else{
            OutlinedTextField(entrada,{entrada=it},singleLine=true,isError=lista==null,
                label={Text("Orden de extracción · ej. 5, 1, 3-4")},modifier=Modifier.fillMaxWidth().padding(horizontal=12.dp))
            Row(Modifier.horizontalScroll(rememberScrollState())){
                TextButton(onClick={entrada="1-$n"}){Text("Todas")}
                TextButton(onClick={entrada=""}){Text("Ninguna")}
                Text(if(lista==null)"Corrige el rango" else "${lista.size} de $n",Modifier.align(Alignment.CenterVertically))
            }
            LazyVerticalGrid(columns=GridCells.Adaptive(100.dp),modifier=Modifier.weight(1f),contentPadding=PaddingValues(10.dp),
                verticalArrangement=Arrangement.spacedBy(8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                items(n){i->
                    val h=p.hojas[i]
                    val posicion=lista?.indexOf(i) ?: -1
                    val activa=posicion>=0
                    val mini by produceState<android.graphics.Bitmap?>(null,h){
                        value=null
                        value=withContext(miniaturas){runCatching{archivo.imagen(h,192)}.getOrNull()}
                    }
                    Surface(shape=MaterialTheme.shapes.medium,color=if(activa)MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        modifier=Modifier.toggleable(activa,enabled=lista!=null,role=Role.Checkbox){
                            val elegidas=lista.orEmpty().toMutableSet()
                            if(activa)elegidas.remove(i)else elegidas.add(i)
                            actualizar(elegidas.toList())
                        }){
                        Column(Modifier.padding(8.dp),horizontalAlignment=Alignment.CenterHorizontally){
                            Box(Modifier.height(102.dp).fillMaxWidth(),contentAlignment=Alignment.Center){
                                mini?.let{Image(it.asImageBitmap(),null,Modifier.fillMaxSize())} ?: Text("PDF")
                            }
                            Row(verticalAlignment=Alignment.CenterVertically){
                                Checkbox(activa,null,enabled=lista!=null)
                                Text("  Pág. ${i+1}",style=MaterialTheme.typography.labelLarge)
                            }
                            if(activa){
                                Text("Orden ${posicion+1}",style=MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
        if(p.hojas.any{it.tipo=="pdf"})Text("Se omiten enlaces y adjuntos del PDF.",Modifier.padding(horizontal=16.dp),style=MaterialTheme.typography.bodySmall)
        if(p.protegido)Text("La copia se guardará sin contraseña.",Modifier.padding(horizontal=16.dp),color=MaterialTheme.colorScheme.error)
        Button(modifier=Modifier.fillMaxWidth().padding(12.dp),enabled=if(modo==1)grupos!=null else !lista.isNullOrEmpty(),onClick={
            if(modo==1)enviar(Salida(formato="Corte",corte=requireNotNull(corte)),p.hojas.indices.toList())
            else revisar=true
        }){Text(if(modo==1)"Guardar ambos PDF en ZIP" else "Ordenar y elegir salida")}
    }
}
