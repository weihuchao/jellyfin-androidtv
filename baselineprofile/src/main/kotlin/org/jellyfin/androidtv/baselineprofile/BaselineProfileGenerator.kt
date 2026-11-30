package org.jellyfin.androidtv.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test

/**
 * Generates the Baseline Profile for the release build of the app.
 *
 * The critical journey is the cold start into the home screen, followed by scrolling through the
 * first rows so row binding and card composition end up in the profile as well.
 *
 * The target device must have the app installed and signed in once, so this journey reaches the
 * home screen directly.
 */
class BaselineProfileGenerator {

	@get:Rule
	val rule = BaselineProfileRule()

	@Test
	fun generate() = rule.collect(
		packageName = "org.jellyfin.androidtv",
		includeInStartupProfile = true,
	) {
		pressHome()
		startActivityAndWait()

		// Wait until the home rows are loaded
		device.wait(Until.hasObject(By.text("Continue watching")), 20_000)

		// Scroll down and back up through the rows
		repeat(3) {
			device.pressDPadDown()
			device.waitForIdle(1_000)
		}
		repeat(3) {
			device.pressDPadUp()
			device.waitForIdle(1_000)
		}
	}
}
