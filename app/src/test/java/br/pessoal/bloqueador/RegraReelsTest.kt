package br.pessoal.bloqueador

import br.pessoal.bloqueador.RegraReels.Decisao.AGUARDAR
import br.pessoal.bloqueador.RegraReels.Decisao.BLOQUEAR
import br.pessoal.bloqueador.RegraReels.Decisao.LIBERAR
import org.junit.Assert.assertEquals
import org.junit.Test

class RegraReelsTest {
    private val regra = RegraReels()

    @Test fun `aba Reels, feed e Explorar bloqueiam`() {
        assertEquals(BLOQUEAR, regra.viuReel(false, 0))
        regra.viuTelaPrincipal()
        assertEquals(BLOQUEAR, regra.viuReel(false, 10))
    }

    @Test fun `reel de amigo libera, inclusive com o nome coberto`() {
        regra.viuConversa()
        regra.mudouDeVideo(0)
        assertEquals(LIBERAR, regra.viuReel(true, 0))
        assertEquals(LIBERAR, regra.viuReel(false, 60_000))
    }

    @Test fun `espera o nome carregar, mas nao para sempre`() {
        regra.viuConversa()
        assertEquals(AGUARDAR, regra.viuReel(false, 1000))
        assertEquals(LIBERAR, regra.viuReel(true, 1500))
        regra.viuConversa()
        assertEquals(AGUARDAR, regra.viuReel(false, 5000))
        assertEquals(BLOQUEAR, regra.viuReel(false, 6500))
    }

    @Test fun `deslizar bloqueia, mesmo se o proximo tambem for de amigo ou se voltar`() {
        regra.viuConversa()
        regra.viuReel(true, 0)
        regra.mudouDeVideo(1)
        assertEquals(BLOQUEAR, regra.viuReel(true, 100))
        regra.mudouDeVideo(0)
        assertEquals(BLOQUEAR, regra.viuReel(true, 200))
    }

    @Test fun `depois de bloquear, abrir de novo pela conversa libera`() {
        regra.viuConversa()
        regra.viuReel(true, 0)
        regra.mudouDeVideo(1)
        regra.viuConversa()
        assertEquals(LIBERAR, regra.viuReel(true, 9000))
    }

    @Test fun `liberacao nao vale para a aba Reels depois`() {
        regra.viuConversa()
        regra.viuReel(true, 0)
        regra.viuTelaPrincipal()
        assertEquals(BLOQUEAR, regra.viuReel(false, 9000))
    }

    @Test fun `video sugerido bloqueia sem depender da rolagem`() {
        regra.viuConversa()
        assertEquals(LIBERAR, regra.viuReel(true, 0))
        assertEquals(BLOQUEAR, regra.viuReel(false, 900, sugerido = true))
        regra.viuConversa()
        assertEquals(BLOQUEAR, regra.viuReel(false, 2000, sugerido = true))
    }

    @Test fun `Seguindo libera um video, e deslizar bloqueia`() {
        regra.viuSeguindo()
        assertEquals(LIBERAR, regra.viuReel(false, 0))
        regra.mudouDeVideo(1)
        assertEquals(BLOQUEAR, regra.viuReel(false, 5000))
        regra.viuSeguindo()
        assertEquals(LIBERAR, regra.viuReel(false, 9000))
        regra.viuTelaPrincipal()
        assertEquals(BLOQUEAR, regra.viuReel(false, 9999))
    }

    @Test fun `proprio perfil libera o video tocado, em qualquer posicao`() {
        regra.viuPerfilProprio()
        regra.mudouDeVideo(3)
        assertEquals(LIBERAR, regra.viuReel(false, 0))
        regra.mudouDeVideo(4)
        assertEquals(BLOQUEAR, regra.viuReel(false, 500))
        regra.viuPerfilProprio()
        assertEquals(LIBERAR, regra.viuReel(false, 900))
    }

    @Test fun `sair do proprio perfil volta a bloquear`() {
        regra.viuPerfilProprio()
        regra.mudouDeVideo(3)
        regra.viuTelaPrincipal()
        assertEquals(BLOQUEAR, regra.viuReel(false, 0))
        regra.viuSeguindo()
        regra.mudouDeVideo(1)
        assertEquals(BLOQUEAR, regra.viuReel(false, 0))
    }
}
