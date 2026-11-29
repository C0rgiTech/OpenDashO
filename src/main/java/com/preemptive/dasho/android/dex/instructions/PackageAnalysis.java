package com.preemptive.dasho.android.dex.instructions;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.ClassTypeInfo;


import com.preemptive.dasho.android.dex.OpcodeMetadata;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class PackageAnalysis {
    public static PackageSummary2 groupByPackage(List<File> param0, String param1) throws IOException {
        PackageSummary2 v2 = new PackageSummary2();
        v2.appPackage = param1;
        param1.replace('.', '/');
        for (File v4 : param0) {
            if (!v4.exists()) continue;
            DexFileReader v5 = ClassFileReader.readClassFile(v4, OpcodeMetadata.next());
            Iterator<? extends ClassTypeInfo> v6 = v5.getClassItems().iterator();
            while (v6.hasNext()) {
                ClassTypeInfo v7 = v6.next();
                ++v2.totalClassCount;
                String v8 = v7.getName();
                String v9 = PackageAnalysis.normalizePackage(v8);
                if (v9 == null || v9.isEmpty()) continue;
                v2.libraryPackages.add(v9);
                if (!v9.equals(param1) && !v9.startsWith(param1 + ".")) {
                    ++v2.libraryClassCount;
                    String v10 = PackageAnalysis.packageOf(v9);
                    if (v10 == null) continue;
                    v2.appPackages.add(v10);
                    continue;
                }
                ++v2.appClassCount;
            }
        }
        return v2;
    }

    private static String normalizePackage(String param0) {
        int v2;
        if (param0 == null) return null;
        if (param0.length() < 3) {
            return null;
        }
        String v1 = param0;
        if (v1.startsWith("L")) {
            v1 = v1.substring(1);
        }
        if (v1.endsWith(";")) {
            v1 = v1.substring(0, v1.length() - 1);
        }
        if ((v2 = (v1 = v1.replace('/', '.')).lastIndexOf(46)) <= 0) return "";
        return v1.substring(0, v2);
    }

    private static String packageOf(String param0) {
        String[] v1;
        if (param0 == null) return null;
        if (param0.isEmpty()) {
            return null;
        }
        if (param0.startsWith("androidx.")) {
            return "androidx";
        }
        if (param0.startsWith("android.")) {
            return "android";
        }
        if (param0.startsWith("kotlin.")) return param0.split("\\.")[0];
        if (param0.startsWith("kotlinx.")) {
            return param0.split("\\.")[0];
        }
        if ((param0.startsWith("com.google.") || param0.startsWith("com.android.")) && (v1 = param0.split("\\.")).length >= 2) {
            return v1[0] + "." + v1[1];
        }
        if (param0.startsWith("org.jetbrains.")) {
            return "org.jetbrains";
        }
        v1 = param0.split("\\.");
        if (v1.length < 2) return v1[0];
        return v1[0] + "." + v1[1];
    }

    public static List<String> summarize(Set<String> param0) {
        ArrayList<String> v1 = new ArrayList<String>();
        Iterator<String> v2 = param0.iterator();
        while (v2.hasNext()) {
            String v3 = v2.next();
            v1.add(v3 + ".**");
        }
        return v1;
    }

    public static class PackageSummary2 {
        public String appPackage;
        public Set<String> libraryPackages = new TreeSet<String>();
        public Set<String> appPackages = new TreeSet<String>();
        public int totalClassCount = 0;
        public int appClassCount = 0;
        public int libraryClassCount = 0;

        public String toString() {
            return String.format("PackageAnalysis[appPackage=%s, total=%d classes, app=%d, libraries=%d, libraryPackages=%d]", this.appPackage, this.totalClassCount, this.appClassCount, this.libraryClassCount, this.appPackages.size());
        }
    }
}
