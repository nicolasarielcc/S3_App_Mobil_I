package com.nicolasariel.pizzeria

import android.app.Activity
import android.content.Intent
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.nicolasariel.pizzeria.servicio.SeguimientoPedidosService
import org.robolectric.Robolectric
import org.robolectric.android.controller.ServiceController
import org.robolectric.Shadows.shadowOf

/** Utilidades compartidas por las pruebas de UI de Compose. */
internal inline fun <reified A : Activity> lanzar(
    compose: ComposeTestRule,
    intent: Intent? = null
): ActivityScenario<A> {
    val escenario = if (intent == null) ActivityScenario.launch(A::class.java) else ActivityScenario.launch(intent)
    compose.waitForIdle()
    return escenario
}

/** Intent que la Activity inició con su último `startActivity` (o `null`). */
internal fun <A : Activity> ActivityScenario<A>.siguienteIntent(): Intent? {
    var intent: Intent? = null
    onActivity { intent = shadowOf(it).nextStartedActivity }
    return intent
}

/** Desplaza una lista perezosa hasta el elemento con la etiqueta dada y lo devuelve. */
internal fun ComposeTestRule.irA(lista: String, etiqueta: String): SemanticsNodeInteraction {
    onNodeWithTag(lista).performScrollToNode(hasTestTag(etiqueta))
    waitForIdle()
    return onNodeWithTag(etiqueta)
}

/** Comprueba que la tarjeta con la etiqueta dada contiene (en algún descendiente) cada texto indicado. */
internal fun ComposeTestRule.assertTarjetaContiene(etiqueta: String, vararg textos: String) {
    textos.forEach { texto ->
        onNode(hasTestTag(etiqueta) and hasAnyDescendant(hasText(texto, substring = true))).assertExists(
            "La tarjeta '$etiqueta' no contiene el texto '$texto'"
        )
    }
}

/** Crea e inicia el Service real (onCreate + onStartCommand); quien lo use debe llamar a `destroy()`. */
internal fun iniciarServicioReal(): ServiceController<SeguimientoPedidosService> {
    val contexto = ApplicationProvider.getApplicationContext<Context>()
    return Robolectric
        .buildService(SeguimientoPedidosService::class.java, Intent(contexto, SeguimientoPedidosService::class.java))
        .create()
        .startCommand(0, 1)
}
