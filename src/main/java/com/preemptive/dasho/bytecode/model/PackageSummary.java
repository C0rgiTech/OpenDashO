package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.rules.SupertypeAware;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class PackageSummary
implements SupertypeAware {
    private final String packageName;
    private final int classCount;
    private final Set<String> classNames;

    public PackageSummary(String param1, int param2, String ... param3) {
        this.packageName = param1;
        this.classCount = param2;
        HashSet<String> v4 = new HashSet<String>(Arrays.asList(param3));
        this.classNames = Collections.unmodifiableSet(v4);
    }

    @Override
    public String getName2() {
        return this.packageName;
    }

    @Override
    public int getSize() {
        return this.classCount;
    }

    @Override
    @NonNull
    public Set<String> getClassNames() {
        return this.classNames;
    }
}
