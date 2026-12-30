package libre.documentos

import kotlin.math.*

internal fun marcoValido(a:List<Float>):Boolean {
    if(a.size!=8 || a.any{it !in 0f..1f})return false
    fun x(i:Int)=a[2*(i%4)]
    fun y(i:Int)=a[2*(i%4)+1]
    return (0..3).all { i->
        (x(i+1)-x(i))*(y(i+2)-y(i))-(y(i+1)-y(i))*(x(i+2)-x(i))>.003f
    }
}

internal fun Capa.mover(x:Float,y:Float):Capa {
    // Limitar la traslación completa evita deformar trazos en los bordes.
    val pares=puntos.chunked(2)
    val dx=(x-puntos.first()).coerceIn(-pares.minOf{it[0]},1f-pares.maxOf{it[0]})
    val dy=(y-puntos[1]).coerceIn(-pares.minOf{it[1]},1f-pares.maxOf{it[1]})
    return copy(puntos=puntos.mapIndexed{i,v->(v+if(i%2==0)dx else dy).coerceIn(0f,1f)})
}

internal fun Hoja.actualizar(i:Int,l:Capa):Hoja =
    copy(capas=capas.toMutableList().apply{set(i,l)})

internal fun Hoja.ordenarCapa(i:Int,destino:Int):Hoja {
    require(i in capas.indices && destino in capas.indices)
    return copy(capas=capas.toMutableList().apply{add(destino,removeAt(i))})
}

internal fun Hoja.aplicarFiltro(nombre:String)=copy(filtro=nombre,acabado=if(nombre in perfiles)acabado.perfil(nombre) else acabado)
internal fun Hoja.recortar(a:List<Float>):Hoja{
    require(marcoValido(a)){"Las esquinas se cruzan o el área es demasiado pequeña"}
    return copy(esquinas=if(a==marco)emptyList() else a,texto="",cajas=emptyList())
}
internal fun Hoja.conTextoNuevo(v:String)=copy(texto=v,cajas=if(v==texto)cajas else emptyList())
internal fun validarCantidad(n:Int)=require(n in 1..300){"Se admiten entre 1 y 300 páginas"}

// Dividir el encuadre original en el eje que corresponde a la vista girada.
internal fun Hoja.dividirLibro():List<Hoja>{
    require(capas.isEmpty())
    val borde=esquinas.ifEmpty{listOf(0f,0f,1f,0f,1f,1f,0f,1f)}
    require(marcoValido(borde))
    val (a,b,c,d)=borde.chunked(2)
    fun medio(u:List<Float>,v:List<Float>)=List(2){(u[it]+v[it])/2f}
    val par=if(giro%180==0){
        val superior=medio(a,b)
        val inferior=medio(d,c)
        listOf(a+superior+inferior+d,superior+b+c+inferior)
    }else{
        val izquierdo=medio(a,d)
        val derecho=medio(b,c)
        listOf(a+b+derecho+izquierdo,izquierdo+derecho+c+d)
    }
    return (if(giro==90 || giro==180)par.reversed() else par).map{recortar(it)}
}
