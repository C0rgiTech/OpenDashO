package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.IconTreeNode;
import java.lang.reflect.Modifier;
import javax.swing.Icon;

public final class MemberTreeNode2
extends IconTreeNode {
    private final Icon icon;
    private final int modifiers;
    private final String returnType;
    private final String displayText;
    private String cachedLabel;

    public MemberTreeNode2(BytecodeMethodModel param1) {
        String v2;
        String v3 = null;
        String v4 = null;
        String v5 = null;
        this.modifiers = param1.getOriginalFlags();
        if (param1.isEmpty()) {
            this.icon = ClassIconRegistry.getConstructorModifierIcon(this.modifiers);
            v2 = param1.ownerClass.getSourceFile();
            v5 = param1.ownerClass.getShortName();
            v3 = "(" + param1.getOwnerName() + ")";
        } else {
            this.icon = ClassIconRegistry.getConstructorIcon(this.modifiers, param1.ownerClass.isInterface());
            if (param1.isStatic()) {
                v2 = "static { }";
            } else {
                v4 = param1.getInternalName() + " ";
                v2 = param1.getOriginalName();
                v5 = param1.getRenamedName();
                v3 = "(" + param1.getOwnerName() + ")";
            }
        }
        this.returnType = v5 != null && v5.equals(v2) ? null : v5;
        StringBuilder v6 = new StringBuilder();
        if (v4 != null) {
            v6.append(v4);
        }
        v6.append(v2);
        if (v3 != null) {
            v6.append(v3);
        }
        this.displayText = v6.toString();
    }

    @Override
    public final Icon getIcon() {
        return this.icon;
    }

    @Override
    public final String getAnnotationLabel() {
        return this.returnType;
    }

    @Override
    public final void appendLabel(StringBuilder param1) {
        param1.append(this.displayText);
    }

    @Override
    public final String getTooltipText() {
        if (this.cachedLabel == null) {
            StringBuilder v1 = new StringBuilder();
            if (!this.displayText.equals("static { }")) {
                v1.append(Modifier.toString(this.modifiers));
                if (v1.length() > 0) {
                    v1.append(' ');
                }
            }
            this.cachedLabel = v1.append(this.displayText).toString();
        }
        return this.cachedLabel;
    }
}

