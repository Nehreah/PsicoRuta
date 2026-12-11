package com.renea.psicologiauv.ui.recursos

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.renea.psicologiauv.ui.common.*

internal const val ENLACE_SIRA = "https://sira1.univalle.edu.co/sra/"
internal const val MOSTRAR_ACERCA_DE = false

internal fun Context.abrirEnlace(url: String): Boolean =
    abrirIntent(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

internal fun Context.abrirCorreo(correo: String): Boolean =
    abrirIntent(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", correo, null)))

internal fun Context.abrirPdf(uri: Uri): Boolean = abrirIntent(
    Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/pdf")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
)

private fun Context.abrirIntent(intent: Intent): Boolean = runCatching { startActivity(intent) }.isSuccess

@Composable
internal fun PantallaMas(
    onHorario: () -> Unit,
    onTareas: () -> Unit,
    onPracticas: () -> Unit,
    onTrabajo: () -> Unit,
    onGrado: () -> Unit,
    onSira: () -> Unit,
    onRespaldo: () -> Unit,
    onInforme: () -> Unit,
    onConsejeria: () -> Unit,
    onAgradecimientos: () -> Unit,
    onAcerca: () -> Unit,
    onConfiguracion: () -> Unit
) {
    Pagina {
        GrupoFilas("Organización") {
            FilaAccion("Horario de clases", icono = Icons.Filled.CalendarMonth, onClick = onHorario)
            FilaAccion("Tareas", icono = Icons.Filled.Checklist, onClick = onTareas)
        }
        GrupoFilas("Ruta académica") {
            FilaAccion("Prácticas profesionales", icono = Icons.Filled.Work, onClick = onPracticas)
            FilaAccion("Trabajo de grado", icono = Icons.Filled.Description, onClick = onTrabajo)
            FilaAccion("Candidatura a grado", icono = Icons.Filled.School, onClick = onGrado)
        }
        GrupoFilas("Datos") {
            FilaAccion("Importar tabulado SIRA", "Notas, créditos y grupos", Icons.Filled.FileDownload, onSira)
            FilaAccion("Copia de seguridad", "Exportar o restaurar el perfil", Icons.Filled.Save, onRespaldo)
            FilaAccion("Informe PDF", "Generar y abrir un informe de avance", Icons.Filled.PictureAsPdf, onInforme)
        }
        GrupoFilas("Recursos") {
            FilaAccion("Consejería e información", icono = Icons.Filled.Info, onClick = onConsejeria)
            FilaAccion("Agradecimientos", icono = Icons.Filled.Favorite, onClick = onAgradecimientos)
            if (MOSTRAR_ACERCA_DE) FilaAccion("Acerca de", onClick = onAcerca)
            FilaAccion("Configuración", "Perfil y apariencia", Icons.Filled.Settings, onConfiguracion)
        }
    }
}

@Composable
internal fun PantallaConsejeria() {
    val contexto = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    fun correo(direccion: String) {
        error = if (contexto.abrirCorreo(direccion)) null else "No hay una app disponible para abrir este correo."
    }
    fun enlace(url: String) {
        error = if (contexto.abrirEnlace(url)) null else "No hay una app disponible para abrir el enlace."
    }
    val consejeria = "consejeriaestudiantil.psicologia@correounivalle.edu.co"
    val representante = "representante.facultad@correounivalle.edu.co"
    val direccion = "pregrado.psicologia@correounivalle.edu.co"

    Pagina {
        Panel(destacado = true) {
            Text("Un espacio para acompañarte", style = MaterialTheme.typography.headlineSmall)
            Text("La Consejería Estudiantil ofrece escucha y orientación en asuntos psicológicos, académicos y socioeconómicos, de forma privada y respetuosa.")
        }
        AvisoError(error)
        GrupoFilas("Contactos") {
            FilaAccion("Consejería Estudiantil", consejeria, Icons.Filled.Email) { correo(consejeria) }
            FilaAccion("Representación de Facultad", representante, Icons.Filled.Email) { correo(representante) }
            FilaAccion("Dirección del Programa", direccion, Icons.Filled.Email) { correo(direccion) }
        }
        GrupoFilas("Documentos") {
            FilaAccion("Resolución 091", "Google Drive", Icons.AutoMirrored.Filled.OpenInNew) {
                enlace("https://drive.google.com/file/d/1ke6EwQoExMTVH0PAq-CVV8dtOjzwkx_K/view?usp=drive_link")
            }
            FilaAccion("Acuerdo 009", "Registro y Control · Univalle", Icons.AutoMirrored.Filled.OpenInNew) {
                enlace("https://registro.univalle.edu.co/wp-content/uploads/2024/05/acuerdo_009.pdf")
            }
            FilaAccion("Malla curricular", "Google Drive", Icons.AutoMirrored.Filled.OpenInNew) {
                enlace("https://drive.google.com/file/d/1oagbDquPWx4ggXu8yNtEyGnigYpgMr6r/view?usp=sharing")
            }
        }
    }
}

@Composable
internal fun PantallaAgradecimientos() {
    Pagina {
        Text("Una aplicación hecha en comunidad", style = MaterialTheme.typography.headlineMedium)
        TextoSecundario("PsicoRuta es una aplicación independiente desarrollada para que los estudiantes de Psicología de la Universidad del Valle gestionen, planifiquen y proyecten su trayectoria académica con autonomía.")
        Panel(destacado = true) {
            TituloSeccion("Movimiento Académico Estudiantil (MAE)")
            Text("Así como el movimiento social estudiantil busca transformar la sociedad a través de la movilización social, el Movimiento Académico Estudiantil busca transformar su entorno a través de la movilización académica: poner el conocimiento, la técnica y la ciencia al servicio del pueblo y de los estudiantes.")
            Text("Agradecemos y honramos la memoria de todas las compañeras y compañeros que han dado su vida y sus esfuerzos a favor de la transformación social y el bienestar de la comunidad.")
        }
        TituloSeccion("Reconocimientos especiales")
        Panel {
            TituloSeccion("Andrea González Sánchez")
            Text("Por su acompañamiento y respaldo durante toda la construcción del proyecto. Gracias a su ayuda y aportes fue posible abrir el perfil de desarrollador bajo el cual se publicó la aplicación.")
        }
        Panel {
            TituloSeccion("Juan Camilo Pavi")
            Text("Beta tester estrella. Con su aguda mirada crítica, dedicación constante e incansable búsqueda de fallas y bugs, aportó la gran mayoría de ideas y recomendaciones que permitieron consolidar un sistema óptimo y confiable para los estudiantes.")
        }
    }
}

@Composable
internal fun PantallaAcercaDe() {
    val contexto = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    Pagina {
        Panel(destacado = true) {
            TituloSeccion("Renea Dev · Tecnología con propósito")
            Text("PsicoRuta nace como una iniciativa académica y profesional orientada a resolver problemas reales mediante el diseño y la construcción de código traducido en herramientas útiles. Integra psicología, tecnología y movilización social para facilitar el aprendizaje, fortalecer la autonomía y contribuir a la construcción de comunidad.")
        }
        AvisoError(error)
        FilaAccion("Correo electrónico", "nehreah@gmail.com", Icons.Filled.Email) {
            error = if (contexto.abrirCorreo("nehreah@gmail.com")) null else "No se pudo abrir el correo."
        }
        FilaAccion("Página web", "Portafolio de Renea Dev", Icons.AutoMirrored.Filled.OpenInNew) {
            error = if (contexto.abrirEnlace("https://nehreah.github.io/WebPage-CV/")) null else "No se pudo abrir el enlace."
        }
    }
}
