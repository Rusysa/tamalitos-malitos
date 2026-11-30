package com.tamalitos.malitos

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class)
internal class UiAppearanceTest : ComposeUiHarness() {
    @Before fun resetAppearance() {
        RuntimeEnvironment.getApplication().getSharedPreferences("appearance", Context.MODE_PRIVATE).edit().clear().commit()
    }
    @After fun clearAppearance() = resetAppearance()

    @Test fun selectedDarkModeSurvivesActivityRecreation() {
        launch()
        assertEquals(AppearanceMode.SYSTEM, activity.appearance)
        compose.onNodeWithContentDescription("Cambiar apariencia").activate()
        compose.onNodeWithText("Modo oscuro").activate()
        assertEquals(AppearanceMode.DARK, activity.appearance)
        assertEquals(AppearanceMode.DARK, AppearancePreferences.read(activity))
        compose.onNodeWithText("Listo").activate()
        rotate()
        assertEquals(AppearanceMode.DARK, activity.appearance)
        compose.onNodeWithContentDescription("Cambiar apariencia").activate()
        compose.onNodeWithText("Seguir el sistema").activate()
        assertEquals(AppearanceMode.SYSTEM, AppearancePreferences.read(activity))
    }

    @Test fun unknownPreferenceFallsBackToSystem() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("appearance", Context.MODE_PRIVATE).edit().putString("mode", "obsolete").commit()
        assertEquals(AppearanceMode.SYSTEM, AppearancePreferences.read(context))
    }

    @Test fun automaticDensityUsesWindowSizeAndCanBeOverridden() {
        assertTrue(DensityMode.AUTO.isCompact(360, 720))
        assertTrue(DensityMode.AUTO.isCompact(720, 360))
        assertFalse(DensityMode.AUTO.isCompact(1000, 600))
        assertTrue(DensityMode.COMPACT.isCompact(1000, 600))
        assertTrue(DensityMode.EXTRA_COMPACT.isCompact(1000, 600))
        assertFalse(DensityMode.COMFORTABLE.isCompact(360, 720))
    }

    @Test @Config(qualifiers = "w1000dp-h600dp-land")
    fun compactDensityChangesActualPageSpacingOnTabletAndSurvivesRecreation() {
        launch(); navigate("Respaldo")
        val title = compose.onNodeWithText("Respaldo y restauración")
        val before = title.fetchSemanticsNode().boundsInRoot.left
        assertEquals(DensityMode.AUTO, activity.densityMode)
        compose.onNodeWithContentDescription("Cambiar apariencia").activate()
        compose.onNodeWithText("Compacta", substring = false).performScrollTo().activate()
        compose.onNodeWithText("Listo").activate()
        assertTrue(title.fetchSemanticsNode().boundsInRoot.left < before)
        compose.onNodeWithTag("navigation-rail").assertExists()
        rotate()
        assertEquals(DensityMode.COMPACT, activity.densityMode)
    }

    @Test @Config(qualifiers = "w540dp-h620dp-port")
    fun extraCompactShowsMoreCustomersWithoutSwitchingToTabletNavigation() {
        launch()
        (1..12).forEach { activity.store.saveCustomer(Customer(name = "Persona %02d".format(it))) }
        navigate("Clientes")
        val names = compose.onAllNodes(hasText("Persona ", substring = true) and !hasText("Ver cliente:", substring = true))
        fun visibleNames() = names.fetchSemanticsNodes().count { !it.boundsInRoot.isEmpty }
        val before = visibleNames()
        assertTrue(before > 0)
        compose.onNodeWithContentDescription("Cambiar apariencia").activate()
        compose.onNodeWithText("Muy compacta").performScrollTo().activate()
        compose.onNodeWithText("Listo").activate()
        assertEquals(DensityMode.EXTRA_COMPACT, activity.densityMode)
        val after = visibleNames()
        assertTrue("Visible records should increase on the same window: $before → $after", after > before)
        compose.onNodeWithTag("navigation-bottom").assertExists()
        compose.onNodeWithTag("navigation-rail").assertDoesNotExist()
        compose.onNodeWithText("Persona 01").activate()
        compose.onNodeWithText("Editar cliente").assertExists()
        rotate()
        assertEquals(DensityMode.EXTRA_COMPACT, activity.densityMode)
    }
}
