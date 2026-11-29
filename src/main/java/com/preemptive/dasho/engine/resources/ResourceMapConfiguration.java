package com.preemptive.dasho.engine.resources;

import com.preemptive.dasho.annotations.NonNull;
import java.io.File;
import java.util.Collections;
import java.util.List;

public final class ResourceMapConfiguration {
    private final List<File> classes;
    private final List<File> resources;
    private final List<File> sources;
    private final List<File> libraries;
    private final File outputDirectory;

    public ResourceMapConfiguration(@NonNull List<File> param1, @NonNull List<File> param2, @NonNull List<File> param3, @NonNull List<File> param4, @NonNull File param5) {
        this.classes = Collections.unmodifiableList(param1);
        this.resources = Collections.unmodifiableList(param2);
        this.sources = Collections.unmodifiableList(param3);
        this.libraries = Collections.unmodifiableList(param4);
        this.outputDirectory = param5;
    }

    public List<File> getClasses() {
        return this.classes;
    }

    public List<File> getResources() {
        return this.resources;
    }

    public List<File> getSources() {
        return this.sources;
    }

    public List<File> getLibraries() {
        return this.libraries;
    }

    public File getOutputDirectory() {
        return this.outputDirectory;
    }
}
