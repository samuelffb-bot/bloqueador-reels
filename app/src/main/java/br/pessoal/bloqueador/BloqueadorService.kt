package br.pessoal.bloqueador

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class BloqueadorService : AccessibilityService() {

    private lateinit var preferencias: Preferencias
    private val regraReels = RegraReels()
    private val travaFeed = TravaFeed()
    private val conferirFeed = Runnable { conferirFeed() }
    private val handler = Handler(Looper.getMainLooper())
    private val verificar = Runnable { verificarTela() }
    private var ultimoVoltar = -INTERVALO_ENTRE_VOLTAR_MS

    override fun onServiceConnected() {
        preferencias = Preferencias(this)
    }

    override fun onAccessibilityEvent(evento: AccessibilityEvent) {
        Inspetor.registrar(evento)
        if (evento.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED &&
            evento.packageName?.toString() == Alvo.REELS.pacote
        ) {
            when (evento.source?.viewIdResourceName) {
                IdsInstagram.REELS -> if (evento.fromIndex >= 0) regraReels.mudouDeVideo(evento.fromIndex)
                IdsInstagram.LISTA -> rolouLista(evento.fromIndex)
            }
        }
        verificarTela()
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun rolouLista(primeiroItem: Int) {
        if (!preferencias.travarFeed) return
        travaFeed.rolou(primeiroItem)
        conferirFeed()
    }

    private fun conferirFeed() {
        handler.removeCallbacks(conferirFeed)
        if (travaFeed.conferir { rootInActiveWindow }) handler.postDelayed(conferirFeed, INTERVALO_FEED_MS)
    }

    private fun verificarTela() {
        val raiz = rootInActiveWindow ?: return
        val alvo = Alvo.entries.find { it.pacote == raiz.packageName?.toString() } ?: return

        Inspetor.registrar(raiz)

        val aberta = telaAberta(raiz, alvo)
        if (alvo == Alvo.REELS && !aberta) acompanharInstagram(raiz)
        if (!preferencias.ligado(alvo) || !aberta) return
        if (alvo == Alvo.REELS) {
            val decisao = regraReels.viuReel(
                mostraRemetente = visivel(raiz, IdsInstagram.REMETENTE),
                agora = SystemClock.elapsedRealtime(),
                sugerido = visivel(raiz, IdsInstagram.SUGERIDO),
            )
            Inspetor.anotar("reel: $decisao")
            when (decisao) {
                RegraReels.Decisao.LIBERAR -> return
                RegraReels.Decisao.AGUARDAR -> {
                    handler.removeCallbacks(verificar)
                    handler.postDelayed(verificar, ESPERA_REMETENTE_MS)
                    return
                }
                RegraReels.Decisao.BLOQUEAR -> Unit
            }
        }

        // Um "voltar" por vez: repetir enquanto a tela ainda está fechando sairia do app.
        val espera = ultimoVoltar + INTERVALO_ENTRE_VOLTAR_MS - SystemClock.elapsedRealtime()
        handler.removeCallbacks(verificar)
        if (espera > 0) {
            // Confere de novo depois, caso não chegue mais nenhum evento.
            handler.postDelayed(verificar, espera)
            return
        }
        ultimoVoltar = SystemClock.elapsedRealtime()
        performGlobalAction(GLOBAL_ACTION_BACK)
        handler.postDelayed(verificar, INTERVALO_ENTRE_VOLTAR_MS)
    }

    private fun acompanharInstagram(raiz: AccessibilityNodeInfo) {
        if (visivel(raiz, IdsInstagram.CONVERSA)) regraReels.viuConversa()
        else if (noSeguindo(raiz)) {
            Inspetor.anotar("tela Seguindo")
            regraReels.viuSeguindo()
        } else if (noPerfilProprio(raiz)) {
            Inspetor.anotar("perfil próprio")
            regraReels.viuPerfilProprio()
        } else if (visivel(raiz, IdsInstagram.SEGUIR_NO_PERFIL) || visivel(raiz, IdsInstagram.BARRA_PRINCIPAL)) regraReels.viuTelaPrincipal()
    }

    private fun noSeguindo(raiz: AccessibilityNodeInfo) =
        raiz.visiveis(IdsInstagram.TITULO).any { it.ehSeguindo() }

    private fun noPerfilProprio(raiz: AccessibilityNodeInfo) =
        visivel(raiz, IdsInstagram.CRIAR_NO_PERFIL) ||
            visivel(raiz, IdsInstagram.GRADES_DO_PERFIL) &&
            raiz.visiveis(IdsInstagram.ABA_PERFIL).any { it.isSelected }

    private fun visivel(raiz: AccessibilityNodeInfo, id: String) =
        raiz.visiveis(id).isNotEmpty()

    /** Exige que o elemento ocupe boa parte da janela, para ignorar miniaturas e abas pré-carregadas. */
    private fun telaAberta(raiz: AccessibilityNodeInfo, alvo: Alvo): Boolean {
        val janela = Rect().also(raiz::getBoundsInScreen)
        return alvo.idsDaTela.any { id ->
            raiz.findAccessibilityNodeInfosByViewId(id).any { no ->
                val area = Rect().also(no::getBoundsInScreen)
                no.isVisibleToUser &&
                    area.width() > janela.width() / 2 &&
                    area.height() > janela.height() / 2
            }
        }
    }

    private companion object {
        const val INTERVALO_ENTRE_VOLTAR_MS = 1000L
        const val ESPERA_REMETENTE_MS = 300L
        const val INTERVALO_FEED_MS = 100L
    }
}
