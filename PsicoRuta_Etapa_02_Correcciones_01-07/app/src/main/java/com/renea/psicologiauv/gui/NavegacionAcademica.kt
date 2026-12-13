package com.renea.psicologiauv.gui

/** Las cinco raíces principales muestran pestañas. Los detalles conservan su propio recorrido. */
internal object NavegacionAcademica {
    val pestanas = listOf(PantallasApp.CONSEJERIA, PantallasApp.PENSUM, PantallasApp.USUARIO, PantallasApp.PRACTICAS_INTRO, PantallasApp.TRABAJO_GRADO)
    fun mostrarBarra(destino: PantallasApp): Boolean = destino in pestanas
    fun inicio(): ArrayList<String> = arrayListOf(PantallasApp.USUARIO.name)

    // Los enlaces contextuales (p. ej. consejo de semestre -> TG) conservan el origen.
    fun abrir(historial: List<String>, destino: PantallasApp): ArrayList<String> =
        if (destino == PantallasApp.USUARIO) inicio()
        else if (historial.lastOrNull() == destino.name) ArrayList(historial)
        else ArrayList((historial.ifEmpty { inicio() }) + destino.name)

    // Cambiar de pestaña es navegación lateral, no una cadena de pantallas apiladas.
    // Pulsar la pestaña activa no altera su historial contextual ni su estado.
    fun seleccionar(historial: List<String>, destino: PantallasApp): ArrayList<String> {
        require(destino in pestanas)
        return if (destino == PantallasApp.USUARIO) inicio()
        else if (historial.lastOrNull() == destino.name) ArrayList(historial)
        else arrayListOf(PantallasApp.USUARIO.name, destino.name)
    }

    fun volver(historial: List<String>): ArrayList<String> =
        if (historial.size > 1) ArrayList(historial.dropLast(1)) else inicio()
}

