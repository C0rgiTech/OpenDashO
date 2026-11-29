package com.preemptive.dasho;

import com.preemptive.dasho.BuilderDebugItem;
import com.preemptive.dasho.NamedNode;
import com.preemptive.dasho.TypeName;
import javax.annotation.Nullable;

public class SetSourceFileDebugItem
extends BuilderDebugItem
implements NamedNode {
    @Nullable
    private final TypeName sourceFileRef;

    public SetSourceFileDebugItem(@Nullable TypeName param1) {
        this.sourceFileRef = param1;
    }

    @Override
    public int getDebugItemType() {
        return 9;
    }

    @Override
    @Nullable
    public String getSourceFile() {
        if (this.sourceFileRef == null) {
            return null;
        }
        String string = this.sourceFileRef.getClassName();
        return string;
    }

    @Override
    @Nullable
    public TypeName getSourceFileReference() {
        return this.sourceFileRef;
    }
}

