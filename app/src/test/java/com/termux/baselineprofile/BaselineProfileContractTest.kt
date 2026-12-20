package com.termux.baselineprofile

import com.termux.app.activities.SettingsActivity
import com.termux.shared.termux.TermuxConstants
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies that literal identifiers duplicated in `:baselineprofile` stay aligned with `:app`,
 * since AGP prohibits `com.android.test` modules from depending on their target application module.
 */
class BaselineProfileContractTest {

    @Test
    fun generatorConstantsMatchAppContracts() {
        val generator = resolveRepoFile(
            "baselineprofile/src/main/java/com/termux/baselineprofile/BaselineProfileGenerator.kt",
        ).readText()
        val constants = parseStringConstants(generator)

        assertEquals(TermuxConstants.TERMUX_PACKAGE_NAME, constants["PACKAGE_NAME"])
        assertEquals(SettingsActivity::class.java.name, constants["SETTINGS_ACTIVITY"])

        val layoutXml = resolveRepoFile("app/src/main/res/layout/activity_termux.xml").readText()
        assertTrue(
            "Expected drawer layout id in activity_termux.xml",
            layoutXml.contains("android:id=\"@+id/${constants["DRAWER_LAYOUT_ID"]}\""),
        )
        assertTrue(
            "Expected drawer content id in activity_termux.xml",
            layoutXml.contains("android:id=\"@+id/${constants["DRAWER_CONTENT_ID"]}\""),
        )
    }

    private fun parseStringConstants(source: String): Map<String, String> {
        val regex = Regex("""const\s+val\s+(\w+)\s*=\s*"([^"]+)"""")
        return regex.findAll(source).associate { match ->
            match.groupValues[1] to match.groupValues[2]
        }
    }

    private fun resolveRepoFile(relativePath: String): File {
        val fromAppModule = File("../$relativePath")
        if (fromAppModule.isFile) return fromAppModule
        val fromRoot = File(relativePath)
        check(fromRoot.isFile) { "Could not locate $relativePath from ${File(".").absolutePath}" }
        return fromRoot
    }
}
