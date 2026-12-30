package libre.documentos

import kotlin.math.*
import org.json.JSONObject
import org.json.JSONArray

internal const val INTELIGENTE="Documento inteligente"
internal val perfiles=listOf(INTELIGENTE,"Natural","Texto intensivo","Blanco y negro","Manuscrito","Credencial")
internal val formas=listOf("Rectangular","Redondeado","Automático","Personalizado")

// Radios en milésimas del lado menor, desde la esquina superior izquierda en sentido horario.
internal data class Acabado(
    val blanco:Int=95,val contraste:Int=53,val nitidez:Int=44,val color:Int=60,
    val sombras:Int=90,val reverso:Int=45,val limpieza:Int=45,
    val forma:String="Rectangular",val radios:List<Int> = List(4){55},val transparente:Boolean=false
):java.io.Serializable{
    fun perfil(modo:String):Acabado{
        val p=when(modo){
            "Natural"->Acabado(30,18,18,50,35,0,0)
            "Texto intensivo"->Acabado(100,85,63,53,95,65,50)
            "Blanco y negro"->Acabado(100,60,48,0,95,35,45)
            "Manuscrito"->Acabado(76,45,40,62,83,0,15)
            "Credencial"->Acabado(15,19,29,53,16,0,0)
            else->Acabado()
        }
        return p.copy(forma=forma,radios=radios,transparente=transparente)
    }
    fun json()=JSONObject().put("valores",JSONArray(listOf(blanco,contraste,nitidez,color,sombras,reverso,limpieza)))
        .put("forma",forma).put("radios",JSONArray(radios)).put("alfa",transparente)
    fun girado()=copy(radios=listOf(radios[3],radios[0],radios[1],radios[2]))
}

internal fun leerAcabado(j:JSONObject?):Acabado{
    if(j==null)return Acabado()
    val v=List(7){j.getJSONArray("valores").getInt(it).coerceIn(0,100)}
    val r=List(4){j.getJSONArray("radios").getInt(it).coerceIn(0,250)}
    return Acabado(v[0],v[1],v[2],v[3],v[4],v[5],v[6],
        j.optString("forma").takeIf{it in formas} ?: "Rectangular",r,j.optBoolean("alfa"))
}

private fun rgb(r:Int,g:Int,b:Int)=-16777216 or (r.coerceIn(0,255) shl 16) or
    (g.coerceIn(0,255) shl 8) or b.coerceIn(0,255)
private fun rojo(c:Int)=c ushr 16 and 255
private fun verde(c:Int)=c ushr 8 and 255
private fun azul(c:Int)=c and 255

// Estimar el tono real del papel con los píxeles claros de cada zona, excluyendo tinta saturada.
private class Papel(val w:Int,val h:Int,leer:(Int,IntArray)->Unit){
    val nx=(w/48).coerceIn(1,18)
    val ny=(h/48).coerceIn(1,18)
    val zonas=IntArray(nx*ny)
    init{
        val fila=IntArray(w)
        val paso=max(1,min(w,h)/480)
        val hist=IntArray(nx*32)
        val suma=IntArray(hist.size*3)
        for(j in 0 until ny){
            hist.fill(0);suma.fill(0)
            for(y in j*h/ny until (j+1)*h/ny step paso){
                leer(y,fila)
                for(x in 0 until w step paso){
                    val c=fila[x];val r=rojo(c);val g=verde(c);val b=azul(c)
                    if(maxOf(r,g,b)-minOf(r,g,b)>55 || luminancia(c)<100)continue
                    val k=x*nx/w*32+luminancia(c)/8
                    hist[k]++;suma[3*k]+=r;suma[3*k+1]+=g;suma[3*k+2]+=b
                }
            }
            for(i in 0 until nx){
                var total=0
                for(k in i*32 until i*32+32)total+=hist[k]
                var n=0;var r=0;var g=0;var b=0
                for(k in i*32+31 downTo i*32){
                    n+=hist[k];r+=suma[3*k];g+=suma[3*k+1];b+=suma[3*k+2]
                    if(n*4>=total)break
                }
                zonas[j*nx+i]=if(n<4) -1 else rgb(r/n,g/n,b/n)
            }
        }
    }
    private fun mezclar(a:Int,b:Int,t:Int)=rgb((rojo(a)*(256-t)+rojo(b)*t)/256,
        (verde(a)*(256-t)+verde(b)*t)/256,(azul(a)*(256-t)+azul(b)*t)/256)
    fun fila(y:Int,destino:IntArray){
        val v=((2*y+1)*ny*128/h-128).coerceIn(0,256*(ny-1))
        val base=v/256*nx
        val otra=min(base+nx,zonas.size-nx)
        for(x in destino.indices){
            val u=((2*x+1)*nx*128/w-128).coerceIn(0,256*(nx-1))
            val a=u/256;val b=min(a+1,nx-1)
            destino[x]=mezclar(mezclar(zonas[base+a],zonas[base+b],u%256),
                mezclar(zonas[otra+a],zonas[otra+b],u%256),v%256)
        }
    }
}

// Solo eliminar bandas oscuras conectadas al límite exterior y seguidas de papel claro.
private fun limpiarBordes(w:Int,h:Int,limite:Int,leer:(Int,IntArray)->Unit,escribir:(Int,IntArray)->Unit){
    if(limite<1)return
    val fila=IntArray(w)
    val activos=BooleanArray(w)
    for(invertir in listOf(false,true)){
        activos.fill(true)
        val fin=IntArray(w){-1}
        for(k in 0..limite){
            leer(if(invertir)h-1-k else k,fila)
            for(x in fila.indices)if(activos[x] && luminancia(fila[x])>142){
                fin[x]=k;activos[x]=false
            }
        }
        for(k in 0 until limite){
            val y=if(invertir)h-1-k else k
            leer(y,fila)
            for(x in fila.indices)if(k<fin[x])fila[x]=-1
            escribir(y,fila)
        }
    }
    for(y in 0 until h){
        leer(y,fila)
        var i=0
        while(i<=limite && luminancia(fila[i])<=142)i++
        if(i<=limite)fila.fill(-1,0,i)
        i=0
        while(i<=limite && luminancia(fila[w-1-i])<=142)i++
        if(i<=limite)fila.fill(-1,w-i,w)
        escribir(y,fila)
    }
}

internal fun procesarPapel(w:Int,h:Int,modo:String,a:Acabado,leer:(Int,IntArray)->Unit,escribir:(Int,IntArray)->Unit){
    val papel=Papel(w,h,leer)
    val radio=max(1,min(w,h)/800).coerceAtMost(4)
    val anillo=2*radio+1
    val filas=Array(anillo){IntArray(w)}
    val sumas=IntArray(w)
    val salida=IntArray(w)
    val ref=IntArray(w)
    var ultimo=-1
    for(y in 0 until h){
        if(y>radio){
            val anterior=filas[(y-radio-1)%anillo]
            for(x in 0 until w)sumas[x]-=luminancia(anterior[x])
        }
        while(ultimo<min(h-1,y+radio)){
            val f=filas[(++ultimo)%anillo]
            leer(ultimo,f)
            for(x in 0 until w)sumas[x]+=luminancia(f[x])
        }
        papel.fila(y,ref)
        val alto=ultimo-max(0,y-radio)+1
        val actual=filas[y%anillo]
        var suma=0
        for(x in 0 until min(w,radio))suma+=sumas[x]
        for(x in 0 until w){
            if(x+radio<w)suma+=sumas[x+radio]
            if(x>radio)suma-=sumas[x-radio-1]
            val media=suma/(alto*(min(w-1,x+radio)-max(0,x-radio)+1))
            val c=actual[x];val p=ref[x]
            val gris=luminancia(c);val fondo=luminancia(p)
            val dif=abs(media-gris)
            val distancia=(fondo-gris).coerceAtLeast(0)
            // Las diferencias cromáticas se miden con respecto al papel, no al blanco absoluto.
            val fr=rojo(p)-fondo;val fg=verde(p)-fondo;val fb=azul(p)-fondo
            val cr=rojo(c)-gris-fr*gris/max(1,fondo)
            val cg=verde(c)-gris-fg*gris/max(1,fondo)
            val cb=azul(c)-gris-fb*gris/max(1,fondo)
            val croma=maxOf(cr,cg,cb)-minOf(cr,cg,cb)
            val proteccion=((croma-6)*5).coerceIn(0,100)
            val fuerza=a.reverso
            val velo=(fuerza*(100-proteccion)*(14-dif).coerceAtLeast(0)/7000)
            val defecto=(distancia-velo).coerceAtLeast(0)
            val luz=(255-fondo)*a.sombras/100
            val base=fondo+luz+(255-fondo-luz)*a.blanco/100
            val enfoque=((media-gris)*a.nitidez/85).coerceIn(-18,32)
            val aumento=a.contraste*min(defecto,255-defecto)/125
            val detalle=(base-defecto-aumento-enfoque).coerceIn(0,255)
            val tono=if(modo=="Blanco y negro"){
                if(detalle<135+a.contraste/2)0 else 255
            }else detalle
            val sat=if(modo=="Blanco y negro")0 else a.color*(100+proteccion/4)/50
            val neutral=if(modo=="Blanco y negro")0 else 100-a.blanco
            val resultado=rgb(tono+cr*sat/100+fr*neutral/100,tono+cg*sat/100+fg*neutral/100,tono+cb*sat/100+fb*neutral/100)
            salida[x]=if(modo=="Credencial" || modo=="Natural"){
                val mezcla=if(modo=="Credencial")35 else 60
                rgb((rojo(c)*(100-mezcla)+rojo(resultado)*mezcla)/100,
                    (verde(c)*(100-mezcla)+verde(resultado)*mezcla)/100,
                    (azul(c)*(100-mezcla)+azul(resultado)*mezcla)/100)
            }else resultado
            salida[x]=(salida[x] and 0xffffff) or (c and -16777216)
        }
        escribir(y,salida)
    }
    limpiarBordes(w,h,min(w,h)*a.limpieza/2500,leer,escribir)
}

// Busca la transición exterior-interior sobre la diagonal y comprueba los dos laterales.
internal fun estimarRadios(w:Int,h:Int,pixel:(Int,Int)->Int):List<Int>{
    val lado=min(w,h)
    if(lado<24)return List(4){0}
    return List(4){i->
        fun tono(x:Int,y:Int)=luminancia(pixel(if(i==1 || i==2)w-1-x else x,if(i>=2)h-1-y else y))
        val extremo=lado/10
        val papel=(tono(extremo,extremo)+tono(extremo/2,extremo)+tono(extremo,extremo/2))/3
        val exterior=tono(0,0)
        if(abs(papel-exterior)<32)return@List 0
        fun dentro(x:Int,y:Int)=abs(tono(x,y)-papel)<abs(papel-exterior)*.42f
        var salto=0
        while(salto<extremo && !dentro(salto,salto))salto++
        if(salto<1 || salto>=extremo)return@List 0
        val r=(salto*3.414f).roundToInt().coerceAtMost(lado/4)
        if(!dentro(r,salto) || !dentro(salto,r))0 else r*1000/lado
    }
}
