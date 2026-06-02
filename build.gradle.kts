plugins {
    java
    war
    id("com.litvinchuk.build-metadata")
}

group = "com.litvinchuk"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("jakarta.servlet:jakarta.servlet-api:6.0.0")
}

// Стабільне імʼя артефакту (без версії в назві) — зручно для Dockerfile.
tasks.war {
    archiveFileName.set("host-info-service.war")
}

// Налаштування власного плагіна.
buildMetadata {
    applicationName = "Host Info Service"
}

// ---------------------------------------------------------------------------
// Завдання #2: щонайменше один task безпосередньо в build.gradle.kts.
//
// listEndpoints — сканує сирці на наявність @WebServlet("...") і друкує мапу
// HTTP-ендпоінтів (URL -> сервлет). Корисно як швидкий огляд "API" сервера
// та як перевірка в CI, що маршрути не задубльовані.
// ---------------------------------------------------------------------------
tasks.register("listEndpoints") {
    group = "documentation"
    description = "Перелічує HTTP-ендпоінти, оголошені через @WebServlet."

    val sourceDir = layout.projectDirectory.dir("src/main/java")
    inputs.dir(sourceDir).withPropertyName("sources").optional(true)

    doLast {
        val root = sourceDir.asFile
        if (!root.exists()) {
            logger.lifecycle("Сирці не знайдено: $root")
            return@doLast
        }
        val annotation = Regex("""@WebServlet\(\s*"([^"]+)"\s*\)""")
        val classDecl = Regex("""class\s+([A-Za-z_]\w*)""")

        val endpoints = mutableListOf<Pair<String, String>>()
        root.walkTopDown()
            .filter { it.isFile && it.extension == "java" }
            .forEach { file ->
                val text = file.readText()
                val url = annotation.find(text)?.groupValues?.get(1)
                if (url != null) {
                    val cls = classDecl.find(text)?.groupValues?.get(1) ?: file.nameWithoutExtension
                    endpoints.add(url to cls)
                }
            }

        if (endpoints.isEmpty()) {
            logger.lifecycle("@WebServlet-ендпоінтів не знайдено.")
        } else {
            logger.lifecycle("Знайдено ${endpoints.size} ендпоінт(и):")
            endpoints.sortedBy { it.first }.forEach { (url, cls) ->
                logger.lifecycle("  %-14s -> %s".format(url, cls))
            }
        }
    }
}
