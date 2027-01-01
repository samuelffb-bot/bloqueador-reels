package br.pessoal.bloqueador

/**
 * Decide se o Reel na tela pode ser visto.
 * Libera só o vídeo que um amigo mandou por mensagem ou que foi aberto no "Seguindo"
 * ou no próprio perfil (publicações e reposts).
 * Deslizar para o próximo bloqueia.
 */
class RegraReels {
    enum class Decisao { LIBERAR, AGUARDAR, BLOQUEAR }

    private enum class Estado { FEED, CONVERSA, UM_VIDEO_LIBERADO }

    private var estado = Estado.FEED
    private var abertoEm: Long? = null

    /** Posição do vídeo aberto. No perfil, a lista pode começar no vídeo tocado, e não no 0. */
    private var posicaoInicial: Int? = 0

    fun viuConversa() {
        estado = Estado.CONVERSA
        abertoEm = null
        posicaoInicial = 0
    }

    fun viuSeguindo() {
        estado = Estado.UM_VIDEO_LIBERADO
        posicaoInicial = 0
    }

    fun viuPerfilProprio() {
        estado = Estado.UM_VIDEO_LIBERADO
        posicaoInicial = null
    }

    fun viuTelaPrincipal() {
        estado = Estado.FEED
    }

    fun mudouDeVideo(posicao: Int) {
        val inicial = posicaoInicial ?: posicao.also { posicaoInicial = it }
        if (posicao != inicial) estado = Estado.FEED
    }

    fun viuReel(mostraRemetente: Boolean, agora: Long, sugerido: Boolean = false): Decisao {
        // Num deslize rápido, o título de "sugerido" aparece antes do aviso de rolagem.
        if (sugerido) estado = Estado.FEED
        if (estado == Estado.CONVERSA) {
            // O nome de quem enviou pode aparecer um instante depois do vídeo.
            val inicio = abertoEm ?: agora.also { abertoEm = it }
            if (mostraRemetente) estado = Estado.UM_VIDEO_LIBERADO
            else if (agora - inicio < TOLERANCIA_MS) return Decisao.AGUARDAR
        }
        // Continua liberado mesmo se comentários ou teclado cobrirem o nome do remetente.
        return if (estado == Estado.UM_VIDEO_LIBERADO) Decisao.LIBERAR else Decisao.BLOQUEAR
    }

    companion object {
        const val TOLERANCIA_MS = 1500L
    }
}
