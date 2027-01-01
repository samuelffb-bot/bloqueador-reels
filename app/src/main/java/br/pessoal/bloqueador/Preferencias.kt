package br.pessoal.bloqueador

import android.content.Context

class Preferencias(contexto: Context) {
    private val dados = contexto.getSharedPreferences("bloqueios", Context.MODE_PRIVATE)

    fun ligado(alvo: Alvo) = dados.getBoolean(alvo.chave, true)

    var travarFeed: Boolean
        get() = dados.getBoolean("travar_feed", true)
        set(ligado) = dados.edit().putBoolean("travar_feed", ligado).apply()

    fun definir(alvo: Alvo, ligado: Boolean) =
        dados.edit().putBoolean(alvo.chave, ligado).apply()
}
