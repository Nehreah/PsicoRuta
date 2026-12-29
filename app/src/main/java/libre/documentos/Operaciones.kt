package libre.documentos

internal fun muestra(ancho:Int,alto:Int,lado:Int):Int{
    require(ancho in 1..100000 && alto in 1..100000 && lado>0){"Dimensiones no compatibles"}
    var divisor=1
    while(maxOf(ancho,alto)/divisor>lado*1.35f)divisor*=2
    return divisor
}

internal fun cortar(total:Int,desde:Int):List<IntRange>{
    require(desde in 2..total){"El corte debe estar entre 2 y $total"}
    return listOf(0 until desde-1,desde-1 until total)
}
internal fun seleccionPaginas(rango:String,total:Int):List<Int> =
    if(rango.isBlank())emptyList() else indices(rango,total).distinct()

internal fun <T> List<T>.moverArchivo(origen:Int,destino:Int):List<T>{
    require(origen in indices && destino in indices)
    return toMutableList().apply{add(destino,removeAt(origen))}
}
internal fun etiquetaParte(r:IntRange)="paginas_${r.first+1}-${r.last+1}"

internal fun nombreExtraido(posicion:Int,pagina:Int):String =
    (posicion+1).toString().padStart(3,'0')+"_pagina_"+(pagina+1).toString().padStart(3,'0')+".pdf"
