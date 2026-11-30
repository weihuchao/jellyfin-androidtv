// Generator module for the Baseline Profile of :app.
//
// Generation runs as an instrumented test against the release build of the app, on a rooted or
// userdebug emulator (API 33+ also works without root):
//
//   ./gradlew :app:generateReleaseBaselineProfile
//
// The emulator must have the app installed and signed in once, so the critical journey lands on
// the home screen directly. The generated profile is merged into the release build automatically.
plugins {
	id("com.android.test")
	alias(libs.plugins.baselineprofile)
}

android {
	namespace = "org.jellyfin.androidtv.baselineprofile"
	compileSdk = libs.versions.android.compileSdk.get().toInt()

	defaultConfig {
		minSdk = libs.versions.android.minSdk.get().toInt()
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
	}

	targetProjectPath = ":app"
}

dependencies {
	implementation(libs.androidx.benchmark.macro.junit4)
	implementation(libs.androidx.uiautomator)
	implementation(libs.junit4)
}
