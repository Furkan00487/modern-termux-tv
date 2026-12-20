package com.termux.baselineprofile

import android.content.ComponentName
import android.content.Intent
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generateStartup() {
        rule.collect(
            packageName = PACKAGE_NAME,
            includeInStartupProfile = true,
        ) {
            pressHome()
            startActivityAndWait()
            device.waitForIdle()
        }
    }

    @Test
    fun generateUserJourneys() {
        rule.collect(
            packageName = PACKAGE_NAME,
            includeInStartupProfile = false,
        ) {
            pressHome()
            startActivityAndWait()
            device.waitForIdle()

            val width = device.displayWidth
            val height = device.displayHeight
            val centerY = height / 2

            // Open and dismiss the TV Compose navigation drawer.
            device.swipe(8, centerY, (width * 0.72f).toInt(), centerY, 15)
            device.waitForIdle()
            device.pressBack()
            device.waitForIdle()

            // TV Settings screen (Compose for TV): walk across Debugging -> I/O -> View -> About.
            startActivityAndWait(settingsIntent())
            device.waitForIdle()
            repeat(3) {
                device.pressDPadDown()
                device.waitForIdle()
                device.pressDPadCenter()
                device.waitForIdle()
            }

            // Scroll the About detail pane.
            val rightPaneX = (width * 0.72f).toInt()
            device.swipe(rightPaneX, (height * 0.78f).toInt(), rightPaneX, (height * 0.25f).toInt(), 20)
            device.waitForIdle()
            device.pressBack()
            device.waitForIdle()
        }
    }

    private fun settingsIntent(): Intent = Intent().apply {
        component = ComponentName(PACKAGE_NAME, SETTINGS_ACTIVITY)
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }

    private companion object {
        const val PACKAGE_NAME = "com.termux"
        const val SETTINGS_ACTIVITY = "com.termux.app.activities.SettingsActivity"
    }
}
