package com.preemptive.dasho.support.yaml;

import com.preemptive.dasho.project.rules.PropertyAccessKind;
import com.preemptive.dasho.support.reflect.TypeToken;
import com.preemptive.dasho.support.reflect.XmlSetter;
import java.lang.reflect.Constructor;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.Tags;

public class YamlTypeDescription {
    private static final Logger LOGGER = Logger.getLogger(YamlTypeDescription.class.getPackage().getName());
    private final Class<? extends Object> type;
    private Class<?> describedClass;
    private Tags tags;
    private transient BeanPropertyCache tagClass;
    private transient boolean checked;
    private Map<String, XmlSetter> propertyMap = Collections.emptyMap();
    public Set<String> excludedProperties = Collections.emptySet();
    public String[] tagPatterns = null;
    public PropertyAccessKind classLoader;

    public YamlTypeDescription(Class<? extends Object> param1, Tags param2, Class<?> param3) {
        this.type = param1;
        this.tags = param2;
        this.describedClass = param3;
        this.classLoader = null;
    }

    public YamlTypeDescription(Class<? extends Object> param1) {
        this(param1, null, null);
    }

    public Tags getTags() {
        return this.tags;
    }

    public Class<? extends Object> getType() {
        return this.type;
    }

    public String toString() {
        return "TypeDescription for " + this.getType() + " (tag='" + this.getTags() + "')";
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final void addProperties() {
        Collection<XmlSetter> v1 = this.propertyMap.values();
        Iterator<XmlSetter> v2 = v1.iterator();
        while (true) {
            if (!v2.hasNext()) {
                this.checked = true;
                return;
            }
            XmlSetter v3 = v2.next();
            {
                v3.setDelegate(this.getProperty(v3.getTypeName()));
                continue;
            }
        }
    }

    private final TypeToken getProperty(String param1) {
        if (this.tagClass != null) {
            if (this.classLoader == null) {
                return this.tagClass.findProperty(this.type, param1);
            }
            return this.tagClass.getProperty(this.type, param1, this.classLoader);
        }
        return null;
    }

    public TypeToken getPropertyWithTag(String param1) {
        TypeToken typeToken;
        if (!this.checked) {
            this.addProperties();
        }
        if (this.propertyMap.containsKey(param1)) {
            typeToken = this.propertyMap.get(param1);
            return typeToken;
        }
        typeToken = this.getProperty(param1);
        return typeToken;
    }

    public void setTagType(BeanPropertyCache param1) {
        this.tagClass = param1;
    }

    public boolean checkTag(String param1, Node param2) {
        return false;
    }

    public boolean put(Object param1, String param2, Object param3) throws Exception {
        return false;
    }

    public Object getPropertyValue(Node param1) {
        if (this.describedClass == null) return null;
        try {
            Constructor<?> v2 = this.describedClass.getDeclaredConstructor(new Class[0]);
            v2.setAccessible(true);
            return v2.newInstance(new Object[0]);
        }
        catch (Exception v2) {
            LOGGER.fine(v2.getLocalizedMessage());
            this.describedClass = null;
            return null;
        }
    }

    public Object setProperty(String param1, Node param2) {
        return null;
    }

    public Object checkProperty(Object param1) {
        return param1;
    }
}
