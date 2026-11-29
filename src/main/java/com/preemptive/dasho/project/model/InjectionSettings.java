package com.preemptive.dasho.project.model;

import com.preemptive.dasho.support.validation.BooleanFlagParser;
import com.preemptive.dasho.engine.protection.ShelfLifeTarget;
import com.preemptive.dasho.dox.model.ChecksType;
import com.preemptive.dasho.dox.model.InjectionType;

public class InjectionSettings {
    private final Project project;

    public InjectionSettings(Project param1) {
        this.project = param1;
    }

    public InjectionStatus getStatus() {
        InjectionType v1 = this.getInjection();
        if (v1 == null) return InjectionStatus.INJECTION_DISABLED;
        if (!BooleanFlagParser.isEnabled(v1.getOption())) {
            return InjectionStatus.INJECTION_DISABLED;
        }
        boolean v2 = false;
        ChecksType v3 = v1.getChecks();
        if (v3 != null) {
            v2 = !v3.getTamperCheckOrTamperResponseOrDebuggingCheck().isEmpty();
        }
        if (v1.isHonorAnnotations()) return InjectionStatus.INJECTION_ENABLED;
        if (v1.isStripAnnotations()) return InjectionStatus.INJECTION_ENABLED;
        if (!v2) return InjectionStatus.NO_NEED;
        return InjectionStatus.INJECTION_ENABLED;
    }

    public boolean isInjectionActive() {
        switch (this.getStatus()) {
            default: {
                return false;
            }
            case INJECTION_ENABLED:
            case NO_NEED:
        }
        return true;
    }

    public boolean hasInjection() {
        InjectionType v1 = this.getInjection();
        if (v1 == null) return false;
        if (!BooleanFlagParser.isEnabled(v1.getOption())) return false;
        return true;
    }

    public void setEnabled(boolean param1) {
        boolean v2 = this.hasInjection();
        InjectionType v3 = this.getInjection();
        if (!param1) {
            if (v3 != null) {
                v3.setOption("off");
                this.cleanupIfEmpty();
                this.project.fireBooleanChange("inst.enabled", v2, param1);
            }
        } else {
            if (v3 == null) {
                v3 = this.createInjection();
            }
            v3.setOption(null);
            this.cleanupIfEmpty();
            this.project.fireBooleanChange("inst.enabled", v2, param1);
        }
        this.cleanupIfEmpty();
    }

    public ShelfLifeTarget getTarget() {
        ShelfLifeTarget shelfLifeTarget;
        InjectionType v1 = this.getInjection();
        if (v1 == null) {
            return ShelfLifeTarget.JAVA;
        }
        InjectionType.Runtime v2 = v1.getRuntime();
        if (v2 == null) {
            shelfLifeTarget = ShelfLifeTarget.JAVA;
            return shelfLifeTarget;
        }
        shelfLifeTarget = ShelfLifeTarget.fromName(v2.getTarget());
        return shelfLifeTarget;
    }

    public void setTarget(ShelfLifeTarget param1) {
        InjectionType v2 = this.getOrCreateInjection();
        InjectionType.Runtime v3 = v2.getRuntime();
        if (param1 != null && param1 != ShelfLifeTarget.JAVA) {
            if (v3 == null) {
                v3 = this.createRuntime(v2);
            }
            v3.setTarget(param1.toString());
        } else if (v3 != null) {
            v3.setTarget(null);
        }
        this.cleanupRuntime(v3);
    }

    public boolean isStripAnnotations() {
        InjectionType v1 = this.getInjection();
        return v1 != null && v1.isStripAnnotations();
    }

    public void setStripAnnotations(boolean param1) {
        if (param1) {
            this.getOrCreateInjection().setStripAnnotations(Boolean.valueOf(true));
        } else {
            InjectionType v2 = this.getInjection();
            if (v2 != null) {
                v2.setStripAnnotations(Boolean.valueOf(false));
            }
        }
        this.cleanupIfEmpty();
    }

    public boolean isHonorAnnotations() {
        InjectionType v1 = this.getInjection();
        return v1 != null && v1.isHonorAnnotations();
    }

    public void setHonorAnnotations(boolean param1) {
        InjectionType v2 = this.getInjection();
        if (!param1) {
            if (v2 != null) {
                v2.setHonorAnnotations(Boolean.valueOf(false));
            }
        } else {
            if (v2 == null) {
                v2 = this.createInjection();
            }
            v2.setHonorAnnotations(Boolean.valueOf(true));
        }
        this.cleanupIfEmpty();
    }

    public final void cleanupIfEmpty() {
        InjectionType v1 = this.project.getDashoModel().getInjection();
        if (v1 != null && v1.getChecks() == null && v1.getInstrumentation() == null && v1.getShelflife() == null && v1.getRuntime() == null && !this.hasInjection()) {
            this.project.getDashoModel().setInjection(null);
        }
    }

    public final InjectionType getInjection() {
        return this.project.getDashoModel().getInjection();
    }

    public final InjectionType getOrCreateInjection() {
        InjectionType v1 = this.getInjection();
        if (v1 == null) {
            v1 = this.createInjection();
        }
        return v1;
    }

    public final InjectionType createInjection() {
        InjectionType v1 = this.project.getObjectFactory().createInjectionType();
        this.project.getDashoModel().setInjection(v1);
        v1.setOption("off");
        return v1;
    }

    private final InjectionType.Runtime createRuntime(InjectionType param1) {
        InjectionType.Runtime v2 = this.project.getObjectFactory().createInjectionTypeRuntime();
        param1.setRuntime(v2);
        return v2;
    }

    private final void cleanupRuntime(InjectionType.Runtime param1) {
        if (param1 != null && param1.getTarget().equals(ShelfLifeTarget.JAVA.toString())) {
            InjectionType v2 = this.getInjection();
            v2.setRuntime(null);
            this.cleanupIfEmpty();
        }
    }

    public static enum InjectionStatus {
        INJECTION_DISABLED,
        INJECTION_ENABLED,
        NO_NEED;

    }
}
