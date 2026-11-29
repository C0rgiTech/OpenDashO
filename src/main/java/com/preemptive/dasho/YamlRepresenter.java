package com.preemptive.dasho;

import com.preemptive.dasho.BaseConstructor;
import com.preemptive.dasho.GraphVisitor;
import com.preemptive.dasho.YamlDumperOptions;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;
import java.util.regex.Pattern;
import org.yaml.snakeyaml.nodes.Tags;

public class YamlRepresenter
extends BaseConstructor {
    public Map<Class<? extends Object>, Tags> yamlRepresenters;
    public TimeZone defaultTimeZone = null;
    public YamlDumperOptions.NonPrintableStyle timeDefinition;
    private static final Pattern MULTILINE_PATTERN = Pattern.compile("\n|\u0085|\u2028|\u2029");

    public YamlRepresenter() {
        this(new YamlDumperOptions());
    }

    public YamlRepresenter(YamlDumperOptions param1) {
        this.currentConstructor = new NullRepresenter();
        this.constructors.put(String.class, new StringRepresenter());
        this.constructors.put(Boolean.class, new BooleanRepresenter());
        this.constructors.put(Character.class, new StringRepresenter());
        this.constructors.put(UUID.class, new UuidRepresenter());
        this.constructors.put(byte[].class, new ByteArrayRepresenter());
        PrimitiveArrayRepresenter v2 = new PrimitiveArrayRepresenter();
        this.constructors.put(short[].class, v2);
        this.constructors.put(int[].class, v2);
        this.constructors.put(long[].class, v2);
        this.constructors.put(float[].class, v2);
        this.constructors.put(double[].class, v2);
        this.constructors.put(char[].class, v2);
        this.constructors.put(boolean[].class, v2);
        this.recursiveConstructors.put(Number.class, new NumberRepresenter());
        this.recursiveConstructors.put(List.class, new ListRepresenter());
        this.recursiveConstructors.put(Map.class, new MapRepresenter());
        this.recursiveConstructors.put(Set.class, new SetRepresenter());
        this.recursiveConstructors.put(Iterator.class, new IteratorRepresenter());
        this.recursiveConstructors.put(new Object[0].getClass(), new ObjectArrayRepresenter());
        this.recursiveConstructors.put(Date.class, new DateRepresenter());
        this.recursiveConstructors.put(Enum.class, new EnumRepresenter());
        this.recursiveConstructors.put(Calendar.class, new DateRepresenter());
        this.yamlRepresenters = new HashMap<Class<? extends Object>, Tags>();
        this.timeDefinition = param1.getNonPrintableStyle();
    }

    public void setDefaultTimeZone(TimeZone param1) {
        this.defaultTimeZone = param1;
    }

    protected class UuidRepresenter
    implements GraphVisitor {
    }

    protected class ByteArrayRepresenter
    implements GraphVisitor {
    }

    protected class EnumRepresenter
    implements GraphVisitor {
    }

    protected class DateRepresenter
    implements GraphVisitor {
    }

    protected class SetRepresenter
    implements GraphVisitor {
    }

    protected class MapRepresenter
    implements GraphVisitor {
    }

    protected class PrimitiveArrayRepresenter
    implements GraphVisitor {
    }

    protected class ObjectArrayRepresenter
    implements GraphVisitor {
    }

    protected class IteratorRepresenter
    implements GraphVisitor {
    }

    protected class ListRepresenter
    implements GraphVisitor {
    }

    protected class NumberRepresenter
    implements GraphVisitor {
    }

    protected class BooleanRepresenter
    implements GraphVisitor {
    }

    protected class StringRepresenter
    implements GraphVisitor {
    }

    protected class NullRepresenter
    implements GraphVisitor {
    }
}

