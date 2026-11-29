package com.preemptive.dasho.android.dex;
import com.preemptive.dasho.bytecode.model.NamedTypedItem;


import com.preemptive.dasho.support.collections.ListValue;
import com.preemptive.dasho.support.collections.PriorityValue;
import com.preemptive.dasho.support.text.TextValue;
import javax.annotation.Nullable;

public abstract class BaseTypeReference
extends BaseStringReference
implements ClassDefinition2 {
    @Override
    @Nullable
    public String getDescriptor() {
        AnnotatedMember signatureField = null;
        for (AnnotatedMember member : this.getMembers()) {
            if (!member.getTypeDescriptor().equals("Ldalvik/annotation/Signature;")) continue;
            signatureField = member;
            break;
        }
        if (signatureField == null) {
            return null;
        }
        ListValue listValue = null;
        for (NamedTypedItem element : signatureField.getElementValues()) {
            if (!element.getName().equals("value")) continue;
            PriorityValue value = element.getType();
            if (value.getTypeId() != 28) {
                return null;
            }
            listValue = (ListValue)value;
            break;
        }
        if (listValue == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (PriorityValue entry : listValue.getEntries()) {
            if (entry.getTypeId() != 23) {
                return null;
            }
            builder.append(((TextValue)entry).getString());
        }
        return builder.toString();
    }
}
