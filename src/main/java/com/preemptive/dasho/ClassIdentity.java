package com.preemptive.dasho;

import com.preemptive.dasho.BaseCharSequenceReference;
import com.preemptive.dasho.BaseStringReference;
import com.preemptive.dasho.DebugItemReader;
import com.preemptive.dasho.MethodSignature;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PackageName;
import com.preemptive.dasho.TypeName;
import javax.annotation.Nullable;

public class ClassIdentity
extends DebugItemReader
implements MethodSignature {
    public final int accessFlags;
    @Nullable
    public final String className;
    @Nullable
    public final String packageName;
    @Nullable
    public final String outerClassName;

    public ClassIdentity(int param1, int param2, @Nullable String param3, @Nullable String param4, @Nullable String param5) {
        super(param1);
        this.accessFlags = param2;
        this.className = param3;
        this.packageName = param4;
        this.outerClassName = param5;
    }

    @NonNull
    public static ClassIdentity from(@NonNull MethodSignature param0) {
        if (param0 instanceof ClassIdentity) {
            return (ClassIdentity)param0;
        }
        return new ClassIdentity(param0.getCodeAddress(), param0.getAccessFlags(), param0.getOwner(), param0.getName(), param0.getDescriptor());
    }

    @Override
    public int getAccessFlags() {
        return this.accessFlags;
    }

    @Override
    @Nullable
    public TypeName getDeclaringType() {
        return this.className == null ? null : new BaseCharSequenceReference(){

            @Override
            @NonNull
            public String getClassName() {
                return ClassIdentity.this.className;
            }
        };
    }

    @Override
    @Nullable
    public PackageName getDeclaringTypeRef() {
        if (this.packageName == null) {
            return null;
        }
        BaseStringReference baseStringReference = new BaseStringReference(){

            @Override
            @NonNull
            public String getName() {
                return ClassIdentity.this.packageName;
            }
        };
        return baseStringReference;
    }

    @Override
    @Nullable
    public TypeName getDescriptorReference() {
        if (this.outerClassName == null) {
            return null;
        }
        BaseCharSequenceReference baseCharSequenceReference = new BaseCharSequenceReference(){

            @Override
            @NonNull
            public String getClassName() {
                return ClassIdentity.this.outerClassName;
            }
        };
        return baseCharSequenceReference;
    }

    @Override
    @Nullable
    public String getOwner() {
        return this.className;
    }

    @Override
    @Nullable
    public String getName() {
        return this.packageName;
    }

    @Override
    @Nullable
    public String getDescriptor() {
        return this.outerClassName;
    }

    @Override
    public int getDebugItemType() {
        return 3;
    }
}

