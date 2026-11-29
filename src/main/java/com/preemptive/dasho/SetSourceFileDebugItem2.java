package com.preemptive.dasho;

import com.preemptive.dasho.BaseCharSequenceReference;
import com.preemptive.dasho.DebugItemReader;
import com.preemptive.dasho.NamedNode;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.TypeName;
import javax.annotation.Nullable;

public class SetSourceFileDebugItem2
extends DebugItemReader
implements NamedNode {
    @Nullable
    public final String sourceFile;

    public SetSourceFileDebugItem2(int param1, @Nullable String param2) {
        super(param1);
        this.sourceFile = param2;
    }

    @NonNull
    public static SetSourceFileDebugItem2 creategp1(@NonNull NamedNode param0) {
        if (param0 instanceof SetSourceFileDebugItem2) {
            return (SetSourceFileDebugItem2)param0;
        }
        return new SetSourceFileDebugItem2(param0.getCodeAddress(), param0.getSourceFile());
    }

    @Override
    @Nullable
    public String getSourceFile() {
        return this.sourceFile;
    }

    @Override
    @Nullable
    public TypeName getSourceFileReference() {
        return this.sourceFile == null ? null : new BaseCharSequenceReference(){

            @Override
            @NonNull
            public String getClassName() {
                return SetSourceFileDebugItem2.this.sourceFile;
            }
        };
    }

    @Override
    public int getDebugItemType() {
        return 9;
    }
}

