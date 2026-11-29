package com.preemptive.dasho;

import com.preemptive.dasho.HttpHeaderValue;
import com.preemptive.dasho.StringList;
import java.util.Objects;
import org.eclipse.jetty.http.HttpHeader;

public class HttpFieldHeader {
    private final HttpHeader header;
    private final String value;
    private final String name;
    private int length = 0;

    public HttpFieldHeader(HttpHeader param1, String param2, String param3) {
        this.header = param1;
        this.value = this.header != null && param2 == null ? this.header.getHeaderName() : Objects.requireNonNull(param2, "name");
        this.name = param3;
    }

    public HttpFieldHeader(HttpHeader param1, String param2) {
        this(param1, param1.getHeaderName(), param2);
    }

    public HttpFieldHeader(HttpHeader param1, HttpHeaderValue param2) {
        this(param1, param1.getHeaderName(), param2.asString());
    }

    public HttpFieldHeader(String param1, String param2) {
        this(HttpHeader.HEADER_MAP.getFirst(param1), param1, param2);
    }

    public HttpHeader getHeader() {
        return this.header;
    }

    public String getValue() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }

    public long getLongValue() {
        return Long.parseLong(this.name);
    }

    public String[] getValues() {
        if (this.name == null) {
            return null;
        }
        StringList v1 = new StringList(false, this.name);
        return v1.getSortedValues().toArray(new String[v1.size()]);
    }

    /*
     * Exception decompiling
     */
    public boolean containsValue(String param1) {
        if (param1 == null || param1.isEmpty()) {
            return false;
        }
        String v1 = this.name;
        if (v1 == null) {
            return false;
        }
        StringBuilder v2 = new StringBuilder();
        boolean v3 = false;
        int v4 = v1.length();
        for (int v5 = 0; v5 < v4; ++v5) {
            char v6 = v1.charAt(v5);
            if (v3) {
                if (v6 == '\\' && v5 + 1 < v4) {
                    v2.append(v1.charAt(++v5));
                    continue;
                }
                if (v6 == '"') {
                    v3 = false;
                    continue;
                }
                v2.append(v6);
                continue;
            }
            if (v6 == '"') {
                v3 = true;
                continue;
            }
            if (v6 == ',' || v6 == ';' || v6 == ' ' || v6 == '\t') {
                if (v2.length() > 0) {
                    if (v2.toString().equalsIgnoreCase(param1)) {
                        return true;
                    }
                    v2.setLength(0);
                }
                continue;
            }
            v2.append(v6);
        }
        return v2.length() > 0 && v2.toString().equalsIgnoreCase(param1);
    }

    public String toString() {
        String v1 = this.getName();
        return this.getValue() + ": " + (v1 == null ? "" : v1);
    }

    public boolean equals(HttpFieldHeader param1) {
        if (param1 == null) {
            return false;
        }
        if (param1 == this) {
            return true;
        }
        if (this.header != null && this.header == param1.getHeader()) {
            return true;
        }
        return this.value.equalsIgnoreCase(param1.getValue());
    }

    public boolean hasValue(String param1) {
        return this.value.equalsIgnoreCase(param1);
    }

    private final int getHashCode() {
        int v1 = this.length;
        int v2 = this.value.length();
        if (v1 != 0 || v2 <= 0) return v1;
        int v3 = 0;
        while (true) {
            char v4;
            if (v3 < v2) {
                v4 = this.value.charAt(v3);
                if (v4 >= 'a' && v4 <= 'z') {
                    v4 = (char)(v4 - 32);
                }
            } else {
                this.length = v1;
                return v1;
            }
            v1 = 31 * v1 + v4;
            ++v3;
        }
    }

    public int hashCode() {
        int v1 = Objects.hashCode(this.name);
        if (this.header == null) {
            return v1 ^ this.getHashCode();
        }
        return v1 ^ this.header.hashCode();
    }

    public boolean equals(Object param1) {
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof HttpFieldHeader)) {
            return false;
        }
        HttpFieldHeader v2 = (HttpFieldHeader)param1;
        if (this.header != v2.getHeader()) {
            return false;
        }
        if (this.value.equalsIgnoreCase(v2.getValue())) {
            return Objects.equals(this.name, v2.getName());
        }
        return false;
    }

    public static class LongHttpFieldHeader
    extends HttpFieldHeader {
        private final long longValue;

        public LongHttpFieldHeader(HttpHeader param1, String param2, String param3, long param4) {
            super(param1, param2, param3);
            this.longValue = param4;
        }

        public LongHttpFieldHeader(HttpHeader param1, String param2, long param3) {
            this(param1, param2, Long.toString(param3), param3);
        }

        public LongHttpFieldHeader(HttpHeader param1, long param2) {
            this(param1, param1.getHeaderName(), param2);
        }

        @Override
        public long getLongValue() {
            return this.longValue;
        }
    }
}

