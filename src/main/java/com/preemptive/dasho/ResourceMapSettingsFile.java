package com.preemptive.dasho;

import com.preemptive.dasho.ClasspathConfiguration;
import com.preemptive.dasho.GradleBuildParser;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.SemanticVersion;
import com.preemptive.exception.JsonParserException;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public class ResourceMapSettingsFile
extends GradleBuildParser {
    private static final SemanticVersion RESOURCE_MAP_FORMAT = new SemanticVersion(1, 0);
    private File resourceMapFile;
    private List<File> fullVariantAssets;
    private List<File> fullVariantResources;

    public ResourceMapSettingsFile() {
        super("resource map", RESOURCE_MAP_FORMAT);
    }

    public ClasspathConfiguration parse(Reader param1) throws IOException {
        JsonReader v10 = new JsonReader(param1);
        this.readSourceSets(v10);
        if (this.runtimeJars == null) throw new JsonParserException(ResourceMapSettingsFile.getNestedProperty((String)"resource map", (String)"sourceSets resources"));
        if (this.runtimeJars.isEmpty()) {
            throw new JsonParserException(ResourceMapSettingsFile.getNestedProperty((String)"resource map", (String)"sourceSets resources"));
        }
        if (this.dependencies == null) throw new JsonParserException(ResourceMapSettingsFile.getNestedProperty((String)"resource map", (String)"sourceSets assets"));
        if (this.dependencies.isEmpty()) {
            throw new JsonParserException(ResourceMapSettingsFile.getNestedProperty((String)"resource map", (String)"sourceSets assets"));
        }
        if (this.fullVariantResources == null) throw new JsonParserException(ResourceMapSettingsFile.getNestedProperty((String)"resource map", (String)"fullVariant resources"));
        if (this.fullVariantResources.isEmpty()) {
            throw new JsonParserException(ResourceMapSettingsFile.getNestedProperty((String)"resource map", (String)"fullVariant resources"));
        }
        if (this.fullVariantAssets == null) throw new JsonParserException(ResourceMapSettingsFile.getNestedProperty((String)"resource map", (String)"fullVariant assets"));
        if (this.fullVariantAssets.isEmpty()) {
            throw new JsonParserException(ResourceMapSettingsFile.getNestedProperty((String)"resource map", (String)"fullVariant assets"));
        }
        if (this.resourceMapFile != null) return new ClasspathConfiguration(this.dependencies, this.runtimeJars, this.fullVariantAssets, this.fullVariantResources, this.resourceMapFile);
        throw new JsonParserException(ResourceMapSettingsFile.getNestedProperty((String)"resource map", (String)"output"));
    }

    @Override
    public boolean acceptsFileName() {
        if (RESOURCE_MAP_FORMAT.compareTo(this.sourceSets) == 0) return false;
        return true;
    }

    @Override
    public boolean parseSection(String param1, JsonReader param2) throws IOException {
        int v3 = -1;
        switch (param1.hashCode()) {
            case -907847946: {
                if (param1.equals("fullVariant")) {
                    v3 = 0;
                }
            }
            default: {
                break;
            }
            case -1005512447: {
                if (!param1.equals("output")) break;
                v3 = 1;
            }
        }
        switch (v3) {
            case 1: {
                if (this.resourceMapFile == null) {
                    this.resourceMapFile = new File(param2.nextString());
                    return true;
                }
                throw new JsonParserException(ResourceMapSettingsFile.getProperty((String)"resource map", (String)"output"));
            }
            default: {
                return false;
            }
            case 0: 
        }
        this.readResources(param2);
        return true;
    }

    private final void readResources(JsonReader param1) throws IOException {
        if (this.fullVariantAssets != null && this.fullVariantResources != null) {
            throw new JsonParserException(ResourceMapSettingsFile.getProperty((String)"resource map", (String)"fullVariant"));
        }
        param1.beginObject();
        while (true) {
            String v2;
            if (param1.hasNext()) {
                v2 = param1.nextName();
                if ("resources".equals(v2)) {
                    this.readAssets(param1);
                    continue;
                }
            } else {
                param1.endObject();
                if (this.fullVariantResources == null) throw new JsonParserException("Resource map fullVariant" + " resources missing.");
                if (this.fullVariantResources.size() != 0) {
                    if (this.fullVariantAssets == null) throw new JsonParserException("Resource map fullVariant" + " assets missing.");
                    if (this.fullVariantAssets.size() != 0) return;
                    throw new JsonParserException("Resource map fullVariant" + " assets missing.");
                }
                throw new JsonParserException("Resource map fullVariant" + " resources missing.");
            }
            if (!"assets".equals(v2)) throw new JsonParserException(ResourceMapSettingsFile.getRawProperty((String)"resource map fullVariant", (String)v2));
            this.readSourceSets(param1);
        }
    }

    private final void readAssets(JsonReader param1) throws IOException {
        if (this.fullVariantResources != null) {
            throw new JsonParserException(ResourceMapSettingsFile.getProperty((String)"resource map fullVariant", (String)"resources"));
        }
        this.fullVariantResources = new ArrayList<File>();
        while (param1.hasNext()) {
            this.fullVariantResources.add(new File(param1.nextString()));
        }
    }

    private final void readSourceSets(JsonReader param1) throws IOException {
        if (this.fullVariantAssets != null) {
            throw new JsonParserException(ResourceMapSettingsFile.getProperty((String)"resource map fullVariant", (String)"assets"));
        }
        this.fullVariantAssets = new ArrayList<File>();
        while (param1.hasNext()) {
            this.fullVariantAssets.add(new File(param1.nextString()));
        }
    }
}

