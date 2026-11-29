package com.preemptive.dasho.app;

import com.preemptive.dasho.annotations.NonNull;
import java.util.Objects;
import java.util.regex.Pattern;

public final class SemanticVersion
implements Comparable<SemanticVersion> {
    private static final Pattern VERSION_PATTERN = Pattern.compile("\\d+(?:\\.\\d+(?:\\.\\d+)?)?");
    private final int major;
    private final int minor;
    private final int patch;

    public SemanticVersion(int param1) {
        this(param1, -1);
    }

    public SemanticVersion(int param1, int param2) {
        this(param1, param2, -1);
    }

    public SemanticVersion(int param1, int param2, int param3) {
        this.major = SemanticVersion.parseComponent("major", 1, param1);
        this.minor = SemanticVersion.parseComponent("minor", -1, param2);
        this.patch = SemanticVersion.parseComponent("patch", -1, param3);
        if (param2 == -1 && param3 != -1) {
            throw new IllegalArgumentException("Cannot specify a patch version (" + param3 + ") and leave minor as \"any\" (-1)");
        }
    }

    public SemanticVersion(@NonNull String param1) {
        if (!VERSION_PATTERN.matcher(param1).matches()) {
            throw new IllegalArgumentException("Version string is not formatted correctly: " + param1);
        }
        String[] v2 = param1.split("\\.");
        this.major = SemanticVersion.parseComponent("major", 1, SemanticVersion.parseVersionComponent(v2[0]));
        this.minor = SemanticVersion.parseComponent("minor", -1, v2.length >= 2 ? SemanticVersion.parseVersionComponent(v2[1]) : -1);
        this.patch = SemanticVersion.parseComponent("patch", -1, v2.length >= 3 ? SemanticVersion.parseVersionComponent(v2[2]) : -1);
    }

    /*
     * Exception decompiling
     */
    @Deprecated
    public static SemanticVersion parse(String param0) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [0[SWITCH]], but top level block is 5[SWITCH]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        // NOTE(deobf): control flow reconstructed; branch order approximated.
        try {
            String[] v1 = param0.split("\\.");
            int v2;
            int v3;
            int v4;
            switch (v1.length) {
                case 1:
                    v2 = SemanticVersion.parseVersionComponent(v1[0]);
                    v3 = 0;
                    v4 = 0;
                    break;
                case 2:
                    v2 = SemanticVersion.parseVersionComponent(v1[0]);
                    switch (v1[1].length()) {
                        case 1:
                        case 2:
                            v3 = SemanticVersion.parseVersionComponent(v1[1]);
                            return new SemanticVersion(v2, v3, 0);
                        case 3:
                        case 4:
                            v3 = SemanticVersion.parseVersionComponent(v1[1].substring(0, 2));
                            v4 = SemanticVersion.parseVersionComponent(v1[1].substring(2));
                            return new SemanticVersion(v2, v3, v4);
                        default:
                            return new SemanticVersion(v2, 0, 0);
                    }
                case 3:
                    v2 = SemanticVersion.parseVersionComponent(v1[0]);
                    v3 = SemanticVersion.parseVersionComponent(v1[1]);
                    v4 = SemanticVersion.parseVersionComponent(v1[2]);
                    break;
                default:
                    throw new IllegalArgumentException(SemanticVersion.stripSuffix(null, param0));
            }
            return new SemanticVersion(v2, v3, v4);
        }
        catch (NumberFormatException v7) {
            return null;
        }
    }

    private static int parseComponent(String param0, int param1, int param2) {
        if (param2 < param1) {
            throw new IllegalArgumentException(SemanticVersion.stripSuffix(param0, String.valueOf(param2)));
        }
        return param2;
    }

    private static String stripSuffix(String param0, String param1) {
        return "Bad " + (param0 == null ? "" : param0 + " ") + "version: " + param1;
    }

    public String toString() {
        String string;
        StringBuilder stringBuilder = new StringBuilder().append(this.major);
        if (this.minor == -1) {
            string = "";
            return stringBuilder.append(string).toString();
        }
        string = "." + this.minor + (this.patch == -1 ? "" : "." + this.patch);
        return stringBuilder.append(string).toString();
    }

    @Override
    public int compareTo(@NonNull SemanticVersion param1) {
        int v2 = this.major - param1.major;
        if (v2 == 0 && this.minor >= 0 && param1.minor >= 0 && (v2 = this.minor - param1.minor) == 0 && this.patch >= 0 && param1.patch >= 0) {
            v2 = this.patch - param1.patch;
        }
        return v2;
    }

    public boolean isNewerThan(SemanticVersion param1) {
        if (this.compareTo(param1) >= 0) return false;
        return true;
    }

    public boolean isSameMajorMinor(SemanticVersion param1) {
        return this.compareTo(param1) > 0;
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (!(param1 instanceof SemanticVersion)) {
            return false;
        }
        SemanticVersion v2 = (SemanticVersion)param1;
        if (this.major != v2.major) return false;
        if (this.minor != v2.minor) return false;
        if (this.patch != v2.patch) return false;
        return true;
    }

    public int hashCode() {
        return Objects.hash(this.major, this.minor, this.patch);
    }

    private static int parseVersionComponent(String param0) {
        int n;
        try {
            n = Integer.parseInt(param0);
        }
        catch (NumberFormatException v1) {
            throw new IllegalArgumentException("Bad integer format: " + param0, v1);
        }
        return n;
    }
}
