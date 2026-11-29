package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.support.io.AbstractClassArchive;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.rules.SupertypeAware;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class ClassReferenceImpl
implements SupertypeAware {
    private final AbstractClassArchive classNode;
    private final ClassName classReference;
    private final int modifiers;
    private final Set<String> interfaces;

    public ClassReferenceImpl(AbstractClassArchive param1, ClassName param2, int param3, String ... param4) {
        this.classNode = param1;
        this.classReference = param2;
        this.modifiers = param3;
        this.interfaces = new HashSet<String>(Arrays.asList(param4));
    }

    public AbstractClassArchive getClassNode() {
        return this.classNode;
    }

    public ClassName getClassReference() {
        return this.classReference;
    }

    public String getResourceName() {
        return this.classReference.getInternalName() + ".class";
    }

    @Override
    public String getName2() {
        return this.classReference.getDottedName();
    }

    @Override
    public int getSize() {
        return this.modifiers;
    }

    @Override
    @NonNull
    public Set<String> getClassNames() {
        return Collections.unmodifiableSet(this.interfaces);
    }

    public void addInterface(String param1) {
        this.interfaces.add(param1);
    }
}
