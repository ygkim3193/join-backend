
import java.nio.charset.StandardCharsets

import org.asciidoctor.gradle.jvm.AsciidoctorTask
import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
	java
	id("org.springframework.boot") version "3.5.6"
	id("io.spring.dependency-management") version "1.1.7"
    id("org.asciidoctor.jvm.convert") version "4.0.5"
    id("nu.studer.jooq") version "10.1.1"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"
description = "join-backend"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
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

val asciidoctor: Configuration by configurations.creating
val sourceSets: SourceSetContainer by project
val jjwtVersion = "0.13.0"
var jooqVersion = "3.20.5"

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.security:spring-security-core")
	implementation("org.springframework.boot:spring-boot-starter-oauth2-client")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.apache.commons:commons-lang3")

    //jjwt
    implementation("io.jsonwebtoken:jjwt-api:$jjwtVersion")
    implementation("io.jsonwebtoken:jjwt-impl:$jjwtVersion")
    implementation("io.jsonwebtoken:jjwt-jackson:$jjwtVersion")

    //jooq
    implementation("org.springframework.boot:spring-boot-starter-jooq")
    implementation("org.jooq:jooq-jpa-extensions:$jooqVersion")
    jooqGenerator("org.jooq:jooq:$jooqVersion")
    jooqGenerator("org.jooq:jooq-meta:$jooqVersion")
    jooqGenerator("org.jooq:jooq-codegen:$jooqVersion")
    jooqGenerator("com.h2database:h2")
    jooqGenerator(files("src/main/resources"))

    developmentOnly("org.springframework.boot:spring-boot-devtools")
	runtimeOnly("com.h2database:h2")
    compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.security:spring-security-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Spring REST Docs
    testImplementation("org.springframework.restdocs:spring-restdocs-mockmvc")
    asciidoctor("org.springframework.restdocs:spring-restdocs-asciidoctor")
}

val snippetsDir by extra { file("build/generated-snippets") }

// 1. 문서 복사 태스크 정의
val copyDocs by tasks.registering(Copy::class) {
    // Asciidoctor의 기본 출력 경로에서 복사
    from("build/docs/asciidoc")
    into("build/resources/main/static/docs")
}

tasks.named<Test>("test") {
    outputs.dir(snippetsDir)
    useJUnitPlatform()
    finalizedBy("asciidoctor")
}

// 3. Asciidoctor 태스크 설정 (HTML 변환)
tasks.named<AsciidoctorTask>("asciidoctor") {
    dependsOn(tasks.test)

    // 💡 필수: ADoc 문서 소스 디렉토리 지정
    sourceDir("src/docs/asciidoc")

    // 💡 필수: 스니펫 경로를 속성으로 전달
    setAttributes(
        mapOf(
            "snippets" to snippetsDir.toString(),
            "encoding" to "UTF-8"
        )
    )

    inputs.dir(snippetsDir)
    baseDirFollowsSourceFile()

    // HTML 생성이 완료된 후 복사 실행 (유지)
    finalizedBy(copyDocs)
}

// 4. BootJar 태스크 설정 (문서 포함)
tasks.named<BootJar>("bootJar").configure {
    dependsOn(tasks.asciidoctor)
}

jooq {
    edition.set(nu.studer.gradle.jooq.JooqEdition.OSS)
    configurations {
        create("main") {
            jooqConfiguration.apply<org.jooq.meta.jaxb.Configuration> {
                jdbc.apply {
                    driver = "org.h2.Driver"
                    url = "jdbc:h2:tcp://localhost/~/member;DB_CLOSE_DELAY=-1"
                    user = "sa"
                    password = ""
                }
                generator.apply {
                    name = "org.jooq.codegen.JavaGenerator" // java 코드 생성
                    database.apply {
                        name = "org.jooq.meta.h2.H2Database"
//                        inputSchema = "MEMBER" // H2 기본 스키마
                        forcedTypes = listOf(
                            org.jooq.meta.jaxb.ForcedType().apply {
                                name = "VARCHAR" // DB 타입
                                includeExpression = "MEMBERS\\.ROLE"  // 테이블.컬럼
                                userType = "com.example.joinbackend.domain.member.constants.Role"
                                converter = "org.jooq.impl.EnumConverter"
                            }
                        )

                    }
                    generate.apply {
                        isDaos = true
                        isPojos = true
                        isImmutablePojos = false
                    }
                    target.apply {
                        packageName = "com.example.joinbackend.jooq"
                    }
                }
            }
        }
    }
}