package com.preemptive.dasho;

import com.preemptive.dasho.EntryPoint;
import com.preemptive.dasho.ReflectiveMethodRegistry;
import java.util.HashSet;
import java.util.Set;

public class FeatureOptions {
    private String name;
    private Set<String> features;
    private ReflectiveMethodRegistry profile;
    private boolean allowAll;
    private boolean strictMode;
    private boolean includeHidden;
    private boolean recursive;

    public FeatureOptions(String param1, boolean param2, ReflectiveMethodRegistry param3, boolean param4, String param5, boolean param6, boolean param7) {
        this.name = param1;
        this.strictMode = param2;
        this.profile = param3;
        this.allowAll = param4;
        this.recursive = param7;
        this.features = new HashSet<String>();
        this.includeHidden = param6;
        EntryPoint.parseEntryPoints(this.features, param5);
    }

    public String getName() {
        return this.name;
    }

    public boolean isAllowAll() {
        return this.allowAll;
    }

    public boolean isIncludeHidden() {
        return this.includeHidden;
    }

    public boolean isRecursive() {
        return this.recursive;
    }

    public boolean hasFeature(String param1) {
        return this.features.contains(param1);
    }

    public boolean hasFeatures() {
        return this.features.size() > 0;
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    public boolean equals(Object param1) {
        return this.name.equals(((FeatureOptions)param1).name);
    }

    public ReflectiveMethodRegistry getProfile() {
        return this.profile;
    }
}

