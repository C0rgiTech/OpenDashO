package com.preemptive.dasho;

import com.preemptive.dasho.AbstractCheckAdapter;
import com.preemptive.dasho.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.UnsupportedServiceHandler;
import org.objectweb.asm.Type;

public class StopwatchCheck
extends UnsupportedServiceHandler {
    private String name;
    private final boolean enabled;
    private int startNanos = -1;
    private int stopNanos = -1;
    private boolean started;

    public StopwatchCheck(String param1, InstrumentationGeneratorAdapter param2) {
        this.name = param1;
        this.enabled = !AbstractCheckAdapter.logMode.isEnabled();
        this.applyRule(param2);
    }

    public void startTiming(String param1) {
        this.withName(param1);
        this.checkTiming();
    }

    public void checkTiming() {
        if (this.enabled) {
            return;
        }
        if (this.started) {
            this.visitVarInsnName("Internal inconsistency, timer already started.");
        }
        this.started = true;
        this.pushThis();
        if (this.startNanos == -1) {
            this.startNanos = this.newLocalOfType(Type.LONG_TYPE);
            return;
        }
        this.setLocalType(this.startNanos, Type.LONG_TYPE);
    }

    public StopwatchCheck start() {
        if (this.enabled) {
            return this;
        }
        if (!this.started) {
            this.visitVarInsnName("Internal inconsistency, timer not started.");
        }
        this.pushThis();
        this.getLocalType(this.startNanos, Type.LONG_TYPE);
        this.storeLocal(100, Type.LONG_TYPE);
        if (this.stopNanos == -1) {
            this.stopNanos = this.newLocalOfType(Type.LONG_TYPE);
        } else {
            this.setLocalType(this.stopNanos, Type.LONG_TYPE);
        }
        this.pushStringWithArgs("Check Timing for " + this.name + ": %s", new Integer[]{this.stopNanos});
        this.started = false;
        return this;
    }

    public StopwatchCheck withName(String param1) {
        if (this.enabled) {
            return this;
        }
        if (this.started) {
            this.visitVarInsnName("Internal inconsistency, timer is still in use.");
        }
        this.name = param1;
        return this;
    }

    public StopwatchCheck stop() {
        if (this.enabled) {
            return this;
        }
        if (this.started) {
            this.visitVarInsnName("Internal inconsistency, timer is still in use.");
        }
        this.startNanos = -1;
        this.stopNanos = -1;
        return this;
    }
}

