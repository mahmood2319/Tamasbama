plugins { id("com.android.application") }
android {
 namespace = "ir.nashrmahi.calls"
 compileSdk = 35
 defaultConfig { applicationId = "ir.nashrmahi.calls"; minSdk = 23; targetSdk = 35; versionCode = 1; versionName = "1.0.0" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}