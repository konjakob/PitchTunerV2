package de.envire.jwankel.pitchtuner.screenshots

import android.Manifest
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import de.envire.jwankel.pitchtuner.MainActivity
import de.envire.jwankel.pitchtuner.UserSettingActivity
import org.junit.BeforeClass
import org.junit.ClassRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import tools.fastlane.screengrab.Screengrab
import tools.fastlane.screengrab.UiAutomatorScreenshotStrategy
import tools.fastlane.screengrab.locale.LocaleTestRule

/**
 * Takes the Play Store screenshots. Run with `fastlane screenshots`.
 *
 * The emulator's microphone is silent, so the tests show a fixed pitch through
 * MainActivity.showNoteForScreenshot() instead of real audio.
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {

    companion object {
        @ClassRule
        @JvmField
        val localeTestRule = LocaleTestRule()

        @BeforeClass
        @JvmStatic
        fun setUpScreengrab() {
            Screengrab.setDefaultScreenshotStrategy(UiAutomatorScreenshotStrategy())
        }

        /** Time for the needle animation (300 ms) and the note bar to settle. */
        private const val SETTLE_MS = 1000L
    }

    @get:Rule
    val permissionRule: GrantPermissionRule =
        GrantPermissionRule.grant(Manifest.permission.RECORD_AUDIO)

    @Test
    fun tunerInTune() {
        // A4 played 6 cents sharp: all five rings, green centre
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.showNoteForScreenshot(441.5f) }
            Thread.sleep(SETTLE_MS)
            Screengrab.screenshot("01_tuner_in_tune")
        }
    }

    @Test
    fun tunerFlat() {
        // G3 about 36 cents flat: needle left, two rings
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.showNoteForScreenshot(192.0f) }
            Thread.sleep(SETTLE_MS)
            Screengrab.screenshot("02_tuner_flat")
        }
    }

    @Test
    fun settings() {
        ActivityScenario.launch(UserSettingActivity::class.java).use {
            Thread.sleep(SETTLE_MS)
            Screengrab.screenshot("03_settings")
        }
    }
}
