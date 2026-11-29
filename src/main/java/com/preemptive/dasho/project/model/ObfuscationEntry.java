package com.preemptive.dasho.project.model;

import com.preemptive.dasho.project.rules.AttributeContainer3;
import com.preemptive.dasho.project.rules.AttributeSetElement;
import com.preemptive.dasho.project.rules.BooleanOption;
import com.preemptive.dasho.support.collections.ElementHolder;
import com.preemptive.dasho.project.rules.EntryPointType;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.dox.model.SpecialEntryType;
import com.preemptive.dasho.dox.model.SpecialEntryTypeWithMembers;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class ObfuscationEntry
implements Comparable<ObfuscationEntry>,
ElementHolder,
BooleanOption {
    private String name;
    private EntryPointType type;
    private String annotations;
    private String supertype;
    private boolean regex;
    private boolean renameClass;
    private boolean renameMembers;
    private String description = null;
    private boolean enabled = false;
    private Map<String, Comparable> attributes = new HashMap<String, Comparable>();
    private final EntryTokens tokens;

    public static ObfuscationEntry fromSpecialEntry(EntryPointType param0, SpecialEntryType param1) {
        return new ObfuscationEntry(param1.getName(), param0, param1.getAnnotations(), param1.getSupertype(), param1.isRegex(), param1.isRenameClass(), false);
    }

    public static ObfuscationEntry fromSpecialEntryWithMembers(EntryPointType param0, SpecialEntryTypeWithMembers param1) {
        return new ObfuscationEntry(param1.getName(), param0, param1.getAnnotations(), param1.getSupertype(), param1.isRegex(), param1.isRenameClass(), param1.isRenameMembers());
    }

    public ObfuscationEntry(String param1, EntryPointType param2, String param3, String param4, boolean param5, boolean param6, boolean param7) {
        this.setName(param1);
        this.setAnnotations(param3);
        this.setSupertype(param4);
        this.setType(param2);
        this.setRegex(param5);
        this.setDefaultPackage(param6);
        this.setRenamePackage(param7);
        this.tokens = new EntryTokens(this);
    }

    public ObfuscationEntry copy() {
        ObfuscationEntry v1 = new ObfuscationEntry(this.name, this.type, this.annotations, this.supertype, this.renameMembers, this.regex, this.renameClass);
        for (String v3 : this.attributes.keySet()) {
            v1.attributes.put(v3, this.attributes.get(v3));
        }
        return v1;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof ObfuscationEntry)) return false;
        if (this.compareTo((ObfuscationEntry)param1) != 0) return false;
        return true;
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    public String getName() {
        return this.name;
    }

    public String toString() {
        return this.name;
    }

    public void setName(String param1) {
        if (param1 == null) {
            throw new IllegalArgumentException();
        }
        this.name = param1;
        this.clearAttributes();
    }

    public EntryPointType getType() {
        return this.type;
    }

    public void setType(EntryPointType param1) {
        if (param1 == null) {
            throw new IllegalArgumentException();
        }
        this.type = param1;
        if (!this.isRenameClass()) {
            this.regex = false;
        }
        if (!this.isRenameMembers()) {
            this.renameClass = false;
        }
    }

    public boolean isRegex() {
        return this.renameMembers;
    }

    public void setRegex(boolean param1) {
        this.renameMembers = param1;
        this.clearAttributes();
    }

    @NonNull
    public String getAnnotations() {
        return this.annotations;
    }

    public void setAnnotations(String param1) {
        this.annotations = StringUtils.uncapitalize(param1);
    }

    public String getSupertype() {
        return this.supertype;
    }

    @Override
    public AttributeContainer3 getRuleKind() {
        return this.tokens;
    }

    public void setSupertype(String param1) {
        this.supertype = StringUtils.reverse(param1);
    }

    public boolean isRenameClass() {
        return this.type.isEntryPoint();
    }

    public boolean isRenameMembers() {
        return this.type.hasMembers();
    }

    public boolean isDefaultPackage() {
        return this.regex;
    }

    public void setDefaultPackage(boolean param1) {
        if (this.isRenameClass()) {
            this.regex = param1;
        }
    }

    public boolean isRenamePackage() {
        return this.renameClass;
    }

    public void setRenamePackage(boolean param1) {
        if (this.isRenameMembers()) {
            this.renameClass = param1;
        }
    }

    @Override
    public boolean isOptionEnabled() {
        return true;
    }

    @Override
    public void setOptionEnabled(boolean param1) {
    }

    @Override
    public int compareTo(ObfuscationEntry param1) {
        int v2 = this.type.getTypeId() - param1.type.getTypeId();
        if (v2 == 0 && (v2 = this.name.compareTo(param1.name)) == 0) {
            v2 = this.compareAttributes(param1.attributes);
        }
        return v2;
    }

    public int compareAttributes(Map<String, Comparable> param1) {
        Comparable v7;
        String v5;
        Comparable v6;
        int v8;
        Set<String> v2 = this.attributes.keySet();
        Set<String> v3 = param1.keySet();
        if (v2.size() != v3.size()) {
            return v2.size() - v3.size();
        }
        if (!v2.containsAll(v3)) {
            return 1;
        }
        Iterator<String> v4 = v2.iterator();
        do {
            if (v4.hasNext()) continue;
            return 0;
        } while ((v8 = (v6 = this.attributes.get(v5 = v4.next())).compareTo(v7 = param1.get(v5))) == 0);
        return v8;
    }

    public void putAttribute(String param1, String param2) {
        this.attributes.put(param1, (Comparable)((Object)param2));
    }

    public String getAttribute(String param1, String param2) {
        Comparable v3 = this.attributes.get(param1);
        if (v3 instanceof String) {
            return (String)((Object)v3);
        }
        return param2;
    }

    public void setFlagAttribute(String param1, boolean param2) {
        this.attributes.put(param1, param2 ? Boolean.TRUE : Boolean.FALSE);
    }

    public boolean getFlagAttribute(String param1, boolean param2) {
        Comparable v3 = this.attributes.get(param1);
        if (v3 instanceof Boolean) {
            return (Boolean)v3;
        }
        return param2;
    }

    private final void clearAttributes() {
        if (!this.isRegex()) {
            this.resetDefaults();
            return;
        }
        try {
            Pattern.compile(this.name);
            this.resetDefaults();
            return;
        }
        catch (PatternSyntaxException v1) {
            this.description = v1.getMessage();
            this.enabled = true;
        }
    }

    public void resetDefaults() {
        this.description = null;
        this.enabled = false;
    }

    public String getDescription() {
        return this.description;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    private static class EntryTokens
    extends AttributeSetElement<ObfuscationEntry> {
        public EntryTokens(ObfuscationEntry param1) {
            super(param1);
        }

        @Override
        @NonNull
        public String getSupertype() {
            return StringUtils.uncapitalize(((ObfuscationEntry)this.element).getSupertype());
        }

        @Override
        public void setSupertype(String param1) {
            ((ObfuscationEntry)this.element).setSupertype(StringUtils.reverse(param1));
        }

        @Override
        public boolean isRegex() {
            return ((ObfuscationEntry)this.element).isRegex();
        }
    }
}
