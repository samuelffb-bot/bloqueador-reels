package br.pessoal.bloqueador

import android.graphics.Rect
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Só existe na versão debug. Mostra no logcat os IDs e tamanhos dos elementos visíveis.
 * Nunca lê textos nem descrições, para não registrar conteúdo de mensagens.
 * Uso: adb logcat -s Inspetor
 */
object Inspetor {
    private var ultimo = -1000L
    private var anterior = emptySet<String>()

    fun registrar(raiz: AccessibilityNodeInfo) {
        val agora = SystemClock.elapsedRealtime()
        if (agora - ultimo < 1000) return
        ultimo = agora

        val linhas = linkedSetOf<String>()
        percorrer(raiz, linhas)
        if (linhas == anterior) return
        anterior = linhas
        Log.d("Inspetor", "=== tela de ${raiz.packageName} ===")
        linhas.forEach { Log.d("Inspetor", it) }
    }

    /** Trocas de tela e rolagens: só classe, ID e posição na lista. */
    fun registrar(evento: AccessibilityEvent) {
        when (evento.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ->
                Log.d("Inspetor", "# janela ${evento.packageName} ${evento.className}")
            AccessibilityEvent.TYPE_VIEW_SCROLLED ->
                Log.d(
                    "Inspetor",
                    "# rolagem ${evento.source?.viewIdResourceName} ${evento.className} " +
                        "itens ${evento.fromIndex}-${evento.toIndex}/${evento.itemCount} " +
                        "y=${evento.scrollY}/${evento.maxScrollY}",
                )
        }
    }

    private var nota = ""

    fun anotar(texto: String) {
        if (texto == nota) return
        nota = texto
        Log.d("Inspetor", "# $texto")
    }

    private fun percorrer(no: AccessibilityNodeInfo, linhas: MutableSet<String>) {
        if (!no.isVisibleToUser) return
        no.viewIdResourceName?.let { id ->
            val area = Rect().also(no::getBoundsInScreen)
            val marca = if (no.isSelected) " selecionado" else ""
            linhas += "$id ${area.width()}x${area.height()}$marca"
        }
        for (i in 0 until no.childCount) no.getChild(i)?.let { percorrer(it, linhas) }
    }
}
