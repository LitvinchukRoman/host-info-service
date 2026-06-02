package com.litvinchuk.gradle.buildmetadata;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.TaskAction;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Task №2 плагіна: читає згенерований файл метаданих і друкує його в консоль.
 *
 * <p>Залежить від {@code generateBuildMetadata}, тому його можна запускати сам
 * по собі — Gradle спочатку згенерує файл, потім виведе вміст. Зручно в CI,
 * щоб бачити в логах, який саме коміт/версію зібрали.</p>
 */
public abstract class PrintBuildMetadataTask extends DefaultTask {

    @InputFile
    public abstract RegularFileProperty getMetadataFile();

    @TaskAction
    public void printMetadata() throws IOException {
        Path file = getMetadataFile().get().getAsFile().toPath();
        Properties props = new Properties();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            props.load(r);
        }
        getLogger().lifecycle("==== Build metadata ({}) ====", file.getFileName());
        props.stringPropertyNames().stream().sorted().forEach(key ->
                getLogger().lifecycle("  {} = {}", key, props.getProperty(key)));
    }
}
