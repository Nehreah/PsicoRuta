package com.renea.psicologiauv.gui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Vectores originales de 24 unidades; el tinte se aplica desde el tema. */
internal object IconosAcademicosGui {
    private fun vector(nombre: String, datos: String): ImageVector =
        ImageVector.Builder(nombre, 24.dp, 24.dp, 24f, 24f)
            .addPath(pathData = PathParser().parsePathString(datos).toNodes(),
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
            .build()
    val School by lazy { vector("School", "M2 9 L12 4 L22 9 L12 14 Z M6 13 L6 17 Q12 22 18 17 L18 13 M22 9 L22 17") }
    val Work by lazy { vector("Work", "M3 8 H21 V20 H3 Z M8 8 V5 H16 V8 M3 13 H21 M10 13 V15 H14 V13") }
    val Description by lazy { vector("Description", "M5 3 H14 L19 8 V21 H5 Z M14 3 V8 H19 M8 12 H16 M8 16 H16") }
    val Groups by lazy { vector("Groups", "M9 8 A3 3 0 1 0 9 2 A3 3 0 1 0 9 8 M2 20 V16 Q2 11 9 11 Q16 11 16 16 V20 Z M17 4 Q23 4 21 9 Q20 11 17 10 M18 13 Q23 13 23 18 V20 H19") }
    val CorporateFare by lazy { vector("CorporateFare", "M3 21 V7 H10 V3 H21 V21 Z M6 10 H7 M6 14 H7 M13 7 H17 M13 11 H17 M13 15 H17 M11 21 V18 H15 V21") }
    val Favorite by lazy { vector("Favorite", "M12 21 L4 13 Q0 8 4 4 Q8 1 12 6 Q16 1 20 4 Q24 8 20 13 Z M4 12 H8 L10 9 L13 15 L15 12 H20") }
    val Psychology by lazy { vector("Psychology", "M12 3 Q8 1 6 5 Q2 5 3 10 Q0 14 5 17 Q5 22 12 20 Q19 22 19 17 Q24 14 21 10 Q22 5 18 5 Q16 1 12 3 Z M12 3 V20 M6 5 Q10 7 8 11 M3 10 Q7 9 7 15 M18 5 Q14 7 16 11 M21 10 Q17 9 17 15") }
    val EmojiEvents by lazy { vector("EmojiEvents", "M7 3 H17 V9 Q17 15 12 15 Q7 15 7 9 Z M7 5 H3 V8 Q3 12 8 12 M17 5 H21 V8 Q21 12 16 12 M12 15 V20 M7 21 H17") }
    val Medal by lazy { vector("Medal", "M7 2 L12 10 L17 2 M4 2 L9 11 M20 2 L15 11 M12 22 A6 6 0 1 0 12 10 A6 6 0 1 0 12 22 M12 13 L13 15 L15 15 L13.5 17 L14 19 L12 18 L10 19 L10.5 17 L9 15 L11 15") }
    val Gavel by lazy { vector("Gavel", "M8 3 L16 11 L12 15 L4 7 Z M6 5 L4 3 M14 13 L21 20 M3 21 H13 M2 19 H14") }
    val Star by lazy { vector("Star", "M12 2 L15 9 L22 9 L17 14 L19 21 L12 17 L5 21 L7 14 L2 9 L9 9 Z") }
}
