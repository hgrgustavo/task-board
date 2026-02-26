plugins {
    application
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(libs.junit.jupiter)

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation(libs.guava)
    implementation("org.liquibase:liquibase-core:5.0.1")
	implementation("org.postgresql:postgresql:42.7.10")    
	implementation("org.projectlombok:lombok:1.18.42")
    
    annotationProcessor("org.projectlombok:lombok:1.18.42")
    compileOnly("org.projectlombok:lombok:1.18.32")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

application {
    mainClass = "one.digitalinnovation.App"
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
