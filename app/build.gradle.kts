import java.util.Base64
import java.io.File
plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
tasks.register("decodeBrandAssets") { doLast {
 val out = File(projectDir, "src/main/res/drawable-nodpi"); out.mkdirs()
 val b64 = File(projectDir, "../brand/logo.jpg.b64")
 if (b64.exists()) File(out, "logo.jpg").writeBytes(Base64.getMimeDecoder().decode(b64.readText()))
 val about = File(projectDir, "../brand/about.png.b64")
 if (about.exists()) File(out, "about.png").writeBytes(Base64.getMimeDecoder().decode(about.readText()))
}}
tasks.named("preBuild") { dependsOn("decodeBrandAssets") }
android { namespace="com.sadhin.store"; compileSdk=34
 defaultConfig { applicationId="com.sadhin.store"; minSdk=26; targetSdk=34; versionCode=1; versionName="1.0" }
 buildTypes { release { isMinifyEnabled=false } }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" } }
dependencies { implementation("androidx.core:core-ktx:1.12.0"); implementation("com.google.zxing:core:3.5.3") }
