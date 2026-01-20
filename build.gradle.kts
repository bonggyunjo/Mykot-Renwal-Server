plugins {
    id("java")
    id("org.springframework.boot") version "3.5.6"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.diffplug.spotless") version "7.0.2"
    id("org.springdoc.openapi-gradle-plugin") version "1.9.0"
}

group = "com.mrpd"
version = "0.0.1-SNAPSHOT"
description = "Demo project for Spring Boot"

// ... build.gradle.kts 파일의 openApi 블록 ...

openApi {
    outputDir.set(layout.buildDirectory.dir("api-spec"))
    outputFileName.set("openapi.json")
    customBootRun {
        args.add("--spring.profiles.active=test")

        args.add("--custom.jwt.secretKey=c3ByaW5nLWJvb3Qtc2VjdXJpdHktand0LWdlbmVyYXRlLXNlY3JldC1rZXktYmFzZTY0LWVuY29kZWQtZm9yLXRlc3Rpbmc=")
        args.add("--custom.accessToken.expirationSeconds=3600")

        args.add("--spring.mail.host=localhost")
        args.add("--spring.mail.port=25")
        args.add("--spring.mail.username=test")
        args.add("--spring.mail.password=test")
        args.add("--spring.mail.properties.mail.smtp.auth=true")
        args.add("--spring.mail.properties.mail.smtp.starttls.enable=true")
        args.add("--spring.mail.properties.mail.smtp.starttls.required=true")
        args.add("--spring.mail.properties.mail.smtp.connectiontimeout=5000")
        args.add("--spring.mail.properties.mail.smtp.timeout=5000")
        args.add("--spring.mail.properties.mail.smtp.writetimeout=5000")
        args.add("--spring.mail.properties.mail.smtp.ssl.enable=false")
        args.add("--spring.mail.properties.mail.smtp.ssl.trust=localhost")
    }
}

spotless {
    java {
        target("src/**/*.java")
        googleJavaFormat().aosp()
        importOrder()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-security") // security
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-client")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("ognl:ognl:3.2.21")

    // redis
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.springframework.session:spring-session-data-redis")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // Lombok
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    // 개발 및 실행환경 관련
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // DB
    runtimeOnly("com.mysql:mysql-connector-j")
    runtimeOnly("com.h2database:h2")

    // Test
    testImplementation("org.springframework.boot:spring-boot-starter-test")
//    testImplementation("org.testcontainers:mysql:1.19.3")
    testImplementation("org.testcontainers:junit-jupiter:1.19.3")
    testImplementation("org.springframework.security:spring-security-test")

    // OpenAPI
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6")

    // JSON 처리
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("com.google.code.gson:gson")

    // JWT
    implementation("io.jsonwebtoken:jjwt-api:0.11.5")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.11.5")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.11.5")

    // AWS
    implementation(platform("software.amazon.awssdk:bom:2.24.0"))
    implementation("software.amazon.awssdk:s3")

    // MapStruct ( Entity Dto 변환 )
    implementation("org.mapstruct:mapstruct:1.5.5.Final")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.5.5.Final")

    // Lombok MapStruct 바인딩
    annotationProcessor ("org.projectlombok:lombok-mapstruct-binding:0.2.0")
}

tasks.test {
    useJUnitPlatform()
}
