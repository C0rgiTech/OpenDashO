package com.preemptive.dasho;

import com.preemptive.dasho.ClassModelInfo;
import com.preemptive.dasho.JvmNameConstants;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ObjectTransferable;
import com.preemptive.dasho.TypeSignatureFormatter;
import java.awt.datatransfer.DataFlavor;
import java.util.Set;

public class RuleCheckDescriptor
extends ObjectTransferable
implements Comparable<RuleCheckDescriptor> {
    public static final DataFlavor CHECK_TYPE = new DataFlavor(RuleCheckDescriptor.class, "InfoMethod");
    private static final long serialVersionUID = 42L;
    private String displayName;
    private String detailText;

    public RuleCheckDescriptor() {
        super(CHECK_TYPE);
    }

    public RuleCheckDescriptor(ClassModelInfo param1, @NonNull Set<String> param2, short param3, String param4, String param5) {
        super(CHECK_TYPE, param2, param1, param3, param4);
        this.displayName = TypeSignatureFormatter.getParameterTypes(param5);
        this.detailText = TypeSignatureFormatter.getReturnType(param5);
    }

    public boolean equals(Object param1) {
        return param1 instanceof RuleCheckDescriptor && this.compareTo((RuleCheckDescriptor)param1) == 0;
    }

    public int hashCode() {
        return this.name.hashCode() + this.displayName.hashCode();
    }

    @Override
    public int getSize() {
        return 0;
    }

    public int compareTo(RuleCheckDescriptor param1) {
        int v2 = this.name.compareTo(param1.name);
        return v2 == 0 ? this.displayName.compareTo(param1.displayName) : v2;
    }

    public boolean isEnabled() {
        return JvmNameConstants.isStaticInitializerName(this.name);
    }

    public boolean isDefault() {
        return JvmNameConstants.isConstructorName(this.name);
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public String getDetailText() {
        return this.detailText;
    }
}

