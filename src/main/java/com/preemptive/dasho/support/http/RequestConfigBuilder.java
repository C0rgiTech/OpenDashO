package com.preemptive.dasho.support.http;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.project.rules.ClassNamePattern;
import com.preemptive.dasho.project.rules.ConfigurableNode;
import com.preemptive.dasho.bytecode.model.FieldReferenceItem;
import com.preemptive.dasho.bytecode.model.MemberDescriptorBuilder;
import com.preemptive.dasho.project.rules.RuleKind;

public class RequestConfigBuilder
implements ConfigurableNode {
    private final ClassNamePattern headerGroup = new ClassNamePattern();
    private final MemberDescriptorBuilder parameterGroup = new MemberDescriptorBuilder();

    public RequestConfigBuilder reset() {
        this.headerGroup.reset();
        return this;
    }

    public ConfigurableNode setRoute(ClassName param1) {
        this.headerGroup.resolveMembers(param1);
        return this;
    }

    public ConfigurableNode clearParameters() {
        this.parameterGroup.setWildcardDescriptor();
        return this;
    }

    public ConfigurableNode setParameter(String param1) {
        this.parameterGroup.setDescriptor(param1);
        return this;
    }

    public ConfigurableNode addParameter(String param1) {
        this.parameterGroup.setMemberName(param1);
        return this;
    }

    public ConfigurableNode setSecure() {
        this.parameterGroup.setRequired(true);
        return this;
    }

    public ConfigurableNode setMethod(String param1) {
        this.headerGroup.setPatternText(param1);
        return this;
    }

    public ConfigurableNode setUri(String param1) {
        this.parameterGroup.setExtra(param1);
        return this;
    }

    public ConfigurableNode setConfig(RuleKind param1) {
        this.headerGroup.setMemberReference(param1);
        return this;
    }

    @Override
    public ConfigurableNode setFollowRedirects(boolean param1) {
        this.headerGroup.setNegated(param1);
        return this;
    }

    @Override
    public ConfigurableNode clearHeaders() {
        this.headerGroup.clear();
        return this;
    }

    @Override
    public FieldReferenceItem build() {
        return new FieldReferenceItem(this.headerGroup.getPatternText(), this.parameterGroup.getMemberName(), this.parameterGroup.getDescriptor(), this.headerGroup.isNegated(), this.parameterGroup.isRequired(), this.headerGroup.getMemberReference(), this.headerGroup.getDescription(), this.parameterGroup.getExtra(), this.headerGroup.isWildcard());
    }

    public ConfigurableNode withHeaderAsAddress(RuleKind param1) {
        return this.setConfig(param1);
    }

    @Override
    public ConfigurableNode withHeadersAsAddress() {
        return this.setSecure();
    }

    @Override
    public ConfigurableNode withSchemeAsAddress(String param1) {
        return this.setParameter(param1);
    }

    @Override
    public ConfigurableNode withHostAsAddress(String param1) {
        return this.addParameter(param1);
    }

    @Override
    public ConfigurableNode withPortAsAddress() {
        return this.clearParameters();
    }

    @Override
    public ConfigurableNode withMethodAsAddress(String param1) {
        return this.setUri(param1);
    }

    @Override
    public ConfigurableNode withPathAsHeader(String param1) {
        return this.setMethod(param1);
    }
}
