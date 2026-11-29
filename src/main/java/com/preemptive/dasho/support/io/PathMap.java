package com.preemptive.dasho.support.io;

import com.preemptive.dasho.annotations.NonNull;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class PathMap {
    private final List<Entry> entries;
    private final List<Dependency> dependencies;
    private final List<File> assets;
    private final List<File> resources;
    public Boolean runtimeJars;
    private final Boolean isLibrary;

    public PathMap(@NonNull List<Entry> param1, @NonNull List<Dependency> param2, @NonNull List<File> param3, @NonNull List<File> param4, @NonNull Boolean param5, Boolean param6) {
        this.entries = Collections.unmodifiableList(new ArrayList<Entry>(param1));
        this.dependencies = Collections.unmodifiableList(new ArrayList<Dependency>(param2));
        this.assets = Collections.unmodifiableList(param3);
        this.resources = Collections.unmodifiableList(param4);
        this.runtimeJars = param5;
        this.isLibrary = param6;
    }

    public List<Entry> getEntries() {
        return this.entries;
    }

    public List<Dependency> getDependencies() {
        return this.dependencies;
    }

    public List<File> getAssets() {
        return this.assets;
    }

    public List<File> getResources() {
        return this.resources;
    }

    public Boolean getRuntimeJars() {
        return this.runtimeJars;
    }

    public static final class Dependency {
        private final String path;
        private final String name;
        private final Set<String> scopes;

        public Dependency(String param1, String param2, Set<String> param3) {
            this.path = param1;
            this.name = param2;
            this.scopes = param3;
        }

        public String getPath() {
            return this.path;
        }

        public String getName() {
            return this.name;
        }

        public Set<String> getScopes() {
            return this.scopes;
        }

        public boolean equals(Object param1) {
            if (this == param1) {
                return true;
            }
            if (param1 == null) return false;
            if (this.getClass() != param1.getClass()) {
                return false;
            }
            Dependency v2 = (Dependency)param1;
            if (!Objects.equals(this.path, v2.path)) return false;
            if (Objects.equals(this.name, v2.name)) return true;
            return false;
        }

        public int hashCode() {
            return Objects.hash(this.path, this.name);
        }
    }

    public static final class Entry {
        private final String input;
        private final String output;
        private final String name;
        private final Set<String> scopes;

        public Entry(String param1, String param2, String param3, Set<String> param4) {
            this.input = param1;
            this.output = param2;
            this.name = param3;
            this.scopes = param4;
        }

        public String getInput() {
            return this.input;
        }

        public String getOutput() {
            return this.output;
        }

        public String getName() {
            return this.name;
        }

        public Set<String> getScopes() {
            return this.scopes;
        }

        public boolean equals(Object param1) {
            if (this == param1) {
                return true;
            }
            if (param1 == null) return false;
            if (this.getClass() != param1.getClass()) {
                return false;
            }
            Entry v2 = (Entry)param1;
            if (!Objects.equals(this.input, v2.input)) return false;
            if (!Objects.equals(this.output, v2.output)) return false;
            if (Objects.equals(this.name, v2.name)) return true;
            return false;
        }

        public int hashCode() {
            return Objects.hash(this.input, this.output, this.name);
        }

        public String toString() {
            return "input: " + this.input + "\noutput: " + this.output + "\nname:" + this.name;
        }
    }
}
