package com.example.drivingcompanion

import android.app.Instrumentation
import android.app.UiAutomation
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo

/** Historical runner name. Verifies automatic capture, not toggles; never in the production APK. */
class SpectrumButtonProbe : Instrumentation() {
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        start()
    }

    override fun onStart() {
        val results = Bundle()
        val code = try {
            startActivitySync(
                Intent(Intent.ACTION_MAIN)
                    .setClassName(targetContext.packageName, MainActivity::class.java.name)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
            waitForIdleSync()
            val automation = requireNotNull(getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)) {
                "UiAutomation indisponível"
            }
            // Existing user permission is a prerequisite; the probe never grants it.
            waitForText(automation, "Captura digital ativa")
            assertNoToggles(automation)
            clickText(automation, "Música")
            waitForText(automation, "MÚSICA")
            assertNoToggles(automation)
            results.putString("spectrumAutomatic", "PASS: início automático na Home; sem controles de ativar/desativar na Home/Música")
            0
        } catch (failure: Throwable) {
            results.putString("spectrumAutomatic", "FAIL: ${failure.javaClass.simpleName}: ${failure.message}")
            1
        }
        finish(code, results)
    }

    private fun assertNoToggles(automation: UiAutomation) {
        listOf("Desativar", "Ativar espectro digital").forEach {
            check(findText(automation, it) == null) { "Controle removido ainda presente: $it" }
        }
    }

    private fun waitForText(automation: UiAutomation, exactText: String) {
        repeat(20) {
            if (findText(automation, exactText) != null) return
            SystemClock.sleep(250)
        }
        error("Texto não apareceu: $exactText")
    }

    private fun clickText(automation: UiAutomation, exactText: String) {
        var node = requireNotNull(findText(automation, exactText)) { "Botão ausente: $exactText" }
        while (!node.isClickable) {
            node = requireNotNull(node.parent) { "Sem ancestral clicável: $exactText" }
        }
        check(node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) { "Clique rejeitado: $exactText" }
    }

    private fun findText(automation: UiAutomation, exactText: String): AccessibilityNodeInfo? {
        val root = automation.rootInActiveWindow ?: return null
        if (root.packageName?.toString() != targetContext.packageName) return null
        return root.findAccessibilityNodeInfosByText(exactText)
            .firstOrNull { it.text?.toString() == exactText }
    }
}
