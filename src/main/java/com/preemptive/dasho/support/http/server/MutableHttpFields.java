package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.time.DateParser;
import com.preemptive.dasho.support.collections.DexConstantPool;
import com.preemptive.dasho.support.text.EscapedStringTokenizer;
import com.preemptive.dasho.support.collections.HeaderMap;
import com.preemptive.dasho.support.http.HttpDateFormatter;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.MediaTypePreferences;
import com.preemptive.dasho.support.text.StringList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.function.BiFunction;
import java.util.function.ToIntFunction;
import org.eclipse.jetty.http.HttpHeader;

public class MutableHttpFields
implements Iterable<HttpFieldHeader> {
    private static final Logger fields = ResourceLoader.getLogger(MutableHttpFields.class);
    private HttpFieldHeader[] fieldMap;
    private int size;
    @Deprecated
    private static final Float fieldNames = new Float("1.0");
    @Deprecated
    private static final Float fieldCache = new Float("0.0");
    @Deprecated
    private static final HeaderMap<Float> lastField = new DexConstantPool<Float>();

    public MutableHttpFields() {
        this(16);
    }

    public MutableHttpFields(int param1) {
        this.fieldMap = new HttpFieldHeader[param1];
    }

    public void computeField(HttpHeader param12, BiFunction<HttpHeader, List<HttpFieldHeader>, HttpFieldHeader> param2) {
        this.computeFieldIfPresent(param12, param2, (param0, param1) -> {
            boolean bl;
            if (param0.getHeader() == param1) {
                bl = true;
                return bl;
            }
            bl = false;
            return bl;
        });
    }

   private final <T> void computeFieldIfPresent(
      T param1, BiFunction<T, List<HttpFieldHeader>, HttpFieldHeader> param2, BiFunction<HttpFieldHeader, T, Boolean> param3
   ) {
      int v4 = -1;

      for (int v5 = 0; v5 < this.size; v5++) {
         HttpFieldHeader v6 = this.fieldMap[v5];
         if ((Boolean)param3.apply(v6, param1)) {
            v4 = v5;
            break;
         }
      }

      if (v4 < 0) {
         HttpFieldHeader var10 = (HttpFieldHeader)param2.apply(param1, null);
         if (var10 != null) {
            this.addDateField(var10);
         }
      } else {
         ArrayList<HttpFieldHeader> var8 = null;

         for (int var11 = v4 + 1; var11 < this.size; var11++) {
            var v7 = this.fieldMap[var11];
            if ((Boolean)param3.apply(v7, param1)) {
               if (var8 == null) {
                  var8 = new ArrayList();
                  var8.add(this.fieldMap[v4]);
               }

               var8.add(v7);
               int var10001 = var11;
               var11 += -1;
               this.setFieldLimit(var10001);
            }
         }

         List var9;
         if (var8 == null) {
            var9 = Collections.singletonList(this.fieldMap[v4]);
         } else {
            var9 = Collections.unmodifiableList(var8);
         }

         HttpFieldHeader var12 = (HttpFieldHeader)param2.apply(param1, var9);
         if (var12 == null) {
            this.setFieldLimit(v4);
         } else {
            this.fieldMap[v4] = var12;
         }
      }
   }

    public int size() {
        return this.size;
    }

    @Override
    public Iterator<HttpFieldHeader> iterator() {
        return new HttpFieldListIterator();
    }

    public ListIterator<HttpFieldHeader> listIterator() {
        return new HttpFieldListIterator();
    }

   public Set<String> getFieldNames() {
      Set<String> v1 = null;

      for (int v2 = 0; v2 < this.size; v2++) {
         var v3 = this.fieldMap[v2];
         if (v1 == null) {
            v1 = new HashSet();
         }

         v1.add(v3.getValue());
      }

      return (Set<String>)(v1 == null ? Collections.emptySet() : v1);
   }

    public Enumeration<String> getFieldNamesEnumeration() {
        return Collections.enumeration(this.getFieldNames());
    }

    public HttpFieldHeader getFieldByIndex(int param1) {
        if (param1 >= this.size) {
            throw new NoSuchElementException();
        }
        return this.fieldMap[param1];
    }

    public HttpFieldHeader getFieldByHeader(HttpHeader param1) {
        HttpFieldHeader v3;
        int v2 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 < this.size) continue;
            return null;
        } while ((v3 = this.fieldMap[v2]).getHeader() != param1);
        return v3;
    }

    public HttpFieldHeader getFieldByKey(String param1) {
        for (int v2 = 0; v2 < this.size; ++v2) {
            HttpFieldHeader v3 = this.fieldMap[v2];
            if (!v3.hasValue(param1)) continue;
            return v3;
        }
        return null;
    }

    public boolean contains(HttpHeader param1, String param2) {
        HttpFieldHeader v4;
        int v3 = this.size;
        do {
            int n = v3;
            v3 += -1;
            if (n > 0) continue;
            return false;
        } while ((v4 = this.fieldMap[v3]).getHeader() != param1 || !v4.containsValue(param2));
        return true;
    }

    public boolean containsHeader(HttpHeader param1) {
        HttpFieldHeader v3;
        int v2 = this.size;
        do {
            int n = v2;
            v2 += -1;
            if (n > 0) continue;
            return false;
        } while ((v3 = this.fieldMap[v2]).getHeader() != param1);
        return true;
    }

    public boolean containsKey(String param1) {
        HttpFieldHeader v3;
        int v2 = this.size;
        do {
            int n = v2;
            v2 += -1;
            if (n > 0) continue;
            return false;
        } while (!(v3 = this.fieldMap[v2]).hasValue(param1));
        return true;
    }

    public String getValue(HttpHeader param1) {
        HttpFieldHeader v3;
        int v2 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 < this.size) continue;
            return null;
        } while ((v3 = this.fieldMap[v2]).getHeader() != param1);
        return v3.getName();
    }

    public String getValueByKey(String param1) {
        int v2 = 0;
        while (true) {
            if (v2 < this.size) {
                HttpFieldHeader v3 = this.fieldMap[v2];
                if (v3.hasValue(param1)) {
                    return v3.getName();
                }
            } else {
                return null;
            }
            ++v2;
        }
    }

   public List<String> getValuesByKey(String param1) {
      List<String> v2 = null;

      for (int v3 = 0; v3 < this.size; v3++) {
         HttpFieldHeader v4 = this.fieldMap[v3];
         if (v4.hasValue(param1)) {
            if (v2 == null) {
               v2 = new ArrayList(this.size() - v3);
            }

            v2.add(v4.getName());
         }
      }

      return (List<String>)(v2 == null ? Collections.emptyList() : v2);
   }

        public boolean addValues(HttpHeader param1, String ... param2) {
        StringList v3 = null;
        for (int v4 = 0; v4 < this.size; v4++) {
            HttpFieldHeader v5 = this.fieldMap[v4];
            if (v5.getHeader() != param1) continue;
            if (v3 == null) {
                v3 = new StringList(false, new String[0]);
            }
            v3.appendEscaped(v5.getName());
        }
        String v6 = this.addValuesToBuffer(v3, param2);
        if (v6 != null) {
            this.addValue(param1, v6);
            return true;
        }
        return false;
    }

        public String addValuesToBuffer(StringList param1, String ... param2) {
        boolean v3 = true;
        if (param1 != null && !param1.isEmpty()) {
            v3 = false;
            for (int v4 = param2.length - 1; v4 >= 0; v4--) {
                String v5 = StringList.escapeString(param2[v4]);
                if (param1.getSortedValues().contains(v5)) {
                    param2[v4] = null;
                } else {
                    v3 = true;
                }
            }
        }
        if (v3) {
            StringBuilder v9 = new StringBuilder();
            for (String v8 : param2) {
                if (v8 == null) continue;
                if (v9.length() > 0) {
                    v9.append(", ");
                }
                v9.append(v8);
            }
            if (v9.length() > 0) {
                return v9.toString();
            }
        }
        return null;
    }

        public List<String> getValuesByHeader(HttpHeader param1, boolean param2) {
        StringList v3 = null;
        for (HttpFieldHeader v5 : this) {
            if (v5.getHeader() != param1) continue;
            if (v3 == null) {
                v3 = new StringList(param2, new String[0]);
            }
            v3.appendEscaped(v5.getName());
        }
        return v3 == null ? Collections.emptyList() : v3.getSortedValues();
    }

    public List<String> getValues(HttpHeader param1) {
        return this.getValuesConverted(param1, null);
    }

    public List<String> getValuesConverted(HttpHeader param1, ToIntFunction<String> param2) {
        MediaTypePreferences v3 = null;
        Iterator<HttpFieldHeader> v4 = this.iterator();
        while (true) {
            HttpFieldHeader v5;
            if (v4.hasNext()) {
                v5 = v4.next();
                if (v5.getHeader() != param1) continue;
                if (v3 == null) {
                    v3 = new MediaTypePreferences(param2);
                }
            } else {
                List<String> list;
                if (v3 != null) {
                    list = v3.getSortedValues();
                    return list;
                }
                list = Collections.emptyList();
                return list;
            }
            v3.appendEscaped(v5.getName());
        }
    }

    public Enumeration<String> getValuesEnumeration(final String param1) {
        HttpFieldHeader v3 = null;
        int v22 = 0;
        while (v22 < this.size) {
            HttpFieldHeader v25 = this.fieldMap[v22];
            if (v25.hasValue(param1) && v25.getName() != null) {
                v3 = v25;
                break;
            }
            ++v22;
        }
        if (v3 == null) {
            return Collections.enumeration(Collections.<String>emptyList());
        }
        final HttpFieldHeader v23 = v3;
        final int v24 = v22;
        return new Enumeration<String>(){
            public HttpFieldHeader fields;
            public int index;
            {
                this.fields = v23;
                this.index = v24 + 1;
            }

            @Override
            public boolean hasMoreElements() {
                if (this.fields != null) {
                    return true;
                }
                while (this.index < MutableHttpFields.this.size) {
                    this.fields = MutableHttpFields.this.fieldMap[this.index++];
                    if (!this.fields.hasValue(param1) || this.fields.getName() == null) continue;
                    return true;
                }
                this.fields = null;
                return false;
            }

            @Override
            public String nextElement() throws NoSuchElementException {
                if (this.hasMoreElements()) {
                    String v1 = this.fields.getName();
                    this.fields = null;
                    return v1;
                }
                throw new NoSuchElementException();
            }
        };
    }

    public void addField(HttpFieldHeader param1) {
        boolean v2 = false;
        int v3 = this.size;
        while (true) {
            int n = v3;
            v3 += -1;
            if (n <= 0) {
                if (v2) return;
                this.addDateField(param1);
                return;
            }
            HttpFieldHeader v4 = this.fieldMap[v3];
            if (!v4.equals(param1)) continue;
            if (v2) {
                --this.size;
                System.arraycopy(this.fieldMap, v3 + 1, this.fieldMap, v3, this.size - v3);
                continue;
            }
            this.fieldMap[v3] = param1;
            v2 = true;
        }
    }

    public void add(String param1, String param2) {
        if (param2 == null) {
            this.removeFieldByKey(param1);
            return;
        }
        this.addField(new HttpFieldHeader(param1, param2));
    }

    public void putQuoted(HttpHeader param1, HttpHeaderValue param2) {
        this.put(param1, param2.toString());
    }

    public void put(HttpHeader param1, String param2) {
        Objects.requireNonNull(param1, "header must not be null");
        if (param2 == null) {
            this.removeField(param1);
        } else {
            this.addField(new HttpFieldHeader(param1, param2));
        }
    }

    public void putByKey(String param1, String param2) {
        if (param2 == null) {
            return;
        }
        HttpFieldHeader v3 = new HttpFieldHeader(param1, param2);
        this.addDateField(v3);
    }

    public void addQuoted(HttpHeader param1, HttpHeaderValue param2) {
        if (param2 != null) {
            this.addValue(param1, param2.toString());
        }
    }

    public void addValue(HttpHeader param1, String param2) {
        Objects.requireNonNull(param1, "header must not be null");
        if (param2 == null) {
            throw new IllegalArgumentException("null value");
        }
        HttpFieldHeader v3 = new HttpFieldHeader(param1, param2);
        this.addDateField(v3);
    }

    public HttpFieldHeader removeField(HttpHeader param1) {
        HttpFieldHeader v2 = null;
        int v3 = this.size;
        while (true) {
            int n = v3;
            v3 += -1;
            if (n <= 0) {
                return v2;
            }
            HttpFieldHeader v4 = this.fieldMap[v3];
            if (v4.getHeader() != param1) continue;
            v2 = v4;
            this.setFieldLimit(v3);
        }
    }

    public HttpFieldHeader removeFieldByKey(String param1) {
        HttpFieldHeader v2 = null;
        int v3 = this.size;
        while (true) {
            int n = v3;
            v3 += -1;
            if (n <= 0) break;
            HttpFieldHeader v4 = this.fieldMap[v3];
            if (!v4.hasValue(param1)) continue;
            v2 = v4;
            this.setFieldLimit(v3);
        }
        return v2;
    }

    private final void setFieldLimit(int param1) {
        --this.size;
        System.arraycopy(this.fieldMap, param1 + 1, this.fieldMap, param1, this.size - param1);
        this.fieldMap[this.size] = null;
    }

    public long getLongField(String param1) throws NumberFormatException {
        HttpFieldHeader v2 = this.getFieldByKey(param1);
        return v2 == null ? -1L : v2.getLongValue();
    }

    public long getLongFieldByKey(String param1) {
        HttpFieldHeader v2 = this.getFieldByKey(param1);
        if (v2 == null) {
            return -1L;
        }
        String v3 = MutableHttpFields.getStringValue(v2.getName(), null);
        if (v3 == null) {
            return -1L;
        }
        long v4 = DateParser.parseMillis(v3);
        if (v4 != -1L) {
            return v4;
        }
        throw new IllegalArgumentException("Cannot convert date: " + v3);
    }

    public void putLongField(HttpHeader param1, long param2) {
        String v4 = Long.toString(param2);
        this.put(param1, v4);
    }

    public void putLongFieldByKey(String param1, long param2) {
        String v4 = Long.toString(param2);
        this.add(param1, v4);
    }

    public void addLongField(String param1, long param2) {
        String v4 = HttpDateFormatter.formatDate(param2);
        this.add(param1, v4);
    }

    public void addDateField(String param1, long param2) {
        String v4 = HttpDateFormatter.formatDate(param2);
        this.putByKey(param1, v4);
    }

    public int hashCode() {
        int v1 = 0;
        for (HttpFieldHeader v5 : this.fieldMap) {
            v1 += v5.hashCode();
        }
        return v1;
    }

        public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (!(param1 instanceof MutableHttpFields)) {
            return false;
        }
        MutableHttpFields v2 = (MutableHttpFields)param1;
        if (this.size() != v2.size()) {
            return false;
        }
        for (HttpFieldHeader v4 : this) {
            boolean v6 = false;
            for (HttpFieldHeader v7 : v2) {
                if (v4.equals(v7)) {
                    v6 = true;
                    break;
                }
            }
            if (!v6) {
                return false;
            }
        }
        return true;
    }

    public String toString() {
        try {
            StringBuilder v1 = new StringBuilder();
            Iterator<HttpFieldHeader> v2 = this.iterator();
            while (true) {
                if (!v2.hasNext()) {
                    v1.append("\r\n");
                    return v1.toString();
                }
                HttpFieldHeader v3 = v2.next();
                if (v3 == null) continue;
                String v4 = v3.getValue();
                if (v4 != null) {
                    v1.append(v4);
                }
                v1.append(": ");
                v4 = v3.getName();
                if (v4 != null) {
                    v1.append(v4);
                }
                v1.append("\r\n");
            }
        }
        catch (Exception v1) {
            fields.debug(v1);
            return v1.toString();
        }
    }

    public void clear() {
        this.size = 0;
    }

    public void addDateField(HttpFieldHeader param1) {
        if (param1 != null) {
            if (this.size == this.fieldMap.length) {
                this.fieldMap = Arrays.copyOf(this.fieldMap, this.size << 1);
            }
            this.fieldMap[this.size++] = param1;
        }
    }

    public static String getStringValue(String param0) {
        if (param0 == null) {
            return null;
        }
        int v1 = param0.indexOf(59);
        if (v1 < 0) {
            return param0;
        }
        return param0.substring(0, v1).trim();
    }

    public static String getStringValue(String param0, Map<String, String> param1) {
        if (param0 == null) {
            return null;
        }
        int v2 = param0.indexOf(59);
        if (v2 < 0) {
            return param0;
        }
        if (param1 == null) {
            return param0.substring(0, v2).trim();
        }
        EscapedStringTokenizer v3 = new EscapedStringTokenizer(param0.substring(v2), ";", false, true);
        while (((StringTokenizer)v3).hasMoreTokens()) {
            String v4 = ((StringTokenizer)v3).nextToken();
            EscapedStringTokenizer v5 = new EscapedStringTokenizer(v4, "= ");
            if (!((StringTokenizer)v5).hasMoreTokens()) continue;
            String v6 = ((StringTokenizer)v5).nextToken();
            String v7 = null;
            if (((StringTokenizer)v5).hasMoreTokens()) {
                v7 = ((StringTokenizer)v5).nextToken();
            }
            param1.put(v6, v7);
        }
        return param0.substring(0, v2).trim();
    }

    public static /* synthetic */ HttpFieldHeader[] copyFields(MutableHttpFields param0, HttpFieldHeader[] param1) {
        param0.fieldMap = param1;
        return param1;
    }

    static {
        lastField.put("*", fieldNames);
        lastField.put("1.0", fieldNames);
        lastField.put("1", fieldNames);
        lastField.put("0.9", new Float("0.9"));
        lastField.put("0.8", new Float("0.8"));
        lastField.put("0.7", new Float("0.7"));
        lastField.put("0.66", new Float("0.66"));
        lastField.put("0.6", new Float("0.6"));
        lastField.put("0.5", new Float("0.5"));
        lastField.put("0.4", new Float("0.4"));
        lastField.put("0.33", new Float("0.33"));
        lastField.put("0.3", new Float("0.3"));
        lastField.put("0.2", new Float("0.2"));
        lastField.put("0.1", new Float("0.1"));
        lastField.put("0", fieldCache);
        lastField.put("0.0", fieldCache);
    }

    private class HttpFieldListIterator
    implements ListIterator<HttpFieldHeader> {
        public int fields;
        public int index = -1;

        private HttpFieldListIterator() {
        }

        @Override
        public boolean hasNext() {
            return this.fields != MutableHttpFields.this.size;
        }

        @Override
        public HttpFieldHeader next() {
            if (this.fields == MutableHttpFields.this.size) {
                throw new NoSuchElementException();
            }
            this.index = this.fields++;
            return MutableHttpFields.this.fieldMap[this.index];
        }

        @Override
        public void remove() {
            if (this.index < 0) {
                throw new IllegalStateException();
            }
            MutableHttpFields.this.setFieldLimit(this.index);
            ((MutableHttpFields)MutableHttpFields.this).fieldMap[((MutableHttpFields)MutableHttpFields.this).size] = null;
            this.fields = this.index;
            this.index = -1;
        }

        @Override
        public boolean hasPrevious() {
            return this.fields > 0;
        }

        @Override
        public HttpFieldHeader previous() {
            if (this.fields == 0) {
                throw new NoSuchElementException();
            }
            this.index = --this.fields;
            return MutableHttpFields.this.fieldMap[this.index];
        }

        @Override
        public int nextIndex() {
            return this.fields;
        }

        @Override
        public int previousIndex() {
            return this.fields - 1;
        }

        public void add(HttpFieldHeader param1) {
            if (this.index < 0) {
                throw new IllegalStateException();
            }
            if (param1 != null) {
                ((MutableHttpFields)MutableHttpFields.this).fieldMap[this.index] = param1;
                return;
            }
            this.remove();
        }

        public void set(HttpFieldHeader param1) {
            if (param1 != null) {
                MutableHttpFields mutableHttpFields = MutableHttpFields.this;
                MutableHttpFields.copyFields(mutableHttpFields, Arrays.copyOf(mutableHttpFields.fieldMap, MutableHttpFields.this.fieldMap.length + 1));
                System.arraycopy(MutableHttpFields.this.fieldMap, this.fields, MutableHttpFields.this.fieldMap, this.fields + 1, MutableHttpFields.this.size - this.fields);
                ((MutableHttpFields)MutableHttpFields.this).fieldMap[this.fields++] = param1;
                MutableHttpFields.this.size++;
                this.index = -1;
            }
        }

    }
}
