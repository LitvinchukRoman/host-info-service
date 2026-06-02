# host-info-service

Невеликий веб-сервіс на Jakarta Servlet (Gradle, Kotlin DSL, WAR), що віддає
інформацію про хост, JVM та метадані збірки. Проєкт демонструє **власний
Gradle-плагін** і **ad-hoc task** у `build.gradle.kts`.

## Структура

```
host-info-service/
├── settings.gradle.kts          # includeBuild("build-logic")
├── build.gradle.kts             # застосунок + task `listEndpoints`
├── build-logic/                 # окремий build з власним плагіном
│   ├── build.gradle.kts         # java-gradle-plugin
│   └── src/main/java/com/litvinchuk/gradle/buildmetadata/
│       ├── BuildMetadataPlugin.java
│       ├── BuildMetadataExtension.java
│       ├── GenerateBuildMetadataTask.java   # task #1
│       └── PrintBuildMetadataTask.java       # task #2
├── src/main/java/com/litvinchuk/hostinfo/
│   ├── SystemInfoServlet.java   # /system
│   ├── NameServlet.java         # /name
│   └── VersionServlet.java      # /version (читає метадані з classpath)
├── src/main/webapp/WEB-INF/web.xml
└── Dockerfile
```

## Власний плагін: `com.litvinchuk.build-metadata`

Лежить в окремому included build `build-logic` і застосовується в застосунку
за своїм `id`. Реєструє **два task'и**:

| Task | Що робить |
|---|---|
| `generateBuildMetadata` | Генерує `build-metadata.properties` (версія, git-коміт, гілка, час збірки, JDK, користувач). Файл кладеться в ресурси, що генеруються, і **автоматично потрапляє всередину WAR**. |
| `printBuildMetadata` | Читає згенерований файл і друкує метадані в консоль (залежить від `generateBuildMetadata`). |

Реальний кейс: застосунок читає цей файл у рантаймі на ендпоінті `/version`,
тож на проді одразу видно, який коміт/версію задеплоєно. `printBuildMetadata`
зручний у CI-логах.

Плагін акуратно інтегрується в lifecycle: `processResources` робиться залежним
від генерації, а каталог з метаданими додається в `main` source set — тому при
`./gradlew build` файл генерується й пакується сам, без ручних кроків.

Налаштовується блоком у `build.gradle.kts`:

```kotlin
buildMetadata {
    applicationName = "Host Info Service"
}
```

## Ad-hoc task у `build.gradle.kts`: `listEndpoints`

Сканує `src/main/java` на `@WebServlet("...")` і друкує мапу
`URL -> сервлет`. Реальний кейс: швидкий огляд "API" сервера та перевірка,
що маршрути не задубльовані.

## Команди

```bash
# зібрати WAR (генерація метаданих + пакування — автоматично)
./gradlew build

# згенерувати та вивести метадані збірки
./gradlew printBuildMetadata

# перелік HTTP-ендпоінтів
./gradlew listEndpoints
```

Артефакт: `build/libs/host-info-service.war`.
Ендпоінти: `/system`, `/name`, `/version`.
