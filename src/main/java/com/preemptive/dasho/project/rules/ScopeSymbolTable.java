package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.model.ClassName;

public interface ScopeSymbolTable {
    public boolean isInstrumentationAnnotation(ClassName var1);

    public void checkAnnotationOnClass(ClassName var1, ClassName var2);

    public void checkAnnotationOnMethod(ClassName var1, ClassName var2, String var3);

    public void checkAnnotationProperty(String var1, ClassName var2, Object var3);

    public boolean isAnalyticsProperty(String var1);
}
