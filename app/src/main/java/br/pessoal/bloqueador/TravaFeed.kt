package br.pessoal.bloqueador

import android.graphics.Rect
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction

/**
 * No feed normal do Instagram, deixa ver só até o fim da primeira publicação.
 * Rola a lista em vez de tocar em Início, porque esse toque recarrega o feed.
 */
class TravaFeed {
    /** 0 = stories, 1 = cabeçalho da primeira publicação, 2 = foto ou vídeo, 3 = botões. */
    private var primeiroItem = 0

    fun rolou(primeiroItem: Int) {
        this.primeiroItem = primeiroItem
    }

    /** Volta para a primeira publicação se passou dela. Se devolver true, conferir de novo em seguida. */
    fun conferir(obterRaiz: () -> AccessibilityNodeInfo?): Boolean {
        // Até aqui nada se mexe, para não trocar o botão que está debaixo do dedo.
        if (primeiroItem < FOTO) return false
        val raiz = obterRaiz()?.takeIf(::noFeedNormal) ?: return false
        val lista = raiz.visiveis(IdsInstagram.LISTA).firstOrNull() ?: return false
        if (primeiroItem == FOTO && !LimiteDoFeed.proximaSubiu(
                fimDosBotoes = raiz.visiveis(IdsInstagram.BOTOES_DO_POST).map { it.area().bottom },
                cabecalhos = raiz.visiveis(IdsInstagram.CABECALHO_DO_POST).map { it.area().top },
                limite = lista.area().run { top + height() * 7 / 10 },
            )
        ) return false

        // Um passo curto para cima interrompe o embalo; sem isso, a lista continuaria descendo após o pulo.
        val subiu = lista.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD, PASSO_CURTO)
        val pulou = subiu && lista.performAction(AccessibilityAction.ACTION_SCROLL_TO_POSITION.id, PRIMEIRA)
        Inspetor.anotar("feed: item $primeiroItem, subiu=$subiu, pulou=$pulou")
        if (!subiu) primeiroItem = 0
        return subiu
    }

    private companion object {
        const val FOTO = 2

        val PASSO_CURTO = Bundle().apply {
            putFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_SCROLL_AMOUNT_FLOAT, 0.05f)
        }
        val PRIMEIRA = Bundle().apply {
            putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_ROW_INT, 1)
            putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_COLUMN_INT, 0)
        }
    }

    private fun noFeedNormal(raiz: AccessibilityNodeInfo) =
        raiz.visiveis(IdsInstagram.BARRA_PRINCIPAL).isNotEmpty() &&
            raiz.visiveis(IdsInstagram.BOTAO_VOLTAR).isEmpty() &&
            IdsInstagram.OUTRAS_ABAS.none { id -> raiz.visiveis(id).any { it.isSelected } }
}

/** Só contas, sem nada do Android, para poder ser testado no PC. */
object LimiteDoFeed {
    /** O cabeçalho da publicação seguinte fica abaixo dos botões da primeira. */
    fun proximaSubiu(fimDosBotoes: List<Int>, cabecalhos: List<Int>, limite: Int): Boolean {
        val fim = fimDosBotoes.minOrNull() ?: return false
        return cabecalhos.any { it in fim until limite }
    }
}

private fun AccessibilityNodeInfo.area() = Rect().also(::getBoundsInScreen)

fun AccessibilityNodeInfo.visiveis(id: String): List<AccessibilityNodeInfo> =
    findAccessibilityNodeInfosByViewId(id).filter { it.isVisibleToUser }

/** Só compara o título com "Seguindo"; o texto não é guardado. */
fun AccessibilityNodeInfo.ehSeguindo() = listOf(text, contentDescription).any {
    it?.toString()?.trim()?.lowercase() in IdsInstagram.TITULOS_SEGUINDO
}
