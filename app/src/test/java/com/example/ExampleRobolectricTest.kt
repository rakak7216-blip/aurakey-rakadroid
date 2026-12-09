package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.KeyboardLayer
import com.example.data.repository.KeymapRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AuraKey", appName)
    }

    @Test
    fun `load English and Bengali JSON keymaps`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = KeymapRepository(context)
        val layouts = repo.loadAvailableLayouts()

        assertTrue(layouts.any { it.id == "en_qwerty" })
        assertTrue(layouts.any { it.id == "bn_provat" })

        layouts.forEach { layout ->
            assertTrue("${layout.id} missing default layer", layout.layers.containsKey(KeyboardLayer.DEFAULT.key))
            assertTrue("${layout.id} missing shift layer", layout.layers.containsKey(KeyboardLayer.SHIFT.key))
            assertTrue("${layout.id} missing symbols layer", layout.layers.containsKey(KeyboardLayer.SYMBOLS.key))
            assertTrue("${layout.id} missing symbols_ext layer", layout.layers.containsKey(KeyboardLayer.SYMBOLS_EXT.key))
        }
    }
}
