plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "br.pessoal.bloqueador"
    compileSdk = 36

    defaultConfig {
        applicationId = "br.pessoal.bloqueador"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.0"
    }
    buildTypes {
        release {
            // Uso pessoal: a mesma chave da versão de teste permite atualizar sem desinstalar.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    testImplementation("junit:junit:4.13.2")
}
