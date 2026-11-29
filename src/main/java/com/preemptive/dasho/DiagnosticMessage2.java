package com.preemptive.dasho;

import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.NonNull;
import java.util.List;
import javax.annotation.Nullable;

public interface DiagnosticMessage2
extends DexReference,
Comparable<DiagnosticMessage2> {
    @NonNull
    public String getDeclaringClass();

    @NonNull
    public String getArtifactId();

    @NonNull
    public List<? extends CharSequence> getParameterTypes();

    @NonNull
    public String getSeverityName();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull DiagnosticMessage2 var1);
}

