package com.preemptive.dasho;

import com.preemptive.dasho.AttributeSelection;
import java.util.Arrays;
import java.util.List;

public final class AttributeSelection2
extends AttributeSelection {
    private static final List<String> ALL_ATTRIBUTES = Arrays.asList("Exceptions", "Signature", "Deprecated", "Synthetic", "EnclosingMethod", "RuntimeVisibleAnnotations", "RuntimeInvisibleAnnotations", "RuntimeVisibleParameterAnnotations", "RuntimeInvisibleParameterAnnotations", "AnnotationDefault", "InnerClasses", "MethodParameters", "Unknown");
    private static final List<String> DEFAULT_ATTRIBUTES = Arrays.asList("Deprecated", "Synthetic", "RuntimeInvisibleAnnotations", "RuntimeInvisibleParameterAnnotations");

    public AttributeSelection2(String param1) {
        super(ALL_ATTRIBUTES, param1);
    }

    @Override
    public String getAttributeName() {
        return "attributes";
    }

    public AttributeSelection2 resetToDefault() {
        this.selectedValues.clear();
        this.selectedValues.addAll(DEFAULT_ATTRIBUTES);
        return this;
    }

    public boolean isDefault() {
        return this.selectedValues.size() == DEFAULT_ATTRIBUTES.size() && this.selectedValues.containsAll(DEFAULT_ATTRIBUTES);
    }

    public void includeMethodParameters() {
        this.add("MethodParameters");
    }

    public boolean hasUnknown() {
        return this.contains("Unknown");
    }
}

