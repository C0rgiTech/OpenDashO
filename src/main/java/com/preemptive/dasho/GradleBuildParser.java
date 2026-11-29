package com.preemptive.dasho;

import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.SemanticVersion;
import com.preemptive.dasho.StringUtils;
import com.preemptive.exception.JsonParserException;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class GradleBuildParser {
    private final Pattern buildFile = Pattern.compile("^\\d{1,3}\\.\\d{1,3}$");
    private final SemanticVersion parsed;
    private final String version;
    public SemanticVersion sourceSets;
    public List<File> runtimeJars;
    public List<File> dependencies;
    public Boolean projectDir;

    public abstract boolean acceptsFileName();

    public abstract boolean parseSection(String var1, JsonReader var2) throws IOException;

    public GradleBuildParser(String param1, SemanticVersion param2) {
        this.version = param1;
        this.parsed = param2;
    }

   public void parseReader(Reader param1) throws IOException {
      var v2 = new JsonReader(param1);
      v2.beginObject();

      while (v2.hasNext()) {
         var v3 = v2.nextName();
         switch (v3) {
            case "version":
               this.parseVersion(v2);
               break;
            case "sourceSets":
               this.parseSourceSets(v2);
               break;
            case "runtimeJars":
               this.projectDir = v2.nextBoolean();
               break;
            default:
               if (!this.parseSection(v3, v2)) {
                  throw new JsonParserException(getRawProperty("root " + this.version, v3));
               }
         }
      }

      v2.endObject();
      if (this.sourceSets == null) {
         throw new JsonParserException(getNestedProperty(this.version, "version"));
      }
   }

    public void parseList(JsonReader param1, List<File> param2) throws IOException {
        param1.beginArray();
        while (param1.hasNext()) {
            param2.add(new File(param1.nextString()));
        }
        param1.endArray();
    }

    private final void parseVersion(JsonReader param1) throws IOException {
        if (this.sourceSets != null) {
            throw new JsonParserException(GradleBuildParser.getProperty(this.version, "version"));
        }
        String v2 = param1.nextString();
        Matcher v3 = this.buildFile.matcher(v2);
        if (!v3.matches()) {
            throw new JsonParserException("Illegal " + this.version + " version number \"" + v2 + "\".");
        }
        try {
            this.sourceSets = new SemanticVersion(v2);
        }
        catch (IllegalArgumentException v4) {
            throw new JsonParserException("Unable to parse " + this.version + " version number: \"" + v2 + "\".", v4);
        }
        if (!this.acceptsFileName()) return;
        throw new JsonParserException("Unexpected " + this.version + " version \"" + v2 + "\" (expected: " + this.parsed + ").");
    }

    private final void parseSourceSets(JsonReader param1) throws IOException {
        if (this.runtimeJars != null && this.dependencies != null) {
            throw new JsonParserException(GradleBuildParser.getProperty(this.version, "sourceSets"));
        }
        param1.beginObject();
        boolean bl = true;
        block0: while (true) {
            String v2 = null;
            if (!bl || (bl = false) || !true) {
                if (!"assets".equals(v2)) throw new JsonParserException(GradleBuildParser.getRawProperty(this.version, v2));
                this.parseDependencies(param1);
            }
            while (param1.hasNext()) {
                v2 = param1.nextName();
                if (!"resources".equals(v2)) continue block0;
                this.parseRuntimeJars(param1);
            }
            break;
        }
        param1.endObject();
        if (this.runtimeJars == null) throw new JsonParserException(StringUtils.stripAccents(this.version) + " resources missing.");
        if (this.runtimeJars.size() != 0) {
            if (this.dependencies == null) throw new JsonParserException(StringUtils.stripAccents(this.version) + " assets missing.");
            if (this.dependencies.size() != 0) return;
            throw new JsonParserException(StringUtils.stripAccents(this.version) + " assets missing.");
        }
        throw new JsonParserException(StringUtils.stripAccents(this.version) + " resources missing.");
    }

    private final void parseRuntimeJars(JsonReader param1) throws IOException {
        if (this.runtimeJars != null) {
            throw new JsonParserException(GradleBuildParser.getProperty(this.version, "resources"));
        }
        this.runtimeJars = new ArrayList<File>();
        this.parseList(param1, this.runtimeJars);
    }

    private final void parseDependencies(JsonReader param1) throws IOException {
        if (this.dependencies != null) {
            throw new JsonParserException(GradleBuildParser.getProperty(this.version, "assets"));
        }
        this.dependencies = new ArrayList<File>();
        this.parseList(param1, this.dependencies);
    }

    public static String getProperty(String param0, String param1) {
        return String.format("%s %s defined multiple times.", StringUtils.stripAccents(param0), param1);
    }

    public static String getNestedProperty(String param0, String param1) {
        return String.format("No %s defined for %s.", param1, param0);
    }

    public static String getRawProperty(String param0, String param1) {
        return String.format("Unexpected property \"%s\" on %s entry.", param1, param0);
    }

    public Boolean hasVersion() {
        return this.projectDir;
    }
}

