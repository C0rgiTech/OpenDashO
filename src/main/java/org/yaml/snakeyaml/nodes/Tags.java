package org.yaml.snakeyaml.nodes;

import com.preemptive.dasho.support.http.UriCodec;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.yaml.snakeyaml.error.YAMLException;

public final class Tags {
    public static final Tags YAML = new Tags("tag:yaml.org,2002:yaml");
    public static final Tags MERGE = new Tags("tag:yaml.org,2002:merge");
    public static final Tags SET = new Tags("tag:yaml.org,2002:set");
    public static final Tags PAIRS = new Tags("tag:yaml.org,2002:pairs");
    public static final Tags OMAP = new Tags("tag:yaml.org,2002:omap");
    public static final Tags BINARY = new Tags("tag:yaml.org,2002:binary");
    public static final Tags INT = new Tags("tag:yaml.org,2002:int");
    public static final Tags FLOAT = new Tags("tag:yaml.org,2002:float");
    public static final Tags TIMESTAMP = new Tags("tag:yaml.org,2002:timestamp");
    public static final Tags BOOL = new Tags("tag:yaml.org,2002:bool");
    public static final Tags NULL = new Tags("tag:yaml.org,2002:null");
    public static final Tags STR = new Tags("tag:yaml.org,2002:str");
    public static final Tags SEQ = new Tags("tag:yaml.org,2002:seq");
    public static final Tags MAP = new Tags("tag:yaml.org,2002:map");
    public static final Map<Tags, Set<Class<?>>> TAG_CLASSES = new HashMap();
    private final String tagValue;
    private boolean customTag = false;

    public Tags(String param1) {
        if (param1 == null) {
            throw new NullPointerException("Tag must be provided.");
        }
        if (param1.length() == 0) {
            throw new IllegalArgumentException("Tag must not be empty.");
        }
        if (param1.trim().length() != param1.length()) {
            throw new IllegalArgumentException("Tag must not contain leading or trailing spaces.");
        }
        this.tagValue = UriCodec.encode(param1);
        this.customTag = !param1.startsWith("tag:yaml.org,2002:");
    }

    public Tags(Class<? extends Object> param1) {
        if (param1 == null) {
            throw new NullPointerException("Class for tag must be provided.");
        }
        this.tagValue = "tag:yaml.org,2002:" + UriCodec.encode(param1.getName());
    }

    public boolean isCustomTag() {
        return this.customTag;
    }

    public String getValue() {
        return this.tagValue;
    }

    public boolean startsWith(String param1) {
        return this.tagValue.startsWith(param1);
    }

    public String getClassName() {
        if (!this.tagValue.startsWith("tag:yaml.org,2002:")) {
            throw new YAMLException("Invalid tag: " + this.tagValue);
        }
        return UriCodec.decode(this.tagValue.substring(18));
    }

    public String toString() {
        return this.tagValue;
    }

    public boolean equals(Object param1) {
        if (param1 instanceof Tags) {
            return this.tagValue.equals(((Tags)param1).getValue());
        }
        return false;
    }

    public int hashCode() {
        return this.tagValue.hashCode();
    }

    public boolean isMappedType(Class<?> param1) {
        Set<Class<?>> v2 = TAG_CLASSES.get(this);
        if (v2 != null) {
            return v2.contains(param1);
        }
        return false;
    }

    static {
        HashSet<Class<?>> v0 = new HashSet<Class<?>>();
        v0.add(Double.class);
        v0.add(Float.class);
        v0.add(BigDecimal.class);
        TAG_CLASSES.put(FLOAT, v0);
        HashSet<Class<?>> v1 = new HashSet<Class<?>>();
        v1.add(Integer.class);
        v1.add(Long.class);
        v1.add(BigInteger.class);
        TAG_CLASSES.put(INT, v1);
        HashSet v2 = new HashSet();
        v2.add(Date.class);
        try {
            v2.add(Class.forName("java.sql.Date"));
            v2.add(Class.forName("java.sql.Timestamp"));
        }
        catch (ClassNotFoundException classNotFoundException) {}
        TAG_CLASSES.put(TIMESTAMP, v2);
    }
}

