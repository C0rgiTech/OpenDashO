package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.json.Gson;
import com.preemptive.dasho.support.json.Gson2;
import com.preemptive.dasho.support.json.SerializedName;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class ClassReferenceIndex {
    private final Map<String, Set<String>> classReferences = new TreeMap<String, Set<String>>(new ClassNameComparator());
    private final Map<String, String> metadata = new HashMap<String, String>();
    @SerializedName(name="sourceFile")
    private String sourceFile;
    @SerializedName(name="totalClasses")
    private int totalClasses = 0;
    @SerializedName(name="minSdkVersion")
    private Integer minSdkVersion;

    public void addReference(String param1, String param2) {
        Set<String> v4;
        if (param1 == null || param2 == null) {
            throw new IllegalArgumentException("dexFileName and className cannot be null");
        }
        String v3 = this.metadata.get(param2);
        if (v3 != null && !v3.equals(param1) && (v4 = this.classReferences.get(v3)) != null) {
            v4.remove(param2);
            --this.totalClasses;
        }
        if ((v4 = this.classReferences.computeIfAbsent(param1, param0 -> new LinkedHashSet())).add(param2)) {
            if (v3 == null) {
                ++this.totalClasses;
            } else if (!v3.equals(param1)) {
                ++this.totalClasses;
            }
        }
        this.metadata.put(param2, param1);
    }

    public String getReferencesFor(String param1) {
        return this.metadata.get(param1);
    }

    public List<String> getClassNames() {
        return new ArrayList<String>(this.classReferences.keySet());
    }

    public void setSourceFile(String param1) {
        this.sourceFile = param1;
    }

    public Integer getMinSdkVersion() {
        return this.minSdkVersion;
    }

    public void setMinSdkVersion(Integer param1) {
        this.minSdkVersion = param1;
    }

   public void saveTo(File param1) throws IOException {
      var v2 = new Gson2().newBuilder().newJsonWriter();
      try (FileWriter v3 = new FileWriter(param1)) {
         v2.toJsonToAppendable(this.createSummary(), v3);
      }
   }

    private final ReferenceSummary createSummary() {
        ReferenceSummary v1 = new ReferenceSummary();
        v1.name = this.sourceFile;
        v1.count = this.totalClasses;
        v1.minSdkVersion = this.minSdkVersion;
        v1.entries = new ArrayList<ReferenceGroup>();
        Iterator<Map.Entry<String, Set<String>>> v2 = this.classReferences.entrySet().iterator();
        while (v2.hasNext()) {
            Map.Entry<String, Set<String>> v3 = v2.next();
            ReferenceGroup v4 = new ReferenceGroup();
            v4.name = v3.getKey();
            v4.references = new ArrayList<String>((Collection)v3.getValue());
            v1.entries.add(v4);
        }
        return v1;
    }

    public String toString() {
        return String.format("DexStructureMetadata[source=%s, dexFiles=%d, totalClasses=%d]", this.sourceFile, this.classReferences.size(), this.totalClasses);
    }

    private static class ClassNameComparator
    implements Comparator<String> {
        private ClassNameComparator() {
        }

        @Override
        public int compare(String param1, String param2) {
            int v3 = this.computeHash(param1);
            int v4 = this.computeHash(param2);
            return Integer.compare(v3, v4);
        }

        private final int computeHash(String param1) {
            if (param1.equals("classes.dex")) {
                return 1;
            }
            if (!param1.startsWith("classes")) return Integer.MAX_VALUE;
            if (!param1.endsWith(".dex")) return Integer.MAX_VALUE;
            String v2 = param1.substring(7, param1.length() - 4);
            try {
                return Integer.parseInt(v2);
            }
            catch (NumberFormatException numberFormatException) {
                return Integer.MAX_VALUE;
            }
        }

    }

    private static class ReferenceGroup {
        @SerializedName(name="name")
        public String name;
        @SerializedName(name="classes")
        public List<String> references;

        private ReferenceGroup() {
        }

    }

    private static class ReferenceSummary {
        @SerializedName(name="sourceFile")
        public String name;
        @SerializedName(name="totalClasses")
        public int count;
        @SerializedName(name="minSdkVersion")
        public Integer minSdkVersion;
        @SerializedName(name="dexFiles")
        public List<ReferenceGroup> entries;

        private ReferenceSummary() {
        }

    }
}
