package br.pessoal.bloqueador

/**
 * Único lugar com os identificadores de tela do Instagram e do YouTube.
 * Podem mudar quando esses apps atualizam.
 *
 * Só entram aqui IDs vistos num aparelho (ver Inspetor, na versão debug).
 * Lista vazia = esse bloqueio ainda não faz nada.
 */
enum class Alvo(val pacote: String, val chave: String, val idsDaTela: List<String>) {
    SHORTS(
        pacote = "com.google.android.youtube",
        chave = "bloquear_shorts",
        // Visto no YouTube 20.10.41 (emulador, Android 16).
        idsDaTela = listOf("com.google.android.youtube:id/reel_recycler"),
    ),
    REELS(
        pacote = "com.instagram.android",
        chave = "bloquear_reels",
        // Vistos no Instagram 460.0.0.45.74 (Android 16).
        idsDaTela = listOf(IdsInstagram.REELS),
    );

    val disponivel get() = idsDaTela.isNotEmpty()
}

object IdsInstagram {
    /** Lista de Reels em tela cheia, igual na aba Reels, no feed, no Explorar e na conversa. */
    const val REELS = "com.instagram.android:id/clips_viewer_view_pager"

    /** Nome de quem enviou: só aparece no Reel recebido por mensagem. */
    const val REMETENTE = "com.instagram.android:id/sender_username_or_fullname"

    /** Título dos vídeos que vêm depois do Reel recebido por mensagem. */
    const val SUGERIDO = "com.instagram.android:id/suggested_title"

    /** Título no topo de telas como o feed "Seguindo". */
    const val TITULO = "com.instagram.android:id/action_bar_title"
    val TITULOS_SEGUINDO = setOf("seguindo", "following")

    /** Aba atual aparece selecionada, menos a do Início, que nem sempre é marcada. */
    val OUTRAS_ABAS = listOf("clips_tab", "direct_tab", "search_tab", "profile_tab")
        .map { "com.instagram.android:id/$it" }

    /** Lista do feed (o mesmo ID é usado em outras telas). */
    const val LISTA = "android:id/list"
    const val CABECALHO_DO_POST = "com.instagram.android:id/row_feed_profile_header"
    const val BOTOES_DO_POST = "com.instagram.android:id/row_feed_view_group_buttons"
    const val BOTAO_VOLTAR = "com.instagram.android:id/action_bar_button_back"

    /** Botão de criar: só existe no próprio perfil. */
    const val CRIAR_NO_PERFIL = "com.instagram.android:id/profile_header_create_button"

    /** Botão de seguir: só existe no perfil dos outros. */
    const val SEGUIR_NO_PERFIL = "com.instagram.android:id/profile_header_follow_button"
    const val ABA_PERFIL = "com.instagram.android:id/profile_tab"
    const val GRADES_DO_PERFIL = "com.instagram.android:id/profile_tab_layout"

    /** Mensagens de uma conversa aberta. */
    const val CONVERSA = "com.instagram.android:id/direct_thread_lazy_column_host"

    /** Botão Início da barra de baixo: indica que saiu da conversa. */
    const val BARRA_PRINCIPAL = "com.instagram.android:id/feed_tab"
}
