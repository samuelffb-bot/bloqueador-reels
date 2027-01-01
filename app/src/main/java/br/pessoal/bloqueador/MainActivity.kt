package br.pessoal.bloqueador

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(estadoSalvo: Bundle?) {
        super.onCreate(estadoSalvo)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.configuracoes).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        configurar(findViewById(R.id.shorts), Alvo.SHORTS)
        configurar(findViewById(R.id.reels), Alvo.REELS)

        val preferencias = Preferencias(this)
        findViewById<Switch>(R.id.travar_feed).apply {
            isSaveEnabled = false
            isChecked = preferencias.travarFeed
            setOnCheckedChangeListener { _, ligado -> preferencias.travarFeed = ligado }
        }
    }

    override fun onResume() {
        super.onResume()
        findViewById<TextView>(R.id.estado).setText(
            if (servicoLigado()) R.string.servico_ligado else R.string.servico_desligado
        )
    }

    private fun configurar(chave: Switch, alvo: Alvo) {
        val preferencias = Preferencias(this)
        chave.isSaveEnabled = false
        if (!alvo.disponivel) {
            chave.isEnabled = false
            chave.text = getString(R.string.ainda_nao_disponivel, chave.text)
            return
        }
        chave.isChecked = preferencias.ligado(alvo)
        chave.setOnCheckedChangeListener { _, ligado -> preferencias.definir(alvo, ligado) }
    }

    private fun servicoLigado(): Boolean =
        getSystemService(AccessibilityManager::class.java)
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { it.resolveInfo.serviceInfo.packageName == packageName }
}
