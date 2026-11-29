package com.preemptive.dasho;

import com.preemptive.dasho.GradleBuildParser;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.PathMap;
import com.preemptive.dasho.SemanticVersion;
import com.preemptive.exception.JsonParserException;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PathMapParser
extends GradleBuildParser {
    private static final SemanticVersion SCHEMA_VERSION = new SemanticVersion(2);
    private static final SemanticVersion LIBRARY_SCHEMA_VERSION = new SemanticVersion(2, 1);
    private List<PathMap.Entry> entries;
    private List<PathMap.Dependency> dependencies;
    private Boolean defaultLibraryFlag;
    private Boolean isLibrary;

    public PathMapParser() {
        super("path map", SCHEMA_VERSION);
    }

    public PathMap parse(Reader param1) throws IOException {
        this.entries = null;
        this.dependencies = null;
        this.defaultLibraryFlag = null;
        this.isLibrary = null;
        this.parseReader(param1);
        if (this.entries == null) throw new JsonParserException("No entries defined in path map.");
        if (this.entries.isEmpty()) {
            throw new JsonParserException("No entries defined in path map.");
        }
        if (this.dependencies == null) throw new JsonParserException("No dependencies defined in path map.");
        if (this.dependencies.isEmpty()) {
            throw new JsonParserException("No dependencies defined in path map.");
        }
        if (this.dependencies == null) {
            this.dependencies = new ArrayList();
        }
        if (this.runtimeJars == null) {
            this.runtimeJars = new ArrayList();
        }
        if (this.defaultLibraryFlag != null) return new PathMap(this.entries, this.dependencies, super.dependencies, this.runtimeJars, this.defaultLibraryFlag, this.isLibrary);
        this.defaultLibraryFlag = this.hasVersion();
        return new PathMap(this.entries, this.dependencies, super.dependencies, this.runtimeJars, this.defaultLibraryFlag, this.isLibrary);
    }

    @Override
    public boolean parseSection(String param1, JsonReader param2) throws IOException {
        int v3 = -1;
        switch (param1.hashCode()) {
            case 503774505: {
                if (!param1.equals("dependencies")) break;
                v3 = 1;
                break;
            }
            case -413569999: {
                if (!param1.equals("isLibrary")) break;
                v3 = 2;
                break;
            }
            case -1591573360: {
                if (!param1.equals("entries")) break;
                v3 = 0;
                break;
            }
        }
        switch (v3) {
            case 1: {
                if (this.dependencies != null) {
                    throw new JsonParserException("Multiple \"dependencies\" blocks defined in path map.");
                }
                this.dependencies = this.parseDependencies(param2);
                return true;
            }
            case 2: {
                this.isLibrary = param2.nextBoolean();
                return true;
            }
            default: {
                return false;
            }
            case 0: 
        }
        if (this.entries == null) {
            this.entries = this.parseEntries(param2);
            return true;
        }
        throw new JsonParserException("Multiple \"entries\" blocks defined in path map.");
    }

    @Override
    public boolean acceptsFileName() {
        return SCHEMA_VERSION.compareTo(this.sourceSets) != 0;
    }

    private final List<PathMap.Entry> parseEntries(JsonReader param1) throws IOException {
        ArrayList<PathMap.Entry> v2 = new ArrayList<PathMap.Entry>();
        param1.beginArray();
        while (param1.hasNext()) {
            v2.add(this.parseEntry(param1));
        }
        param1.endArray();
        return v2;
    }

    private final PathMap.Entry parseEntry(JsonReader param1) throws IOException {
        param1.beginObject();
        String v2 = null;
        String v3 = null;
        String v4 = null;
        Set<String> v5 = null;
        while (param1.hasNext()) {
            String v6 = param1.nextName();
            switch (v6) {
                case "input": {
                    if (v2 != null) {
                        throw new JsonParserException("Path map entry has multiple inputs defined.");
                    }
                    v2 = param1.nextString();
                    break;
                }
                case "output": {
                    if (v3 != null) {
                        throw new JsonParserException("Path map entry has multiple outputs defined.");
                    }
                    v3 = param1.nextString();
                    break;
                }
                case "name": {
                    if (v4 != null) {
                        throw new JsonParserException("Path map entry has multiple names defined.");
                    }
                    v4 = param1.nextString();
                    break;
                }
                case "scopes": {
                    if (v5 != null) {
                        throw new JsonParserException("Path map entry has multiple sets of scopes defined.");
                    }
                    v5 = this.parseScopes(param1);
                    break;
                }
                default: {
                    throw new JsonParserException("Unexpected property \"" + v6 + "\" on path map entry.");
                }
            }
        }
        param1.endObject();
        if (v2 != null && v3 == null) {
            throw new JsonParserException("Path map input \"" + v2 + "\" has no corresponding output.");
        }
        if (v3 != null && v2 == null) {
            throw new JsonParserException("Path map output \"" + v3 + "\" has no corresponding input.");
        }
        if (v2 == null) {
            throw new JsonParserException("A path map entry has no input or output.");
        }
        return new PathMap.Entry(v2, v3, v4, v5);
    }

    public Set<String> parseScopes(JsonReader param1) throws IOException {
        HashSet<String> v2 = new HashSet<String>();
        param1.beginArray();
        while (true) {
            if (!param1.hasNext()) {
                param1.endArray();
                return v2;
            }
            String v3 = param1.nextString();
            v2.add(v3);
        }
    }

   private final List<PathMap.Dependency> parseDependencies(JsonReader param1) throws IOException {
      List<PathMap.Dependency> v2 = new ArrayList<PathMap.Dependency>();
      param1.beginArray();

      while (param1.hasNext()) {
         param1.beginObject();
         String v3 = null;
         String v4 = null;
         Set<String> v5 = null;

         while (param1.hasNext()) {
            var v6 = param1.nextName();
            switch (v6) {
               case "path":
                  if (v4 != null) {
                     throw new JsonParserException("Path map dependency has multiple paths defined.");
                  }

                  v4 = param1.nextString();
                  break;
               case "name":
                  if (v3 != null) {
                     throw new JsonParserException("Path map dependency has multiple names defined.");
                  }

                  v3 = param1.nextString();
                  break;
               case "scopes":
                  if (v5 != null) {
                     throw new JsonParserException("Path map dependency has multiple sets of scopes defined.");
                  }

                  v5 = this.parseScopes(param1);
                  break;
               default:
                  throw new JsonParserException("Unexpected property \"" + v6 + "\" on path map dependency.");
            }
         }

         v2.add(new PathMap.Dependency(v4, v3, v5));
         param1.endObject();
      }

      param1.endArray();
      return v2;
   }
}

