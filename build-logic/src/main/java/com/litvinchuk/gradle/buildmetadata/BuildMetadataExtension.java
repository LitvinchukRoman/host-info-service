package com.litvinchuk.gradle.buildmetadata;

import org.gradle.api.provider.Property;

/**
 * Налаштування плагіна {@code com.litvinchuk.build-metadata}.
 *
 * <p>Доступне у build-скрипті як блок {@code buildMetadata { ... }}.</p>
 */
public abstract class BuildMetadataExtension {

    /** Людиночитна назва застосунку, що потрапляє в метадані. */
    public abstract Property<String> getApplicationName();

    /** Імʼя файлу, у який пишуться метадані (за замовчуванням build-metadata.properties). */
    public abstract Property<String> getOutputFileName();
}
