import org.gradle.api.logging.Logger
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.math.BigInteger
import java.net.HttpURLConnection
import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.Base64
import java.util.regex.Pattern
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.androidx.baselineprofile)
}

// The packageVariant defines the bootstrap variant that will be included in the app APK.
// This must be supported by com.termux.shared.termux.TermuxBootstrap.PackageVariant or app will
// crash at startup.
// Bootstrap of a different variant must not be manually installed by the user after app installation
// by replacing $PREFIX since app code is dependant on the variant used to build the APK.
// Currently supported values are: [ "apt-android-7" "apt-android-5" ]
val packageVariant = System.getenv("TERMUX_PACKAGE_VARIANT") ?: "apt-android-7" // Default: "apt-android-7"
val bootstrapMinSdk = if (packageVariant == "apt-android-5") 21 else 24
val bootstrapMinRelease = if (packageVariant == "apt-android-5") "5.0" else "7.0"
val bootstrapMaxSdk = if (packageVariant == "apt-android-5") 23 else 0
val bootstrapMaxRelease = if (packageVariant == "apt-android-5") "6.0" else ""

extra["packageVariant"] = packageVariant
extra["bootstrapMinSdk"] = bootstrapMinSdk
extra["bootstrapMinRelease"] = bootstrapMinRelease
extra["bootstrapMaxSdk"] = bootstrapMaxSdk
extra["bootstrapMaxRelease"] = bootstrapMaxRelease

val appVersionName = System.getenv("TERMUX_APP_VERSION_NAME") ?: ""
val splitAPKsForDebugBuilds = System.getenv("TERMUX_SPLIT_APKS_FOR_DEBUG_BUILDS") ?: "1"
val splitAPKsForReleaseBuilds = System.getenv("TERMUX_SPLIT_APKS_FOR_RELEASE_BUILDS") ?: "1"
val includeX64 = System.getenv("TERMUX_BASELINE_PROFILE_X86_64") == "1"
val targetAbis = if (includeX64) {
    listOf("arm64-v8a", "armeabi-v7a", "x86_64")
} else {
    listOf("arm64-v8a", "armeabi-v7a")
}

android {
    namespace = "com.termux"

    compileSdk {
        version = release(providers.gradleProperty("compileSdkVersion").get().toInt()) {
            minorApiLevel = providers.gradleProperty("compileSdkMinorVersion").get().toInt()
        }
    }
    ndkVersion = System.getenv("JITPACK_NDK_VERSION") ?: providers.gradleProperty("ndkVersion").get()

    defaultConfig {
        minSdk = providers.gradleProperty("minSdkVersion").get().toInt()
        targetSdk = providers.gradleProperty("targetSdkVersion").get().toInt()
        versionCode = 194
        versionName = "0.131.8"

        if (appVersionName.isNotEmpty()) versionName = appVersionName
        validateVersionName(versionName!!)

        applicationId = "com.termux"

        buildConfigField("String", "TERMUX_PACKAGE_VARIANT", "\"$packageVariant\"") // Used by TermuxApplication class
        buildConfigField("int", "TERMUX_APP__BOOTSTRAP_MIN_SDK", "$bootstrapMinSdk")
        buildConfigField("String", "TERMUX_APP__BOOTSTRAP_MIN_RELEASE", "\"$bootstrapMinRelease\"")
        buildConfigField("int", "TERMUX_APP__BOOTSTRAP_MAX_SDK", "$bootstrapMaxSdk")
        buildConfigField("String", "TERMUX_APP__BOOTSTRAP_MAX_RELEASE", "\"$bootstrapMaxRelease\"")

        manifestPlaceholders["TERMUX_PACKAGE_NAME"] = "com.termux"
        manifestPlaceholders["TERMUX_APP_NAME"] = "Modern Termux"
        manifestPlaceholders["TERMUX_API_APP_NAME"] = "Termux:API"
        manifestPlaceholders["TERMUX_BOOT_APP_NAME"] = "Termux:Boot"
        manifestPlaceholders["TERMUX_FLOAT_APP_NAME"] = "Termux:Float"
        manifestPlaceholders["TERMUX_STYLING_APP_NAME"] = "Termux:Styling"
        manifestPlaceholders["TERMUX_TASKER_APP_NAME"] = "Termux:Tasker"
        manifestPlaceholders["TERMUX_WIDGET_APP_NAME"] = "Termux:Widget"

        externalNativeBuild {
            ndkBuild {
                cFlags.addAll(
                    listOf("-std=c11", "-Wall", "-Wextra", "-Werror", "-Os", "-fno-stack-protector", "-Wl,--gc-sections"),
                )
                abiFilters.addAll(targetAbis)
            }
        }

        splits {
            abi {
                isEnable = (
                    (gradle.startParameter.taskNames.any { it.contains("Debug") } && splitAPKsForDebugBuilds == "1") ||
                        (gradle.startParameter.taskNames.any { it.contains("Release") } && splitAPKsForReleaseBuilds == "1")
                    )
                reset()
                include(*targetAbis.toTypedArray())
                isUniversalApk = false
            }
        }
    }

    signingConfigs {
        create("release") {
            val ksBase64 = System.getenv("KEYSTORE_BASE64")
            val ksPass = System.getenv("KEYSTORE_PASSWORD")
            val ksAlias = System.getenv("KEYSTORE_ALIAS")
            if (!ksBase64.isNullOrEmpty() && !ksPass.isNullOrEmpty() && !ksAlias.isNullOrEmpty()) {
                val ksFile = File(rootProject.projectDir, ".signing/release.p12")
                if (!ksFile.exists()) {
                    ksFile.parentFile.mkdirs()
                    ksFile.writeBytes(Base64.getMimeDecoder().decode(ksBase64))
                }
                storeFile = ksFile
                storePassword = ksPass
                keyAlias = ksAlias
                keyPassword = ksPass
            }
        }
    }

    buildTypes {
        getByName("release") {
            if (signingConfigs.getByName("release").storeFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }

        getByName("debug") {
        }
    }

    compileOptions {
        // Flag to enable support for the new language APIs
        isCoreLibraryDesugaringEnabled = true

        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    externalNativeBuild {
        ndkBuild {
            path = file("src/main/cpp/Android.mk")
        }
    }

    lint {
        disable.add("ProtectedPermissions")
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }
}

baselineProfile {
    dexLayoutOptimization = true
}

dependencies {
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.drawerlayout)
    implementation(libs.androidx.viewpager)
    implementation(libs.material)

    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    testImplementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.androidx.tv.material)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.androidx.compose.ui.test.junit4)

    implementation(libs.guava.android)
    implementation(libs.listenablefuture)

    implementation(project(":terminal-view"))
    implementation(project(":termux-shared"))
    baselineProfile(project(":baselineprofile"))

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    coreLibraryDesugaring(libs.desugar.jdk.libs.nio)
}

tasks.register("versionName") {
    doLast {
        print(android.defaultConfig.versionName)
    }
}

fun validateVersionName(versionName: String) {
    // https://semver.org/spec/v2.0.0.html#is-there-a-suggested-regular-expression-regex-to-check-a-semver-string
    // ^(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)(?:-((?:0|[1-9]\d*|\d*[a-zA-Z-][0-9a-zA-Z-]*)(?:\.(?:0|[1-9]\d*|\d*[a-zA-Z-][0-9a-zA-Z-]*))*))?(?:\+([0-9a-zA-Z-]+(?:\.[0-9a-zA-Z-]+)*))?$
    val semverRegex = "^(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)(?:-((?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*)(?:\\.(?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*))*))?(?:\\+([0-9a-zA-Z-]+(?:\\.[0-9a-zA-Z-]+)*))?$"
    if (!Pattern.matches(semverRegex, versionName)) {
        throw GradleException("The versionName '$versionName' is not a valid version as per semantic version '2.0.0' spec in the format 'major.minor.patch(-prerelease)(+buildmetadata)'. https://semver.org/spec/v2.0.0.html.")
    }
}

fun fetchVerifiedMkshBinary(appProjectDir: File, buildLogger: Logger, arch: String): ByteArray {
    val debChecksum = when (arch) {
        "aarch64" -> "856a21c1ce59485ae362b3517f513815e23d672fd9284516dd851b279d1afcdf"
        "arm" -> "a20d953e5e523508954be836036297d009e9e50bb62569453201236b76346616"
        "x86_64" -> "7ccd683c4589fd6a8f5b6d41aa51f40f499d5632b4b151aac4fe0a6712433790"
        else -> throw GradleException("Unsupported arch for mksh package: $arch")
    }

    val cacheDir = File(appProjectDir, "src/main/cpp/.mksh-cache")
    cacheDir.mkdirs()
    val debFile = File(cacheDir, "mksh_59c-5_$arch.deb")
    val debUrl = "https://packages-cf.termux.dev/apt/termux-main/pool/main/m/mksh/mksh_59c-5_$arch.deb"

    val digest = MessageDigest.getInstance("SHA-256")
    fun verifyFile(f: File): Boolean {
        if (!f.exists()) return false
        digest.reset()
        val buffer = ByteArray(8192)
        f.inputStream().use { input ->
            var readBytes: Int
            while (input.read(buffer).also { readBytes = it } >= 0) {
                digest.update(buffer, 0, readBytes)
            }
        }
        val actual = BigInteger(1, digest.digest()).toString(16).padStart(64, '0')
        return actual == debChecksum
    }

    if (!verifyFile(debFile)) {
        debFile.delete()
        buildLogger.quiet("Downloading $debUrl ...")
        val conn = (URI(debUrl).toURL().openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
        }
        conn.getInputStream().use { input ->
            debFile.outputStream().use { out ->
                input.copyTo(out)
            }
        }
        if (!verifyFile(debFile)) {
            debFile.delete()
            throw GradleException("Wrong SHA-256 checksum for $debUrl")
        }
    }

    val binFile = File(cacheDir, "mksh-$arch")
    val proc = ProcessBuilder(
        "sh",
        "-c",
        "dpkg-deb --fsys-tarfile \"${'$'}1\" | tar -xOf - ./data/data/com.termux/files/usr/bin/mksh > \"${'$'}2\"",
        "sh",
        debFile.absolutePath,
        binFile.absolutePath,
    )
        .redirectErrorStream(true)
        .start()
    val procOut = proc.inputStream.bufferedReader().use { it.readText() }
    val exitCode = proc.waitFor()
    if (exitCode != 0 || !binFile.exists() || binFile.length() == 0L) {
        throw GradleException("Failed to extract mksh for $arch (exit=$exitCode): $procOut")
    }

    val mkshBytes = binFile.readBytes()
    if (mkshBytes.size < 4 || mkshBytes[0] != 0x7f.toByte() || mkshBytes[1] != 'E'.code.toByte() ||
        mkshBytes[2] != 'L'.code.toByte() || mkshBytes[3] != 'F'.code.toByte()
    ) {
        throw GradleException("Extracted mksh binary for $arch is not a valid ELF executable")
    }
    return mkshBytes
}

fun patchBootstrapMotd(appProjectDir: File, buildLogger: Logger, zipFile: File, arch: String) {
    val tempFile = File(zipFile.parentFile, "${zipFile.name}.motd.tmp")
    val mkshBytes = fetchVerifiedMkshBinary(appProjectDir, buildLogger, arch)

    val trSetupMicrophone = "#!/data/data/com.termux/files/usr/bin/bash\n\n" +
        "if [ \"${'$'}#\" != \"0\" ]; then\n" +
        "\techo 'kullanım: termux-setup-microphone'\n" +
        "\techo 'Mikrofon izninin verildiğinden emin olmak için argümansız çalıştırın'\n" +
        "\texit\n" +
        "fi\n\n" +
        "case \"${'$'}{TERMUX__USER_ID:-}\" in ''|*[!0-9]*|0[0-9]*) TERMUX__USER_ID=0;; esac\n\n" +
        "am broadcast --user \"${'$'}TERMUX__USER_ID\" \\\n" +
        "\t-a \"com.termux.app.request_microphone_permission\" \\\n" +
        "\t \"com.termux\" > /dev/null\n"

    val trMotd = "\u001B[1;34m╔════════════════════════════════════════════════════════╗\n" +
        "║              MODERN TERMUX'A HOŞ GELDİN!               ║\n" +
        "╚════════════════════════════════════════════════════════╝\u001B[0m\n\n" +
        " Paket aramak için:          \u001B[1;32mpkg search <sorgu>\u001B[0m\n" +
        " Paket kurmak için:          \u001B[1;32mpkg install <paket>\u001B[0m\n" +
        " Paketleri güncellemek için: \u001B[1;32mpkg upgrade\u001B[0m\n" +
        " Sistem bilgisi:             \u001B[1;32mtermux-info\u001B[0m\n\n" +
        " Topluluk & Destek: https://github.com/Furkan00487/modern-termux-tv\n\n"

    val trSetupStorage = "#!/data/data/com.termux/files/usr/bin/bash\n\n" +
        "if [ \"${'$'}#\" != \"0\" ]; then\n" +
        "\techo 'kullanım: termux-setup-storage'\n" +
        "\techo 'Depolama izninin verildiğinden ve ${'$'}HOME/storage altında sembolik'\n" +
        "\techo 'bağlantıların hazır olduğundan emin olmak için argümansız çalıştırın'\n" +
        "\texit\n" +
        "fi\n\n" +
        "if [ -d \"/data/data/com.termux/files/home/storage\" ]; then\n" +
        "\tcat <<- EOF\n\n" +
        "\t'~/storage' dizini zaten mevcut görünüyor.\n" +
        "\tBu betik, yapısını sıfırdan yeniden oluşturacak ve\n" +
        "\tbağlantısı kopmuş tüm geçersiz dosyaları temizleyecektir.\n" +
        "\tGerçek depolama içeriğiniz KESİNLİKLE SİLİNMEYECEKTİR.\n\n" +
        "\tEOF\n" +
        "\tread -re -p \"Devam etmek istiyor musunuz? (e/h) \" CHOICE\n\n" +
        "\tif ! [[ \"${'$'}{CHOICE}\" =~ ^[eEyY] ]]; then\n" +
        "\t\techo \"Yapılandırma iptal edildi ve '~/storage' dizinine dokunulmadı.\"\n" +
        "\t\texit 1\n" +
        "\tfi\n" +
        "fi\n\n" +
        "case \"${'$'}{TERMUX__USER_ID:-}\" in ''|*[!0-9]*|0[0-9]*) TERMUX__USER_ID=0;; esac\n\n" +
        "am broadcast --user \"${'$'}TERMUX__USER_ID\" \\\n" +
        "\t-a \"com.termux.app.reload_style\" \\\n" +
        "\t--es \"com.termux.app.reload_style\" \"storage\" \\\n" +
        "\t \"com.termux\" > /dev/null\n"

    ZipFile(zipFile).use { zf ->
        ZipOutputStream(BufferedOutputStream(FileOutputStream(tempFile))).use { zos ->
            val entries = zf.entries()
            val buf = ByteArray(8192)
            var hasSetupMicrophone = false
            var hasMksh = false

            while (entries.hasMoreElements()) {
                val entry = entries.nextElement()
                val baos = ByteArrayOutputStream()
                zf.getInputStream(entry).use { input ->
                    var n: Int
                    while (input.read(buf).also { n = it } != -1) {
                        baos.write(buf, 0, n)
                    }
                }
                var data = baos.toByteArray()

                if (!entry.isDirectory && entry.name.endsWith("etc/motd")) {
                    data = trMotd.toByteArray(StandardCharsets.UTF_8)
                } else if (!entry.isDirectory && entry.name.endsWith("bin/termux-setup-storage")) {
                    data = trSetupStorage.toByteArray(StandardCharsets.UTF_8)
                } else if (!entry.isDirectory && entry.name.endsWith("bin/termux-setup-microphone")) {
                    hasSetupMicrophone = true
                    data = trSetupMicrophone.toByteArray(StandardCharsets.UTF_8)
                } else if (!entry.isDirectory && (entry.name == "bin/mksh" || entry.name.endsWith("/bin/mksh"))) {
                    hasMksh = true
                    data = mkshBytes
                }

                val newEntry = ZipEntry(entry.name)
                newEntry.time = entry.time
                zos.putNextEntry(newEntry)
                zos.write(data)
                zos.closeEntry()
            }

            if (!hasSetupMicrophone) {
                zos.putNextEntry(ZipEntry("bin/termux-setup-microphone"))
                zos.write(trSetupMicrophone.toByteArray(StandardCharsets.UTF_8))
                zos.closeEntry()
            }
            if (!hasMksh) {
                zos.putNextEntry(ZipEntry("bin/mksh"))
                zos.write(mkshBytes)
                zos.closeEntry()
            }
        }
    }

    zipFile.delete()
    if (!tempFile.renameTo(zipFile)) {
        throw GradleException("Failed to rename patched bootstrap zip file")
    }
    buildLogger.quiet("Patched bootstrap zip (${zipFile.name}) with custom Turkish MOTD banner, termux-setup-storage, termux-setup-microphone and mksh")
}

fun downloadBootstrap(appProjectDir: File, buildLogger: Logger, arch: String, expectedChecksum: String, version: String) {
    val localUrl = "src/main/cpp/bootstrap-$arch.zip"
    val file = File(appProjectDir, localUrl)
    val patchedMarker = File(appProjectDir, "src/main/cpp/bootstrap-$arch.patched4")
    if (file.exists() && patchedMarker.exists()) {
        return
    }

    val digest = MessageDigest.getInstance("SHA-256")
    if (file.exists()) {
        val buffer = ByteArray(8192)
        FileInputStream(file).use { input ->
            while (true) {
                val readBytes = input.read(buffer)
                if (readBytes < 0) break
                digest.update(buffer, 0, readBytes)
            }
        }
        val checksum = BigInteger(1, digest.digest()).toString(16).padStart(64, '0')
        if (checksum == expectedChecksum) {
            patchBootstrapMotd(appProjectDir, buildLogger, file, arch)
            patchedMarker.writeText("patched")
            return
        } else {
            buildLogger.quiet("Deleting old local file with wrong hash: $localUrl: expected: $expectedChecksum, actual: $checksum")
            file.delete()
            patchedMarker.delete()
        }
    }

    val remoteUrl = "https://github.com/termux/termux-packages/releases/download/bootstrap-$version/bootstrap-$arch.zip"
    buildLogger.quiet("Downloading $remoteUrl ...")

    file.parentFile.mkdirs()
    val connection = (URI(remoteUrl).toURL().openConnection() as HttpURLConnection).apply {
        instanceFollowRedirects = true
    }
    digest.reset()
    DigestInputStream(connection.getInputStream(), digest).use { digestStream ->
        BufferedOutputStream(FileOutputStream(file)).use { out ->
            digestStream.copyTo(out)
        }
    }

    val checksum = BigInteger(1, digest.digest()).toString(16).padStart(64, '0')
    if (checksum != expectedChecksum) {
        file.delete()
        throw GradleException("Wrong checksum for $remoteUrl: expected: $expectedChecksum, actual: $checksum")
    }

    patchBootstrapMotd(appProjectDir, buildLogger, file, arch)
    patchedMarker.writeText("patched")
}

val configuredPackageVariant = packageVariant
val appProjectDir = projectDir

tasks.named<Delete>("clean") {
    doLast {
        fileTree(File(appProjectDir, "src/main/cpp")) {
            include("bootstrap-*")
        }.forEach { it.delete() }
        File(appProjectDir, "src/main/cpp/.mksh-cache").deleteRecursively()
    }
}

val downloadBootstraps = tasks.register("downloadBootstraps") {
    val buildLogger = logger
    doLast {
        when (configuredPackageVariant) {
            "apt-android-7" -> {
                val version = "2026.02.12-r1%2Bapt.android-7"
                downloadBootstrap(appProjectDir, buildLogger, "aarch64", "ea2aeba8819e517db711f8c32369e89e7c52cee73e07930ff91185e1ab93f4f3", version)
                downloadBootstrap(appProjectDir, buildLogger, "arm", "a38f4d3b2f735f83be2bf54eff463e86dc32a3e2f9f861c1557c4378d249c018", version)
                if (includeX64) {
                    downloadBootstrap(appProjectDir, buildLogger, "x86_64", "b7fd0f2e3a4de534be3144f9f91acc768630fc463eaf134ab2e64c545e834f7a", version)
                }
            }

            "apt-android-5" -> {
                val version = "2022.04.28-r6%2B$configuredPackageVariant"
                downloadBootstrap(appProjectDir, buildLogger, "aarch64", "913609d439415c828c5640be1b0561467e539cb1c7080662decaaca2fb4820e7", version)
            }

            else -> throw GradleException("Unsupported TERMUX_PACKAGE_VARIANT \"$configuredPackageVariant\"")
        }
    }
}

afterEvaluate {
    tasks.named("preBuild") {
        dependsOn(downloadBootstraps)
    }
    tasks.configureEach {
        if (name.startsWith("compile") && (name.endsWith("JavaWithJavac") || name.endsWith("Kotlin"))) {
            dependsOn(downloadBootstraps)
        }
    }
}
