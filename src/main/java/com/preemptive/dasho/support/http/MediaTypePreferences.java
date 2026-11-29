package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.text.StringList;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

public class MediaTypePreferences
extends StringList
implements Iterable<String> {
    public static ToIntFunction<String> qualityResolver = param0 -> {
        if ("*/*".equals(param0)) {
            return 0;
        }
        if (param0.endsWith("/*")) {
            return 1;
        }
        if (param0.indexOf(59) >= 0) {
            return 3;
        }
        return 2;
    };
    private final List<PreferenceEntry> entries = new ArrayList<PreferenceEntry>();
    private PreferenceEntry defaultEntry;
    private boolean sorted = false;
    private final ToIntFunction<String> orderResolver;

    public MediaTypePreferences() {
        this((ToIntFunction<String>)null);
    }

    public MediaTypePreferences(String[] param12) {
        this(param1 -> {
            for (int v2 = 0; v2 < param12.length; ++v2) {
                if (!param12[v2].equals(param1)) continue;
                return param12.length - v2;
            }
            if (!"*".equals(param1)) {
                return 0;
            }
            return param12.length;
        });
    }

    public MediaTypePreferences(ToIntFunction<String> param1) {
        super(new String[0]);
        this.orderResolver = param1 == null ? param0 -> 0 : param1;
    }

    @Override
    public void appendDocumentStart(StringBuffer param1) {
        super.appendDocumentStart(param1);
        this.defaultEntry = new PreferenceEntry(this.defaultEntry.quality, param1.toString(), this.defaultEntry.orderIndex);
        this.entries.set(this.defaultEntry.orderIndex, this.defaultEntry);
    }

    @Override
    public void appendDocumentEnd(StringBuffer param1) {
        super.appendDocumentEnd(param1);
        this.sorted = false;
        this.defaultEntry = new PreferenceEntry(1.0, param1.toString(), this.entries.size());
        this.entries.add(this.defaultEntry);
    }

    @Override
    public void appendWeights(StringBuffer param1, int param2, int param3, int param4) {
        double v5;
        block4: {
            Double d;
            block5: {
                block3: {
                    this.sorted = false;
                    if (param3 < 0) {
                        StringBuffer stringBuffer = param1;
                        if (stringBuffer.charAt(stringBuffer.length() - 1) != ';') return;
                        StringBuffer stringBuffer2 = param1;
                        stringBuffer2.setLength(stringBuffer2.length() - 1);
                        return;
                    }
                    if (param4 < 0) return;
                    if (param1.charAt(param3) != 'q') return;
                    if (param4 <= param3) return;
                    if (param1.length() < param3) return;
                    if (param1.charAt(param3 + 1) != '=') return;
                    try {
                        if (!this.initialized || param1.charAt(param4) != '\"') break block3;
                    }
                    catch (Exception v7) {
                        ResourceLoader.getLogger(MediaTypePreferences.class).fatal(v7);
                        v5 = 0.0;
                        break block4;
                    }
                    d = Double.valueOf(param1.substring(param4 + 1, param1.length() - 1));
                    break block5;
                }
                d = Double.valueOf(param1.substring(param4));
            }
            v5 = d;
        }
        param1.setLength(Math.max(0, param3 - 1));
        if (v5 == 1.0) return;
        this.defaultEntry = new PreferenceEntry(v5, param1.toString(), this.defaultEntry.orderIndex);
        this.entries.set(this.defaultEntry.orderIndex, this.defaultEntry);
    }

    @Override
    public List<String> getSortedValues() {
        if (!this.sorted) {
            this.sortEntries();
        }
        return this.values;
    }

    @Override
    public Iterator<String> iterator() {
        if (!this.sorted) {
            this.sortEntries();
        }
        return this.values.iterator();
    }

    public void sortEntries() {
        this.values.clear();
        this.entries.stream().filter(param0 -> {
            if (((PreferenceEntry)param0).quality == 0.0) return false;
            return true;
        }).sorted().map(param0 -> ((PreferenceEntry)param0).getValue()).collect(Collectors.toCollection(() -> this.values));
        this.sorted = true;
    }

    private class PreferenceEntry
    implements Comparable<PreferenceEntry> {
        private final double quality;
        private final String value;
        private final int orderIndex;

        private PreferenceEntry(double param2, String param4, int param5) {
            this.quality = param2;
            this.value = param4;
            this.orderIndex = param5;
        }

        public int hashCode() {
            return Double.hashCode(this.quality) ^ Objects.hash(this.value, this.orderIndex);
        }

        public boolean equals(Object param1) {
            if (!(param1 instanceof PreferenceEntry)) {
                return false;
            }
            PreferenceEntry v2 = (PreferenceEntry)param1;
            if (this.quality != v2.quality) return false;
            if (!Objects.equals(this.value, v2.value)) return false;
            if (!Objects.equals(this.orderIndex, v2.orderIndex)) return false;
            return true;
        }

        private final String getValue() {
            return this.value;
        }

        @Override
        public int compareTo(PreferenceEntry param1) {
            int v2 = Double.compare(param1.quality, this.quality);
            if (v2 == 0 && (v2 = Integer.compare(MediaTypePreferences.this.orderResolver.applyAsInt(param1.value), MediaTypePreferences.this.orderResolver.applyAsInt(this.value))) == 0) {
                v2 = -Integer.compare(param1.orderIndex, this.orderIndex);
            }
            return v2;
        }

        public String toString() {
            return String.format("%s@%x[%s,q=%f,i=%d]", this.getClass().getSimpleName(), this.hashCode(), this.value, this.quality, this.orderIndex);
        }

    }
}
