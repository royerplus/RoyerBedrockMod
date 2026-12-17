package com.appminecraft.instalador

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Environment
import com.appminecraft.instalador.mod.AccionDuplicado
import com.appminecraft.instalador.mod.Aviso
import com.appminecraft.instalador.mod.Duplicado
import com.appminecraft.instalador.mod.Instalador
import com.appminecraft.instalador.mod.InstaladorFalso
import com.appminecraft.instalador.mod.Metodo
import com.appminecraft.instalador.mod.ModRecibido
import com.appminecraft.instalador.mod.Nivel
import com.appminecraft.instalador.mod.ResultadoInstalacion
import com.appminecraft.instalador.mod.ResultadoLectura
import com.appminecraft.instalador.mod.Revision
import com.appminecraft.instalador.mod.leerMod
import com.appminecraft.instalador.ui.EstadoPaso1
import kotlinx.coroutines.delay
import java.io.File

internal data class EscenaCaptura(
    val inicial: Pantalla,
    val instalador: Instalador?,
)

internal fun resolverEscenaCaptura(
    appFlags: Int,
    intent: Intent?,
): EscenaCaptura? {
    val esDebug = (appFlags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    if (!esDebug) return null
    val modo = intent?.getStringExtra("captura")?.takeIf { it.isNotBlank() } ?: return null
    val mod = cargarModDemo()

    val etiquetasAndroid = mapOf(
        AccionDuplicado.REEMPLAZAR to "Actualizarlo",
        AccionDuplicado.MANTENER_AMBOS to "Dejar los dos",
        AccionDuplicado.NUEVO to "No lo tengo",
        AccionDuplicado.OMITIR to "No instalar",
    )

    val duplicadoPregunta = Duplicado(
        nombreInstalado = mod.titulo,
        versionInstalada = null,
        versionNueva = mod.version,
        texto = "Si ya lo tienes, Minecraft lo rechaza como duplicado.",
        opciones = listOf(
            AccionDuplicado.NUEVO,
            AccionDuplicado.REEMPLAZAR,
            AccionDuplicado.MANTENER_AMBOS,
        ),
        porDefecto = AccionDuplicado.NUEVO,
        pregunta = "¿Ya tienes «${mod.titulo}» en Minecraft?",
        etiquetas = etiquetasAndroid,
    )

    val revCompatibleDup = Revision(
        minecraftEncontrado = true,
        descripcionMinecraft = "Minecraft para Android",
        versionJuego = "26.20",
        versionRequerida = mod.versionJuegoMinima ?: "1.26.20",
        compatible = true,
        avisos = listOf(
            Aviso(Nivel.INFO, "Tu Minecraft (26.20) es compatible con este mod."),
        ),
        duplicados = listOf(duplicadoPregunta),
        metodo = Metodo.ABRIR_CON_MINECRAFT,
    )

    val revIncompatible = Revision(
        minecraftEncontrado = true,
        descripcionMinecraft = "Minecraft para Android",
        versionJuego = "1.21.80",
        versionRequerida = mod.versionJuegoMinima ?: "1.26.20",
        compatible = false,
        avisos = listOf(
            Aviso(
                Nivel.ERROR,
                "Tu Minecraft es 1.21.80 y este mod necesita 26.20 o más nuevo. Actualiza Minecraft.",
            ),
        ),
        duplicados = emptyList(),
        metodo = Metodo.ABRIR_CON_MINECRAFT,
    )

    return when (modo) {
        "paso1_leyendo" -> EscenaCaptura(
            inicial = Pantalla.Elegir(EstadoPaso1.Leyendo(mod.nombreArchivo)),
            instalador = null,
        )
        "paso1_fallo" -> EscenaCaptura(
            inicial = Pantalla.Elegir(
                EstadoPaso1.Fallo(
                    "Ese archivo no es un mod de Minecraft. Elige un .mcpack, .mcaddon, .mcworld, .mctemplate o .zip.",
                ),
            ),
            instalador = null,
        )
        "paso1_recibido" -> EscenaCaptura(
            inicial = Pantalla.Elegir(EstadoPaso1.Recibido(mod)),
            instalador = null,
        )
        "paso2_sin_mc" -> EscenaCaptura(
            inicial = Pantalla.Revisar(mod),
            instalador = null,
        )
        "paso2_duplicado" -> EscenaCaptura(
            inicial = Pantalla.Revisar(mod),
            instalador = InstaladorFalso(revision = revCompatibleDup),
        )
        "paso2_incompatible" -> EscenaCaptura(
            inicial = Pantalla.Revisar(mod),
            instalador = InstaladorFalso(revision = revIncompatible),
        )
        "paso3_instalando" -> EscenaCaptura(
            inicial = Pantalla.Instalar(mod, revCompatibleDup, listOf(AccionDuplicado.NUEVO)),
            instalador = object : Instalador {
                override suspend fun revisar(mod: ModRecibido): Revision = revCompatibleDup
                override suspend fun instalar(
                    mod: ModRecibido,
                    revision: Revision,
                    decisiones: List<AccionDuplicado>,
                    progreso: (fraccion: Float, texto: String) -> Unit,
                ): ResultadoInstalacion {
                    progreso(0.68f, "Abriendo Minecraft…")
                    delay(60_000L)
                    return ResultadoInstalacion.Ok("Listo", emptyList(), true)
                }
                override fun abrirMinecraft(): Boolean = true
            },
        )
        "paso4_ok" -> EscenaCaptura(
            inicial = Pantalla.Listo(
                mod = mod,
                resultado = ResultadoInstalacion.Ok(
                    titulo = "Minecraft está importando tu mod",
                    detalles = listOf(
                        "Espera a que Minecraft diga «Importación correcta».",
                        "Abre tu mundo › Editar y activa «${mod.titulo}» en Packs de comportamiento y de recursos.",
                        "En Experimentos del mundo activa «APIs Beta».",
                    ),
                    necesitaAccion = true,
                ),
                revision = revCompatibleDup,
            ),
            instalador = InstaladorFalso(revision = revCompatibleDup),
        )
        "paso4_error" -> EscenaCaptura(
            inicial = Pantalla.Listo(
                mod = mod,
                resultado = ResultadoInstalacion.Error(
                    "No pude abrir el mod con Minecraft. Abre el juego una vez y vuelve a intentarlo.",
                ),
                revision = revCompatibleDup,
            ),
            instalador = InstaladorFalso(revision = revCompatibleDup),
        )
        else -> null
    }
}

private fun cargarModDemo(): ModRecibido {
    val descarga = File(
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
        "FNAF1_Oficina.mcaddon",
    )
    if (descarga.isFile) {
        val leido = runCatching {
            leerMod(descarga.name, { descarga.inputStream().buffered() }, descarga.length())
        }.getOrNull()
        if (leido is ResultadoLectura.Ok) {
            return leido.mod.copy(rutaLocal = descarga.absolutePath)
        }
    }
    return ModRecibido(
        nombreArchivo = "FNAF1_Oficina.mcaddon",
        extension = "mcaddon",
        tamanoBytes = 10_664_967L,
        titulo = "FNAF 1 Oficina Interactiva",
        version = "1.1.6",
        tipos = listOf("behavior", "resource"),
        portadaPng = null,
        versionJuegoMinima = "1.26.20",
        razonVersion = "@minecraft/server 2.7.0 (estimado)",
    )
}
