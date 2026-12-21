plugins {
    alias(libs.plugins.androidApplication)
    id("com.google.gms.google-services")
    id("com.google.firebase.firebase-perf")
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "com.example.goodlink"
    compileSdk = 36

    defaultConfig {
        // R1: id definitivo para a Play (pacotes com.example são recusados). O namespace do código continua com.example.goodlink.
        applicationId = "io.github.igoredusilva.goodlink"
        minSdk = 28
        //noinspection OldTargetApi
        targetSdk = 36
        versionCode = 4
        versionName = "1.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("boolean", "USE_FIREBASE_EMULATOR", "false")
    }

    signingConfigs {
        create("debugFile") {
            storeFile = file("$rootDir/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }

        // R2: chave de upload fora do Git. Caminho e senhas vêm de ~/.gradle/gradle.properties
        // (ou variáveis de ambiente com o mesmo nome). Sem elas, o build de release fica sem assinatura.
        val uploadStore = providers.gradleProperty("GOODLINK_UPLOAD_STORE_FILE")
            .orElse(providers.environmentVariable("GOODLINK_UPLOAD_STORE_FILE")).orNull
        if (uploadStore != null) {
            create("release") {
                storeFile = file(uploadStore)
                storePassword = providers.gradleProperty("GOODLINK_UPLOAD_STORE_PASSWORD")
                    .orElse(providers.environmentVariable("GOODLINK_UPLOAD_STORE_PASSWORD")).get()
                keyAlias = providers.gradleProperty("GOODLINK_UPLOAD_KEY_ALIAS")
                    .orElse(providers.environmentVariable("GOODLINK_UPLOAD_KEY_ALIAS")).get()
                keyPassword = providers.gradleProperty("GOODLINK_UPLOAD_KEY_PASSWORD")
                    .orElse(providers.environmentVariable("GOODLINK_UPLOAD_KEY_PASSWORD")).get()
            }
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
            // T5: cobertura (JaCoCo) dos testes unitários: ./gradlew createDebugUnitTestCoverageReport
            enableUnitTestCoverage = true
            // P3: com -Pgoodlink.useEmulator=true o debug usa o Firebase Emulator (Firestore 8080, Auth 9099)
            // em 127.0.0.1 — no celular, via "adb reverse". Sem a flag, usa o Firebase real.
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR",
                (providers.gradleProperty("goodlink.useEmulator").orNull == "true").toString())
        }

        getByName("release") {
            // R5: R8 encolhe e ofusca o código e remove recursos não usados.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    // T4: o Lint barra erros novos; os avisos antigos ficam registrados no baseline para limpeza gradual.
    lint {
        baseline = file("lint-baseline.xml")
        abortOnError = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.legacy.support.v4)
    implementation(libs.recyclerview)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.androidx.datastore.preferences.core)
    testImplementation(libs.junit)
    testImplementation(libs.mockito.core)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.androidx.test.rules)
    implementation(platform(libs.google.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.google.firebase.crashlytics)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.ui.auth)
    implementation(libs.play.services.auth)
    implementation(libs.appcompat)
    implementation(libs.play.services.base)
    implementation(libs.emoji2)
    implementation(libs.androidx.emoji2.bundled)
    implementation(libs.play.services.base)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.firebase.perf)
    implementation(libs.firebase.appdistribution.api)
    implementation(libs.firebase.appdistribution)
    implementation(libs.firebase.appcheck.playintegrity)
    // S6: provedor de debug do App Check só no build de debug (o release usa Play Integrity).
    debugImplementation(libs.firebase.appcheck.debug)
}