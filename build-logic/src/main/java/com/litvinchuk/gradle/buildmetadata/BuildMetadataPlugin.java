package com.litvinchuk.gradle.buildmetadata;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.provider.Provider;
import org.gradle.api.file.Directory;
import org.gradle.api.tasks.SourceSetContainer;
import org.gradle.api.tasks.TaskProvider;

/**
 * Власний Gradle-плагін: реєструє два task'и для роботи з метаданими збірки.
 *
 * <ul>
 *   <li>{@code generateBuildMetadata} — генерує build-metadata.properties;</li>
 *   <li>{@code printBuildMetadata} — друкує згенеровані метадані в консоль.</li>
 * </ul>
 *
 * <p>Якщо в проєкті застосовано плагін {@code java}, згенерований файл
 * додається до головних ресурсів, тож опиняється всередині WAR/JAR і
 * доступний застосунку в рантаймі.</p>
 */
public class BuildMetadataPlugin implements Plugin<Project> {

    public static final String GENERATE_TASK = "generateBuildMetadata";
    public static final String PRINT_TASK = "printBuildMetadata";
    private static final String GROUP = "build metadata";

    @Override
    public void apply(Project project) {
        BuildMetadataExtension extension = project.getExtensions()
                .create("buildMetadata", BuildMetadataExtension.class);
        extension.getApplicationName().convention(project.getName());
        extension.getOutputFileName().convention("build-metadata.properties");

        Provider<Directory> outputDir = project.getLayout().getBuildDirectory()
                .dir("generated/build-metadata/resources");

        TaskProvider<GenerateBuildMetadataTask> generate = project.getTasks()
                .register(GENERATE_TASK, GenerateBuildMetadataTask.class, task -> {
                    task.setGroup(GROUP);
                    task.setDescription("Генерує build-metadata.properties (версія, git-коміт, час збірки).");
                    task.getApplicationName().set(extension.getApplicationName());
                    task.getProjectVersion().set(
                            project.provider(() -> String.valueOf(project.getVersion())));
                    task.getOutputFileName().set(extension.getOutputFileName());
                    task.getProjectDir().set(project.getLayout().getProjectDirectory());
                    task.getOutputDirectory().set(outputDir);
                });

        project.getTasks().register(PRINT_TASK, PrintBuildMetadataTask.class, task -> {
            task.setGroup(GROUP);
            task.setDescription("Друкує згенеровані метадані збірки в консоль.");
            task.getMetadataFile().set(
                    generate.flatMap(g -> g.getOutputDirectory().file(g.getOutputFileName())));
        });

        // Якщо це Java-проєкт — підшиваємо згенерований каталог у main-ресурси,
        // щоб файл потрапив у WAR, і гарантуємо, що processResources спочатку
        // запустить генерацію.
        project.getPlugins().withId("java", plugin -> {
            SourceSetContainer sourceSets =
                    project.getExtensions().getByType(SourceSetContainer.class);
            sourceSets.named("main", main -> main.getResources().srcDir(outputDir));
            project.getTasks().named("processResources", task -> task.dependsOn(generate));
        });
    }
}
