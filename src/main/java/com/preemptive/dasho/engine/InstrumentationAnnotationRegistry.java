package com.preemptive.dasho.engine;

import com.preemptive.annotation.instrumentation.DebugEnabledCheck;
import com.preemptive.annotation.instrumentation.DebugEnabledResponse;
import com.preemptive.annotation.instrumentation.DebuggingCheck;
import com.preemptive.annotation.instrumentation.DebuggingResponse;
import com.preemptive.annotation.instrumentation.EmulatorCheck;
import com.preemptive.annotation.instrumentation.EmulatorResponse;
import com.preemptive.annotation.instrumentation.ExpiryKeyFile;
import com.preemptive.annotation.instrumentation.HookCheck;
import com.preemptive.annotation.instrumentation.HookResponse;
import com.preemptive.annotation.instrumentation.RootCheck;
import com.preemptive.annotation.instrumentation.RootResponse;
import com.preemptive.annotation.instrumentation.ShelfLifeCheck;
import com.preemptive.annotation.instrumentation.TamperCheck;
import com.preemptive.annotation.instrumentation.TamperResponse;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.project.rules.ScopeSymbolTable;
import com.preemptive.exception.DashOError;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class InstrumentationAnnotationRegistry
implements ScopeSymbolTable {
    private static final Set<String> INSTRUMENTATION_ANNOTATIONS = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(DebugEnabledCheck.class.getSimpleName(), DebugEnabledResponse.class.getSimpleName(), DebuggingCheck.class.getSimpleName(), DebuggingResponse.class.getSimpleName(), EmulatorCheck.class.getSimpleName(), EmulatorResponse.class.getSimpleName(), ExpiryKeyFile.class.getSimpleName(), HookCheck.class.getSimpleName(), HookResponse.class.getSimpleName(), RootCheck.class.getSimpleName(), RootResponse.class.getSimpleName(), ShelfLifeCheck.class.getSimpleName(), TamperCheck.class.getSimpleName(), TamperResponse.class.getSimpleName())));
    private static final Set<String> ANALYTICS_PROPERTIES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList("Application", "ApplicationId", "ApplicationInstanceIdSource", "ApplicationName", "ApplicationType", "ApplicationVersion", "ApplicationVersionSource", "Binary", "BinaryId", "BinaryName", "BinaryVersion", "BinaryVersionSource", "Company", "CompanyId", "CompanyName", "EndPoint", "ExpiryDate", "ExpiryPeriod", "ExpiryTokenSource", "FlowControl", "OptInSource", "PropertySource", "SendInterval", "StartDateSource", "UseSSL", "WarningDate", "WarningPeriod")));
    private static final Map<String, String> REMOVED_ANNOTATIONS;

    @Override
    public boolean isInstrumentationAnnotation(ClassName param1) {
        if (param1 == null) return false;
        if (!param1.getPackageName().equals("com.preemptive.annotation.instrumentation")) return false;
        return true;
    }

    @Override
    public void checkAnnotationOnClass(ClassName param1, ClassName param2) {
        String v4;
        String v3 = param1.getSimpleName();
        if (!this.isRemoved(v3)) return;
        if (REMOVED_ANNOTATIONS.containsKey(v3)) {
            v4 = String.format(REMOVED_ANNOTATIONS.get(v3), String.format("on class \"%s\"", param2.getDottedName()));
            throw new DashOError(v4);
        }
        v4 = String.format("PreEmptive Analytics features have been removed from PreEmptive Protection DashO. The instrumentation annotation @%s on class \"%s\" is not permitted.", v3, param2.getDottedName());
        throw new DashOError(v4);
    }

    @Override
    public void checkAnnotationOnMethod(ClassName param1, ClassName param2, String param3) {
        String v5;
        String v4 = param1.getSimpleName();
        if (!this.isRemoved(v4)) return;
        if (REMOVED_ANNOTATIONS.containsKey(v4)) {
            v5 = String.format(REMOVED_ANNOTATIONS.get(v4), String.format("on method \"%s\" in class \"%s\"", param3, param2.getDottedName()));
            throw new DashOError(v5);
        }
        v5 = String.format("PreEmptive Analytics features have been removed from PreEmptive Protection DashO. The instrumentation annotation @%s on method \"%s\" in class \"%s\" is not permitted.", v4, param3, param2.getDottedName());
        throw new DashOError(v5);
    }

    @Override
    public void checkAnnotationProperty(String param1, ClassName param2, Object param3) {
        boolean v4;
        boolean bl = v4 = Boolean.class.isInstance(param3) && (Boolean)param3 == false;
        if (param1.equals("sendMessage") && !v4) {
            throw new DashOError(String.format("PreEmptive Analytics features have been removed from PreEmptive Protection DashO. The property \"%s\" on @%s is no longer supported.", param1, param2.getSimpleName()));
        }
    }

    private final boolean isRemoved(String param1) {
        return !INSTRUMENTATION_ANNOTATIONS.contains(param1) && !ANALYTICS_PROPERTIES.contains(param1);
    }

    @Override
    public boolean isAnalyticsProperty(String param1) {
        return ANALYTICS_PROPERTIES.contains(param1);
    }

    static {
        HashMap<String, String> v0 = new HashMap<String, String>();
        v0.put("SignerInfo", "The annotation @SignerInfo %s has been removed. Please use properties on @TamperCheck.");
        v0.put("ExpiryCheck", "The annotation @ExpiryCheck %s has been removed. Please use @ShelfLifeCheck.");
        REMOVED_ANNOTATIONS = Collections.unmodifiableMap(v0);
    }
}
