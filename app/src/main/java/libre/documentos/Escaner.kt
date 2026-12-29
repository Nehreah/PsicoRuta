package libre.documentos

import kotlin.math.*

/** Analiza una miniatura de luminancia. Cada lado necesita apoyo a lo largo de su segmento. */
internal object Escaner {
    private data class Recta(val m:Float,val b:Float)
    private fun borde(g:IntArray,w:Int,h:Int,vertical:Boolean,final:Boolean,signo:Int):Recta?{
        val ancho=if(vertical)w else h
        val alto=if(vertical)h else w
        val paso=if(vertical)1 else w
        val inicio=if(final)ancho/2 else 4
        val fin=if(final)ancho-5 else ancho/2
        val votos=IntArray(ancho*61)
        val centro=alto/2
        // Acotar a tres candidatos externos por línea reduce el peso de las letras.
        for(v in 3 until alto-3){
            val base=if(vertical)v*w else v
            var cantidad=0
            var anterior=-10
            for(k in inicio..fin){
                val u=if(final)fin+inicio-k else k
                val pos=base+u*paso
                val delta=signo*(g[pos+2*paso]+g[pos+paso]-g[pos-paso]-g[pos-2*paso])
                if(delta<21 || abs(u-anterior)<5)continue
                val peso=min(23,delta/2)/(cantidad+1)
                for(j in -30..30){
                    val corte=u-(j*(v-centro)/40f).roundToInt()
                    if(corte !in inicio..fin)continue
                    val ix=(j+30)*ancho+corte
                    votos[ix]+=peso*2
                    votos[ix-1]+=peso
                    votos[ix+1]+=peso
                }
                anterior=u
                if(++cantidad==3)break
            }
        }
        var pico=0
        for(i in votos.indices)if(votos[i]>votos[pico])pico=i
        if(votos[pico]<alto*5)return null
        val m=(pico/ancho-30)/40f
        var recta=Recta(m,pico%ancho-m*centro)
        // Refinamiento subangular por mínimos cuadrados cerca de la recta dominante.
        repeat(2){
            var n=0.0;var x=0.0;var y=0.0;var xx=0.0;var xy=0.0
            for(v in 3 until alto-3){
                val estimada=(recta.m*v+recta.b).roundToInt()
                val base=if(vertical)v*w else v
                var mejor=15
                var u0=0
                for(u in max(3,estimada-4)..min(ancho-4,estimada+4)){
                    val p=base+u*paso
                    val d=(g[p+paso]+g[p+2*paso]-g[p-paso]-g[p-2*paso])*signo
                    if(d>mejor){mejor=d;u0=u}
                }
                if(u0!=0){
                    val peso=min(mejor,100).toDouble()
                    n+=peso;x+=v*peso;y+=u0*peso;xx+=v*v*peso;xy+=v*u0*peso
                }
            }
            if(n*xx-x*x<1.0)return null
            val pendiente=(n*xy-x*y)/(n*xx-x*x)
            recta=Recta(pendiente.toFloat(),((y-pendiente*x)/n).toFloat())
        }
        return recta
    }
    fun detectar(gris:IntArray,w:Int,h:Int):List<Float>?{
        if(w !in 64..512 || h !in 64..512 || gris.size!=w*h)return null
        val g=gris.copyOf()
        for(y in 1 until h-1)for(x in 1 until w-1){
            val i=y*w+x
            g[i]=(gris[i]*4+gris[i-1]+gris[i+1]+gris[i-w]+gris[i+w])/8
        }
        fun intento(signo:Int):List<Float>?{
            val iz=borde(g,w,h,true,false,signo) ?:return null
            val de=borde(g,w,h,true,true,-signo) ?:return null
            val ar=borde(g,w,h,false,false,signo) ?:return null
            val ab=borde(g,w,h,false,true,-signo) ?:return null
            val puntos=mutableListOf<Float>()
            for((a,b) in listOf(iz to ar,de to ar,de to ab,iz to ab)){
                val x=(a.b+a.m*b.b)/(1-a.m*b.m)
                val y=b.m*x+b.b
                if(!x.isFinite() || !y.isFinite() || x<3 || y<3 || x>w-4 || y>h-4)return null
                puntos.add(x/w);puntos.add(y/h)
            }
            if(!marcoValido(puntos))return null
            var area=0f
            for(i in 0..3){
                val j=(i+1)%4
                val x=puntos[2*i];val y=puntos[2*i+1]
                val dx=puntos[2*j]-x;val dy=puntos[2*j+1]-y
                area+=x*dy-y*dx
                val len=hypot(dx*w,dy*h)
                if(len<min(w,h)*.25f)return null
                val nx=-dy*h/len;val ny=dx*w/len
                var soporte=0
                for(k in 1..40){
                    val px=(x+dx*k/41)*w
                    val py=(y+dy*k/41)*h
                    fun muestra(d:Int):Int{
                        val u=(px+d*nx).roundToInt().coerceIn(0,w-1)
                        val v=(py+d*ny).roundToInt().coerceIn(0,h-1)
                        return g[v*w+u]
                    }
                    if((muestra(3)-muestra(-3))*signo>=10)soporte++
                }
                if(soporte<29)return null
            }
            if(area !in .36f..1.94f)return null
            // Margen de seguridad para no cortar el borde del papel.
            val cx=puntos.filterIndexed{i,_->i%2==0}.average().toFloat()
            val cy=puntos.filterIndexed{i,_->i%2==1}.average().toFloat()
            return puntos.mapIndexed{i,v->(v+.016f*(v-if(i%2==0)cx else cy)).coerceIn(0f,1f)}
        }
        return intento(1) ?: intento(-1) ?: buscarRegiones(g,w,h)
    }
}

internal fun luminancia(c:Int)=((c ushr 16 and 255)*77+(c ushr 8 and 255)*150+(c and 255)*29) ushr 8

/** Estima el papel con el percentil 86 de cada zona y suaviza la transición entre zonas. */
internal class Luz(private val w:Int,private val h:Int,leer:(Int,IntArray)->Unit){
    private val columnas=min(16,max(1,w/24))
    private val filas=min(16,max(1,h/24))
    private val fondo=IntArray(columnas*filas)
    init{
        val fila=IntArray(w)
        val hist=Array(fondo.size){IntArray(256)}
        val paso=max(1,min(w,h)/320)
        for(y in 0 until h step paso){
            leer(y,fila)
            for(x in 0 until w step paso)hist[(y*filas/h)*columnas+x*columnas/w][luminancia(fila[x])]++
        }
        hist.forEachIndexed{i,a->
            val limite=max(1,a.sum()*86/100)
            var n=0
            for(j in a.indices){n+=a[j];if(n>=limite){fondo[i]=j.coerceAtLeast(95);break}}
        }
    }
    fun referencia(x:Int,y:Int):Int{
        val u=((x+.5f)*columnas/w-.5f).coerceIn(0f,columnas-1f)
        val v=((y+.5f)*filas/h-.5f).coerceIn(0f,filas-1f)
        val a=u.toInt();val b=v.toInt()
        fun linea(j:Int):Float{
            val k=j*columnas
            val iz=fondo[k+a]
            return iz+(fondo[k+min(columnas-1,a+1)]-iz)*(u-a)
        }
        val arriba=linea(b)
        return (arriba+(linea(min(filas-1,b+1))-arriba)*(v-b)).roundToInt()
    }
    fun mejorar(c:Int,ref:Int):Int{
        val brillo=luminancia(c)
        val valor=(246-(ref-brillo)*300/ref).coerceIn(0,255)
        fun canal(n:Int)=(valor+n-brillo).coerceIn(0,255)
        return (c and -16777216) or (canal(c ushr 16 and 255) shl 16) or
            (canal(c ushr 8 and 255) shl 8) or canal(c and 255)
    }
}
