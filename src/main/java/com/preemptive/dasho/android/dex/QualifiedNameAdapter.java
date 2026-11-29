package com.preemptive.dasho.android.dex;

import java.util.List;

public class QualifiedNameAdapter
extends BaseMethodProtoReference
implements QualifiedName {
    private final DiagnosticMessage2 delegate;

    public QualifiedNameAdapter(DiagnosticMessage2 param1) {
        this.delegate = param1;
    }

    @Override
    public List<? extends CharSequence> getQualifiers() {
        return this.delegate.getParameterTypes();
    }

    @Override
    public String getName() {
        return this.delegate.getSeverityName();
    }
}
