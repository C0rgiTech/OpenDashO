package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationClassesRule;
import com.preemptive.dasho.BooleanFlagParser;
import com.preemptive.dasho.InjectionSettings;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.dox.model.InjectionType;
import com.preemptive.dasho.dox.model.InstrumentationType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import java.util.ArrayList;
import java.util.List;

public final class InstrumentationConfig {
    private final ObjectFactory instrumentations;
    private Project defaultInstrumentation;

    public InstrumentationConfig(Project param1, ObjectFactory param2) {
        this.defaultInstrumentation = param1;
        this.instrumentations = param2;
    }

    public List<AnnotationClassesRule> getInstrumentations() {
        InstrumentationType v1 = this.getInstrumentation();
        if (v1 != null) {
            return AnnotationClassesRule.createModels(v1.getClasses(), this.instrumentations);
        }
        return new ArrayList<AnnotationClassesRule>();
    }

    public void setInstrumentations(List param1) {
        InstrumentationType v2 = this.getInstrumentation();
        if (param1 != null && !param1.isEmpty()) {
            if (v2 == null) {
                v2 = this.getDefaultInstrumentation();
            }
            v2.getClasses().clear();
            v2.getClasses().addAll(AnnotationClassesRule.toXmlTypes(param1));
            return;
        }
        if (v2 == null) return;
        v2.getClasses().clear();
        this.addInstrumentation(v2);
    }

    public final void addInstrumentation(InstrumentationType param1) {
        InjectionType v3;
        InjectionSettings v2 = this.defaultInstrumentation.getInjectionSettings();
        if (param1 != null && param1.getEndpoint() == null && param1.getRuntime() == null && param1.getCompany() == null && param1.getApplication() == null && param1.getExpiry() == null && param1.getClasses().isEmpty() && !this.isEnabled() && param1.isHonorAnnotations() && param1.isStripAnnotations() && param1.isFullData() && param1.isSendMessages() && param1.isSupportOffline() && !param1.isOmitPII() && (v3 = v2.getInjection()) != null) {
            v3.setInstrumentation(null);
        }
        v2.cleanupIfEmpty();
    }

    public final InstrumentationType getInstrumentation() {
        InjectionType v1 = this.defaultInstrumentation.getInjectionSettings().getInjection();
        if (v1 == null) {
            return null;
        }
        return v1.getInstrumentation();
    }

    public final InstrumentationType getDefaultInstrumentation() {
        InstrumentationType v1 = this.defaultInstrumentation.getObjectFactory().createInstrumentationType();
        this.defaultInstrumentation.getInjectionSettings().getOrCreateInjection().setInstrumentation(v1);
        return v1;
    }

    private final boolean isEnabled() {
        InstrumentationType v1 = this.getInstrumentation();
        if (v1 == null) return false;
        if (!BooleanFlagParser.isEnabled(v1.getOption())) return false;
        return true;
    }
}

