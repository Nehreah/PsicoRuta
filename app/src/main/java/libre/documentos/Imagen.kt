package libre.documentos

import android.graphics.*
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File
import kotlin.math.*

private val ajustes=mapOf("Aclarar" to (1f to 24),"Contraste" to (1.35f to 0),"Oscurecer" to (1f to -24))
internal val marco=listOf(0f,0f,1f,0f,1f,1f,0f,1f)
internal fun decodificar(bytes:ByteArray,lado:Int):Bitmap {
    val op=BitmapFactory.Options().apply{inJustDecodeBounds=true}
    BitmapFactory.decodeByteArray(bytes,0,bytes.size,op)
    require(op.outWidth>0 && op.outHeight>0){"Imagen no compatible"}
    op.inJustDecodeBounds=false
    op.inSampleSize=muestra(op.outWidth,op.outHeight,lado)
    val b=requireNotNull(BitmapFactory.decodeByteArray(bytes,0,bytes.size,op))
    val exif=runCatching{android.media.ExifInterface(bytes.inputStream()).getAttributeInt("Orientation",1)}.getOrDefault(1)
    return orientar(b,exif)
}
internal fun orientar(b:Bitmap,exif:Int):Bitmap{
    val m=Matrix()
    when(exif){
        2->m.setScale(-1f,1f)
        3->m.setRotate(180f)
        4->m.setScale(1f,-1f)
        5->{m.setRotate(90f);m.postScale(-1f,1f)}
        6->m.setRotate(90f)
        7->{m.setRotate(-90f);m.postScale(-1f,1f)}
        8->m.setRotate(-90f)
        else->return b
    }
    return Bitmap.createBitmap(b,0,0,b.width,b.height,m,true).also{if(it!==b)b.recycle()}
}
private fun girar(b:Bitmap,grados:Int):Bitmap {
    if(grados%360==0)return b
    return Bitmap.createBitmap(b,0,0,b.width,b.height,Matrix().apply{postRotate(grados.toFloat())},true)
}
private fun Archivo.pdfImagen(bytes:ByteArray,n:Int,lado:Int):Bitmap {
    val tmp=File.createTempFile("hoja",".pdf",ctx.cacheDir)
    try{
        tmp.writeBytes(bytes)
        val fd=ParcelFileDescriptor.open(tmp,ParcelFileDescriptor.MODE_READ_ONLY)
        tmp.delete()
        val renderer=try{PdfRenderer(fd)}catch(e:Exception){fd.close();throw e}
        renderer.use{ r-> r.openPage(n).use{p->
            val k=lado.toFloat()/max(p.width,p.height)
            val b=Bitmap.createBitmap(max(1,(p.width*k).roundToInt()),max(1,(p.height*k).roundToInt()),Bitmap.Config.ARGB_8888)
            b.eraseColor(Color.WHITE)
            p.render(b,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            return b
        }}
    }finally{tmp.delete()}
}

internal fun detectarFoto(b:Bitmap):List<Float>?{
    val factor=minOf(1f,360f/max(b.width,b.height))
    val s=Bitmap.createScaledBitmap(b,max(1,(b.width*factor).roundToInt()),max(1,(b.height*factor).roundToInt()),true)
    val w=s.width
    val h=s.height
    val pix=IntArray(w*h)
    s.getPixels(pix,0,w,0,0,w,h)
    if(s!==b)s.recycle()
    val gris=IntArray(pix.size){luminancia(pix[it])}
    Escaner.detectar(gris,w,h)?.let{return it}
    if(min(w,h)<64)return null
    // Una superficie de color puede tener la misma luminosidad que el papel.
    for(i in pix.indices){
        val c=pix[i]
        val r=c ushr 16 and 255;val g=c ushr 8 and 255;val azul=c and 255
        pix[i]=255-(maxOf(r,g,azul)-minOf(r,g,azul))
    }
    return Escaner.detectar(pix,w,h)
}
internal fun perspectiva(b:Bitmap,e:List<Float>):Bitmap{
    if(e.isEmpty())return b
    require(marcoValido(e)){"Revisa las esquinas"}
    val p=FloatArray(8){e[it]*(if(it%2==0)b.width else b.height)}
    fun distancia(i:Int,j:Int)=hypot(p[i]-p[j],p[i+1]-p[j+1])
    val w=max(distancia(0,2),distancia(6,4)).coerceIn(4f,3000f)
    val h=max(distancia(2,4),distancia(0,6)).coerceIn(4f,3000f)
    val m=Matrix()
    require(m.setPolyToPoly(p,0,floatArrayOf(0f,0f,w,0f,w,h,0f,h),0,4)){"Revisa las esquinas"}
    val out=Bitmap.createBitmap(w.toInt(),h.toInt(),Bitmap.Config.ARGB_8888)
    Canvas(out).drawBitmap(b,m,Paint(Paint.FILTER_BITMAP_FLAG))
    return out
}
internal fun Archivo.imagen(h:Hoja,lado:Int=1280,permitirAlfa:Boolean=false):Bitmap {
    val original=when(h.tipo){
        "pdf"->pdfImagen(if(h.cambio==null && h.campos.isEmpty())leer(h.origen) else editar(h),h.pagina,lado)
        "imagen"->orientar(decodificar(leer(h.origen),lado),h.orientacion)
        else->Bitmap.createBitmap((lado*.707f).toInt(),lado,Bitmap.Config.ARGB_8888).apply{eraseColor(Color.WHITE)}
    }
    val recta=perspectiva(original,h.esquinas)
    if(recta!==original)original.recycle()
    val rotada=girar(recta,h.giro)
    if(rotada!==recta)recta.recycle()
    if(h.filtro=="Original" && h.capas.isEmpty() && h.acabado.forma=="Rectangular")return rotada
    val b=if(rotada.isMutable && rotada.config==Bitmap.Config.ARGB_8888)rotada
        else rotada.copy(Bitmap.Config.ARGB_8888,true).also{rotada.recycle()}
    finalizarImagen(b,h.filtro,h.acabado,permitirAlfa){dibujarCapas(b,h,lado)}
    return b
}

internal fun finalizarImagen(b:Bitmap,modo:String,a:Acabado,alfa:Boolean=false,capas:()->Unit={}){
    val radios=when(a.forma){
        "Automático"->estimarRadios(b.width,b.height,b::getPixel)
        "Personalizado"->a.radios
        "Redondeado"->List(4){a.radios.first()}
        else->null
    }
    if(modo in perfiles){
        procesarPapel(b.width,b.height,modo,a,
            {y,f->b.getPixels(f,0,b.width,0,y,b.width,1)},
            {y,f->b.setPixels(f,0,b.width,0,y,b.width,1)})
    }else if(modo=="Automático" || modo=="Texto nítido")mejorarFoto(b,modo=="Texto nítido")
    else if(modo!="Original"){
        val ajuste=ajustes[modo]
        val tabla=ajuste?.let{(factor,luz)->IntArray(256){((it-128)*factor+128+luz).toInt().coerceIn(0,255)}}
        val fondo=Bitmap.createScaledBitmap(b,32,32,true)
        val refPixels=IntArray(1024)
        fondo.getPixels(refPixels,0,32,0,0,32,32)
        if(fondo!==b)fondo.recycle()
        val fila=IntArray(b.width)
        for(y in 0 until b.height){
            b.getPixels(fila,0,b.width,0,y,b.width,1)
            for(x in fila.indices){
                fun gris(c:Int)=(Color.red(c)*30+Color.green(c)*59+Color.blue(c)*11)/100
                if(tabla!=null){
                    val px=fila[x]
                    fila[x]=Color.rgb(tabla[Color.red(px)],tabla[Color.green(px)],tabla[Color.blue(px)])
                    continue
                }
                val g=gris(fila[x])
                val ref=gris(refPixels[(y*32/b.height)*32+x*32/b.width])
                val v=when(modo){
                    "Grises"->g
                    "Documento"->if(g>ref-24 && g>55)255 else 0
                    else->(g*245/max(60,ref)).coerceIn(0,255)
                }
                fila[x]=Color.rgb(v,v,v)
            }
            b.setPixels(fila,0,b.width,0,y,b.width,1)
        }
    }
    capas()
    if(radios!=null && radios.any{it>0}){
        val r=FloatArray(8){radios[it/2]*min(b.width,b.height)/1000f}
        val fuera=Path().apply{
            fillType=Path.FillType.EVEN_ODD
            val limites=RectF(0f,0f,b.width.toFloat(),b.height.toFloat())
            addRect(limites,Path.Direction.CW)
            addRoundRect(limites,r,Path.Direction.CW)
        }
        val t=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=Color.WHITE}
        if(alfa && a.transparente){
            b.setHasAlpha(true)
            t.xfermode=PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        }
        Canvas(b).drawPath(fuera,t)
    }
}
internal fun Archivo.dibujarCapas(b:Bitmap,h:Hoja,lado:Int){
    val c=Canvas(b)
    for(l in h.capas.sortedBy{it.modo=="Ocultar"}){
        val a=l.puntos
        val x=a[0]*b.width
        val y=a[1]*b.height
        val t=Paint(Paint.ANTI_ALIAS_FLAG).apply{
            textSize=l.tam*b.width/595f
            strokeWidth=max(2f,b.width/420f)
            strokeCap=Paint.Cap.ROUND
            color=if(l.color==0)Color.rgb(26,39,64)else l.color
            isFakeBoldText=l.negrita
            textSkewX=if(l.cursiva)-.22f else 0f
            if(l.modo in listOf("Tinta","Firma","Línea","Flecha","Rectángulo","Óvalo","Subrayar"))
                strokeWidth=max(1f,b.width*l.tam/7500f)
        }
        when(l.modo){
            "Firma","Tinta"->for(i in 2 until a.size step 2)c.drawLine(a[i-2]*b.width,a[i-1]*b.height,a[i]*b.width,a[i+1]*b.height,t)
            "Línea","Rectángulo","Óvalo","Flecha"->{
                val dx=a[2]*b.width
                val dy=a[3]*b.height
                val r=RectF(min(x,dx),min(y,dy),max(x,dx),max(y,dy))
                t.style=Paint.Style.STROKE
                when(l.modo){
                    "Rectángulo"->c.drawRect(r,t)
                    "Óvalo"->c.drawOval(r,t)
                    else->{
                        c.drawLine(x,y,dx,dy,t)
                        if(l.modo=="Flecha"){
                            val ang=atan2(dy-y,dx-x)
                            val punta=min(b.width*.035f,hypot(dx-x,dy-y)*.35f)
                            for(signo in listOf(-.48f,.48f))c.drawLine(dx,dy,dx-punta*cos(ang+signo),dy-punta*sin(ang+signo),t)
                        }
                    }
                }
            }
            "Resaltar","Ocultar","Subrayar"->{
                if(l.modo=="Resaltar"){t.color=if(l.color==0)0x70FFCD00 else l.color;t.alpha=112}
                if(l.modo=="Ocultar"){t.color=Color.BLACK;t.isAntiAlias=false}
                val x2=a[2]*b.width
                val y2=a[3]*b.height
                if(l.modo=="Subrayar")c.drawLine(x,y,x2,y,t)
                else c.drawRect(min(x,x2),min(y,y2),max(x,x2),max(y,y2),t)
            }
            "Imagen"->{
                val foto=decodificar(leer(l.datos),min(lado,1200))
                val ancho=b.width*l.tam/100f
                c.drawBitmap(foto,null,RectF(x,y,x+ancho,y+ancho*foto.height/foto.width),t)
                foto.recycle()
            }
            else->{
                if(l.modo=="Marca")t.alpha=90
                l.datos.lines().forEachIndexed{i,linea->c.drawText(linea,x,y+i*t.textSize*1.25f,t)}
            }
        }
    }
}

internal fun mejorarFoto(b:Bitmap,texto:Boolean=false){
    if(texto){
        realzarTexto(b.width,b.height,
            {y,f->b.getPixels(f,0,b.width,0,y,b.width,1)},
            {y,f->b.setPixels(f,0,b.width,0,y,b.width,1)})
        return
    }
    val w=b.width
    val luz=Luz(w,b.height){y,f->b.getPixels(f,0,w,0,y,w,1)}
    val fila=IntArray(w)
    for(y in 0 until b.height){
        b.getPixels(fila,0,w,0,y,w,1)
        for(x in fila.indices)fila[x]=luz.mejorar(fila[x],luz.referencia(x,y))
        b.setPixels(fila,0,w,0,y,w,1)
    }
}
