package libre.documentos

import kotlin.math.*

// Convención de orientación EXIF, aplicada después de leer el giro propio de la cámara.
internal fun puntoOrientado(x:Float,y:Float,o:Int):Pair<Float,Float> = when(o){
    2->1f-x to y
    3->1f-x to 1f-y
    4->x to 1f-y
    5->y to x
    6->1f-y to x
    7->1f-y to 1f-x
    8->y to 1f-x
    else->x to y
}
internal fun combinarOrientacion(base:Int,accion:Int):Int{
    val (x,y)=puntoOrientado(.25f,.125f,base)
    val final=puntoOrientado(x,y,accion)
    return (1..8).first{puntoOrientado(.25f,.125f,it)==final}
}
internal fun esquinaOrientada(i:Int,o:Int):Int{
    val (x,y)=puntoOrientado(if(i==1 || i==2)1f else 0f,if(i>=2)1f else 0f,o)
    return if(y==0f)x.toInt() else 3-x.toInt()
}
internal fun transformarMarco(a:List<Float>,o:Int):List<Float>{
    require(a.size==8)
    val nuevo=FloatArray(8)
    for(i in 0..3){
        val k=2*esquinaOrientada(i,o)
        val (x,y)=puntoOrientado(a[2*i],a[2*i+1],o)
        nuevo[k]=x
        nuevo[k+1]=y
    }
    return nuevo.toList()
}
internal val guiaManual=listOf(.055f,.055f,.945f,.055f,.945f,.945f,.055f,.945f)

// Segunda vía para hojas descentradas o inclinadas: medir regiones, sin exigir que crucen el centro.
internal fun buscarRegiones(g:IntArray,w:Int,h:Int):List<Float>?{
    val n=w*h
    val hist=IntArray(256)
    val suave=IntArray(n)
    for(y in 0 until h)for(x in 0 until w){
        val i=y*w+x
        val v=(g[i]*2+g[y*w+max(0,x-2)]+g[y*w+min(w-1,x+2)]+
            g[max(0,y-2)*w+x]+g[min(h-1,y+2)*w+x])/6
        suave[i]=v
        hist[v.coerceIn(0,255)]++
    }
    fun nivel(p:Int):Int{
        var total=0
        for(i in hist.indices){total+=hist[i];if(total*100>=n*p)return i}
        return 255
    }
    val alto=nivel(97)
    val bajo=nivel(3)
    if(alto-bajo<5)return null
    val umbrales=listOf((nivel(15)+nivel(88))/2,(nivel(50)+alto)/2,
        (bajo+alto)/2,alto-5,nivel(80)-7,(bajo+nivel(50))/2).distinct()
    val cola=IntArray(n)
    val visto=BooleanArray(n)
    var mejor:List<Float>?=null
    var puntuacion=0f
    fun evaluar(tam:Int,signo:Int){
        fun extremo(puntuar:(Int,Int)->Int):Int{
            var actual=Int.MIN_VALUE
            var mejorP=0
            for(j in 0 until tam){
                val i=cola[j]
                val v=puntuar(i%w,i/w)
                if(v>actual){actual=v;mejorP=i}
            }
            return mejorP
        }
        fun lejano(i:Int)=extremo{x,y->val a=x-i%w;val b=y-i/w;a*a+b*b}
        val a=lejano(cola[0])
        val c=lejano(a)
        val dx=c%w-a%w
        val dy=c/w-a/w
        val b=extremo{x,y->x*dy-y*dx}
        val d=extremo{x,y->y*dx-x*dy}
        val esquinas=listOf(a,b,c,d)
        val inicio=esquinas.indices.minBy{val i=esquinas[it];i%w+i/w}
        val puntos=(0..3).flatMap{val i=esquinas[(inicio+it)%4];listOf((i%w+.5f)/w,(i/w+.5f)/h)}
        if(!marcoValido(puntos))return
        var area=0f
        var apoyo=0
        var lados=0
        for(k in 0..3){
            val j=(k+1)%4
            val x=puntos[2*k]*w;val y=puntos[2*k+1]*h
            val u=puntos[2*j]*w-x;val v=puntos[2*j+1]*h-y
            val l=hypot(u,v)
            if(l<min(w,h)*.16f)return
            area+=x*v-y*u
            var buenos=0
            var visibles=0
            for(t in 2..30){
                val px=x+u*t/32
                val py=y+v*t/32
                val ox=px+v*4/l;val oy=py-u*4/l
                if(ox<0 || oy<0 || ox>=w || oy>=h)continue
                visibles++
                fun valor(x0:Float,y0:Float)=suave[y0.toInt().coerceIn(0,h-1)*w+x0.toInt().coerceIn(0,w-1)]
                if((valor(px-v*4/l,py+u*4/l)-valor(ox,oy))*signo>=4)buenos++
            }
            if(visibles>=12){
                if(buenos*100<visibles*53)return
                lados++
                apoyo+=buenos*100/visibles
            }
        }
        area/=2*n
        if(lados<3 || area !in .085f.. .985f || tam/(n*area) !in .49f..1.16f)return
        val nota=area*(apoyo/lados+8*lados)
        if(nota<=puntuacion)return
        puntuacion=nota
        val cx=puntos.indices.filter{it%2==0}.sumOf{puntos[it].toDouble()}.toFloat()/4
        val cy=puntos.indices.filter{it%2==1}.sumOf{puntos[it].toDouble()}.toFloat()/4
        mejor=puntos.mapIndexed{i,q->(q+.022f*(q-if(i%2==0)cx else cy)).coerceIn(0f,1f)}
    }
    for(limite in umbrales)for(signo in listOf(1,-1)){
        for(i in 0 until n)visto[i]=(suave[i]-limite)*signo<=0
        for(i in 0 until n){
            if(visto[i])continue
            var fin=0
            var pos=0
            fun tomar(j:Int){if(!visto[j]){visto[j]=true;cola[fin++]=j}}
            tomar(i)
            while(pos<fin){
                val j=cola[pos++]
                if(j>=w)tomar(j-w)
                if(j<n-w)tomar(j+w)
                if(j%w!=0)tomar(j-1)
                if(j%w<w-1)tomar(j+1)
            }
            if(fin in n/15..n*98/100)evaluar(fin,signo)
        }
        if(puntuacion>85)break
    }
    return mejor?.takeIf(::marcoValido)
}

// Fondo local, contraste de tinta y enfoque limitado. Cinco filas mantienen el coste de memoria proporcional al ancho.
internal fun realzarTexto(w:Int,h:Int,leer:(Int,IntArray)->Unit,guardar:(Int,IntArray)->Unit){
    val luz=Luz(w,h,leer)
    val filas=Array(5){IntArray(w)}
    val tonos=Array(5){IntArray(w)}
    val suma=IntArray(w)
    val salida=IntArray(w)
    var hasta=-1
    for(y in 0 until h){
        while(hasta<min(h-1,y+2)){
            val k=(++hasta)%5
            leer(hasta,filas[k])
            val grises=tonos[k]
            for(x in 0 until w){
                suma[x]-=grises[x]
                grises[x]=luminancia(filas[k][x])
                suma[x]+=grises[x]
            }
        }
        // Al llegar al pie ya no entran filas nuevas: retirar las que quedan fuera de la ventana.
        if(y+2>=h && y>=3){
            val vieja=tonos[(y-3)%5]
            for(x in 0 until w)suma[x]-=vieja[x]
        }
        val alto=min(h-1,y+2)-max(0,y-2)+1
        var total=suma[0]+if(w>1)suma[1] else 0
        for(x in 0 until w){
            if(x+2<w)total+=suma[x+2]
            if(x>=3)total-=suma[x-3]
            val media=total/(alto*(min(w-1,x+2)-max(0,x-2)+1))
            val c=filas[y%5][x]
            val gris=tonos[y%5][x]
            val ref=luz.referencia(x,y)
            val tinta=((ref-gris-3)*365/ref).coerceAtLeast(0)
            val enfoque=((media-gris-3)*3/4).coerceIn(0,32)
            val valor=(249-tinta-enfoque).coerceIn(0,255)
            fun canal(v:Int)=(valor+v-gris).coerceIn(0,255)
            salida[x]=(c and -16777216) or (canal(c ushr 16 and 255) shl 16) or
                (canal(c ushr 8 and 255) shl 8) or canal(c and 255)
        }
        guardar(y,salida)
    }
}
