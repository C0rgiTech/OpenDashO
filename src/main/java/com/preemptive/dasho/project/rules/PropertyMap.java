package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.collections.DexConstantPool;
import com.preemptive.dasho.support.collections.HeaderMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

@Deprecated
public class PropertyMap<O>
extends HashMap<String, O> {
    private static String SEPARATORS = ":,";
    public HeaderMap<PropertyEntry2<O>> forwardIndex = new DexConstantPool<PropertyEntry2<O>>(false);
    public HeaderMap<PropertyEntry2<O>> reverseIndex = new DexConstantPool<PropertyEntry2<O>>(false);
    public final Map<String, PropertyEntry2<O>> entries = new HashMap<String, PropertyEntry2<O>>();
    public List<PropertyEntry2<O>> keyList = null;
    public PropertyEntry2<O> currentEntry = null;
    public PropertyEntry2<O> previousEntry = null;
    public boolean caseSensitive = false;

    public PropertyMap() {
        this(11);
    }

    public PropertyMap(int param1) {
        this(param1, false);
    }

    private PropertyMap(int param1, boolean param2) {
        super(param1);
        this.caseSensitive = param2;
    }

   public O put(String param1, O param2) {
      if ("".equals(param1.trim())) {
         var var8 = new PropertyMap.PropertyEntry2<>("", param2);
         var8.setSource("");
         this.entries.put("", var8);
         return (O)super.put("", param2);
      } else {
         var v3 = new StringTokenizer(param1, ":,");
         Object v4 = null;

         while (v3.hasMoreTokens()) {
            var v5 = v3.nextToken();
            if (!v5.startsWith("/") && !v5.startsWith("*.")) {
               throw new IllegalArgumentException("PathSpec " + v5 + ". must start with '/' or '*.'");
            }

            v4 = super.put(v5, param2);
            var v6 = new PropertyMap.PropertyEntry2<>(v5, param2);
            if (v6.getKey().equals(v5)) {
               if (v5.equals("/*")) {
                  this.currentEntry = v6;
               } else if (v5.endsWith("/*")) {
                  var var9 = v5.substring(0, v5.length() - 2);
                  v6.setSource(var9);

                  while (!this.forwardIndex.put(var9, v6)) {
                     this.forwardIndex = new DexConstantPool<>((DexConstantPool<PropertyMap.PropertyEntry2<O>>)this.forwardIndex, 1.5);
                  }
               } else if (v5.startsWith("*.")) {
                  var v7 = v5.substring(2);

                  while (!this.reverseIndex.put(v7, v6)) {
                     this.reverseIndex = new DexConstantPool<>((DexConstantPool<PropertyMap.PropertyEntry2<O>>)this.reverseIndex, 1.5);
                  }
               } else if (v5.equals("/")) {
                  if (this.caseSensitive) {
                     this.entries.put(v5, v6);
                  } else {
                     this.previousEntry = v6;
                     this.keyList = Collections.singletonList(this.previousEntry);
                  }
               } else {
                  v6.setSource(v5);
                  this.entries.put(v5, v6);
               }
            }
         }

         return (O)v4;
      }
   }

    public O get(String param1) {
        PropertyEntry2<O> v2 = this.getEntry(param1);
        if (v2 != null) {
            return v2.getValue();
        }
        return null;
    }

    public PropertyEntry2<O> getEntry(String param1) {
        HeaderMap<PropertyEntry2<O>> v6;
        String v7;
        PropertyEntry2 v3;
        if (param1 == null) {
            return null;
        }
        int v2 = param1.length();
        if (v2 == 1 && param1.charAt(0) == '/' && (v3 = this.entries.get("")) != null) {
            return v3;
        }
        v3 = this.entries.get(param1);
        if (v3 != null) {
            return v3;
        }
        int v4 = v2;
        HeaderMap<PropertyEntry2<O>> v5 = this.forwardIndex;
        while (v4 >= 0 && (v3 = v5.getSubsequence(param1, 0, v4)) != null) {
            v7 = v3.getKey();
            if (v7.length() - 2 >= param1.length()) return v3;
            if (param1.charAt(v7.length() - 2) == '/') {
                return v3;
            }
            v4 = v7.length() - 3;
        }
        if (this.currentEntry != null) {
            return this.currentEntry;
        }
        v4 = 0;
        v6 = this.reverseIndex;
        do {
            if ((v4 = param1.indexOf(46, v4 + 1)) <= 0) return this.previousEntry;
        } while ((v3 = (PropertyEntry2)v6.getSubsequence(param1, v4 + 1, v2 - v4 - 1)) == null);
        return v3;
    }

    @Override
    public O remove(Object param1) {
        if (param1 == null) return (O)super.remove(param1);
        String v2 = (String)param1;
        if (v2.equals("/*")) {
            this.currentEntry = null;
            return (O)super.remove(param1);
        }
        if (v2.endsWith("/*")) {
            this.forwardIndex.getField(v2.substring(0, v2.length() - 2));
            return (O)super.remove(param1);
        }
        if (v2.startsWith("*.")) {
            this.reverseIndex.getField(v2.substring(2));
            return (O)super.remove(param1);
        }
        if (!v2.equals("/")) {
            this.entries.remove(v2);
            return (O)super.remove(param1);
        }
        this.previousEntry = null;
        this.keyList = null;
        return (O)super.remove(param1);
    }

    @Override
    public void clear() {
        this.entries.clear();
        this.forwardIndex = new DexConstantPool<PropertyEntry2<O>>(false);
        this.reverseIndex = new DexConstantPool<PropertyEntry2<O>>(false);
        this.previousEntry = null;
        this.keyList = null;
        this.currentEntry = null;
        super.clear();
    }

    public static boolean matchesProperty(String param0, String param1, boolean param2) {
        if (param0.isEmpty()) {
            return "/".equals(param1);
        }
        char v3 = param0.charAt(0);
        if (v3 != '/') {
            if (v3 != '*') return false;
            return param1.regionMatches(param1.length() - param0.length() + 1, param0, 1, param0.length() - 1);
        }
        if (!param2) {
            if (param0.length() == 1) return true;
        }
        if (!param0.equals(param1)) return PropertyMap.isMatch(param0, param1);
        return true;
    }

    private static boolean isMatch(String param0, String param1) {
        int v2 = param0.length() - 2;
        if (!param0.endsWith("/*")) return false;
        if (!param1.regionMatches(0, param0, 0, v2)) return false;
        if (param1.length() == v2) return true;
        if ('/' != param1.charAt(v2)) return false;
        return true;
    }

    public static class PropertyEntry2<O>
    implements Map.Entry<String, O> {
        private final String key;
        private final O value;
        private String source;

        public PropertyEntry2(String param1, O param2) {
            this.key = param1;
            this.value = param2;
        }

        @Override
        public String getKey() {
            return this.key;
        }

        @Override
        public O getValue() {
            return this.value;
        }

        @Override
        public O setValue(O param1) {
            throw new UnsupportedOperationException();
        }

        public String toString() {
            return this.key + "=" + this.value;
        }

        public final void setSource(String param1) {
            this.source = param1;
        }
    }
}
