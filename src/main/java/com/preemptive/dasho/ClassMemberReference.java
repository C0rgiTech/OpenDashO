package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ConfigurableNode;
import com.preemptive.dasho.EndpointConfigBuilder;
import com.preemptive.dasho.MappingEntryBuilder;
import com.preemptive.dasho.MemberDescriptor;
import com.preemptive.dasho.MemberType;
import com.preemptive.dasho.MethodParameters;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.RequestConfigBuilder;
import com.preemptive.dasho.RuleKind;
import java.util.Objects;

public class ClassMemberReference {
    private final ClassName className;
    private final MemberType memberReference;

    public ClassMemberReference(@NonNull ClassName param1, @NonNull MemberType param2) {
        this.className = param1;
        this.memberReference = param2;
    }

    public ClassName getClassName() {
        return this.className;
    }

    public String toString() {
        return this.memberReference.toString();
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null || this.getClass() != param1.getClass()) {
            return false;
        }
        ClassMemberReference v2 = (ClassMemberReference)param1;
        return this.className.equals(v2.className) && this.memberReference == v2.memberReference;
    }

    public int hashCode() {
        return Objects.hash(new Object[]{this.className, this.memberReference});
    }

    public MemberDescriptor getMemberReference() {
        switch (this.memberReference) {
            case Fields: {
                return new RequestConfigBuilder().reset().clearParameters().withHeaderAsAddress(RuleKind.FIELD_RULE).withMethodAsAddress(this.className.getDottedName()).setFollowRedirects(false).build();
            }
            case Methods: {
                return new EndpointConfigBuilder().getBaseUrl().withPortAsAddress().setModifiers(MethodParameters.PRIMITIVE).withHeaderAsAddress(RuleKind.FIELD_RULE).setFollowRedirects(false).withMethodAsAddress(this.className.getDottedName()).build();
            }
        }
        return new EndpointConfigBuilder().getBaseUrl().withPathAsHeader(this.className.getDottedName()).withHeaderAsAddress(RuleKind.FIELD_RULE).toConfig().build();
    }
}

