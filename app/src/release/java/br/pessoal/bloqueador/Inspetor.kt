package br.pessoal.bloqueador

import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/** Versão final: não registra nada. */
object Inspetor {
    fun registrar(@Suppress("UNUSED_PARAMETER") raiz: AccessibilityNodeInfo) = Unit

    fun registrar(@Suppress("UNUSED_PARAMETER") evento: AccessibilityEvent) = Unit

    fun anotar(@Suppress("UNUSED_PARAMETER") texto: String) = Unit
}
