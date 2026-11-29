package com.preemptive.dasho;

import com.preemptive.dasho.BaseMethodReference;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ReferenceKey;
import com.preemptive.dasho.StringFilterChain;
import java.util.List;
import javax.annotation.Nullable;

public class ConnectionTarget
extends BaseMethodReference
implements ReferenceKey {
    @NonNull
    public final String scheme;
    @NonNull
    public final String host;
    @NonNull
    public final ImmutableList<String> addresses;
    @NonNull
    public final String path;

    public ConnectionTarget(@NonNull String param1, @NonNull String param2, @Nullable Iterable<? extends CharSequence> param3, @NonNull String param4) {
        this.scheme = param1;
        this.host = param2;
        this.addresses = StringFilterChain.filterIterable(param3);
        this.path = param4;
    }

    @NonNull
    public static ConnectionTarget createFrom(@NonNull DiagnosticMessage2 param0) {
        if (param0 instanceof ConnectionTarget) {
            return (ConnectionTarget)param0;
        }
        return new ConnectionTarget(param0.getDeclaringClass(), param0.getArtifactId(), param0.getParameterTypes(), param0.getSeverityName());
    }

    @Override
    @NonNull
    public String getDeclaringClass() {
        return this.scheme;
    }

    @Override
    @NonNull
    public String getArtifactId() {
        return this.host;
    }

    @NonNull
    public ImmutableList<String> getAddresses() {
        return this.addresses;
    }

    @Override
    @NonNull
    public List<? extends CharSequence> getParameterTypes() {
        return this.addresses;
    }

    @Override
    @NonNull
    public String getSeverityName() {
        return this.path;
    }
}

