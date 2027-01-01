package br.pessoal.bloqueador

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TravaFeedTest {
    private fun subiu(botoes: List<Int>, cabecalhos: List<Int>) =
        LimiteDoFeed.proximaSubiu(botoes, cabecalhos, limite = 1500)

    @Test fun `fim da primeira publicacao pode ser visto`() {
        assertFalse(subiu(listOf(1400), emptyList()))
        assertFalse(subiu(listOf(1400), listOf(1700)))
    }

    @Test fun `trava quando a segunda publicacao sobe`() {
        assertTrue(subiu(listOf(900), listOf(1100)))
        assertTrue(subiu(listOf(300, 1900), listOf(500)))
    }

    @Test fun `cabecalho da propria primeira publicacao nao trava`() {
        assertFalse(subiu(listOf(1700), listOf(150)))
        assertFalse(subiu(emptyList(), listOf(150)))
    }
}
