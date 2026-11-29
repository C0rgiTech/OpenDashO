package com.preemptive.dasho;

import com.preemptive.dasho.ClassNamePattern;
import com.preemptive.dasho.MappingEntryBuilder;
import com.preemptive.dasho.MemberDescriptorBuilder;
import com.preemptive.dasho.MethodParameters;
import com.preemptive.dasho.ParsedMethodDescriptor2;
import com.preemptive.dasho.RuleKind;

public class EndpointConfigBuilder
implements MappingEntryBuilder {
    private final ClassNamePattern addressBuilder = new ClassNamePattern();
    private final MemberDescriptorBuilder headerBuilder = new MemberDescriptorBuilder();
    private MethodParameters timeoutPolicy = MethodParameters.PRIMITIVE;

    public MappingEntryBuilder getBaseUrl() {
        this.addressBuilder.reset();
        return this;
    }

    public MappingEntryBuilder withPath(String param1) {
        this.addressBuilder.setPatternText(param1);
        return this;
    }

    @Override
    public ParsedMethodDescriptor2 build() {
        this.addressBuilder.clear();
        return this.buildRequest();
    }

    public MappingEntryBuilder withHost(String param1) {
        this.headerBuilder.setMemberName(param1);
        return this;
    }

    public MappingEntryBuilder withPort() {
        this.headerBuilder.setWildcardDescriptor();
        return this;
    }

    public MappingEntryBuilder withScheme(String param1) {
        this.headerBuilder.setDescriptor(param1);
        return this;
    }

    public MappingEntryBuilder withMethod(String param1) {
        this.headerBuilder.setExtra(param1);
        return this;
    }

    public MappingEntryBuilder withoutProxy() {
        this.headerBuilder.setRequired(true);
        return this;
    }

    public MappingEntryBuilder withHeaders(RuleKind param1) {
        this.addressBuilder.setMemberReference(param1);
        return this;
    }

    public MappingEntryBuilder withSecure(boolean param1) {
        this.addressBuilder.setNegated(param1);
        return this;
    }

    @Override
    public MappingEntryBuilder setFollowRedirects(boolean param1) {
        return this.withSecure(param1);
    }

    @Override
    public MappingEntryBuilder setModifiers(MethodParameters param1) {
        this.timeoutPolicy = param1;
        return this;
    }

    @Override
    public MappingEntryBuilder toConfig() {
        this.headerBuilder.setMemberName(null);
        this.headerBuilder.setDescriptor(null);
        this.timeoutPolicy = null;
        return this;
    }

    @Override
    public MappingEntryBuilder withHeaderAsAddress(RuleKind param1) {
        return this.withHeaders(param1);
    }

    @Override
    public MappingEntryBuilder withHeadersAsAddress() {
        return this.withoutProxy();
    }

    @Override
    public MappingEntryBuilder withMethodAsAddress(String param1) {
        return this.withMethod(param1);
    }

    @Override
    public MappingEntryBuilder withSchemeAsAddress(String param1) {
        return this.withScheme(param1);
    }

    @Override
    public MappingEntryBuilder withPortAsAddress() {
        return this.withPort();
    }

    @Override
    public MappingEntryBuilder withHostAsAddress(String param1) {
        return this.withHost(param1);
    }

    @Override
    public MappingEntryBuilder withPathAsHeader(String param1) {
        return this.withPath(param1);
    }

    @Override
    public MappingEntryBuilder clearHeaders() {
        this.addressBuilder.clear();
        return this;
    }

    public ParsedMethodDescriptor2 buildRequest() {
        return new ParsedMethodDescriptor2(this.addressBuilder.getPatternText(), this.headerBuilder.getMemberName(), this.headerBuilder.getDescriptor(), this.timeoutPolicy, this.addressBuilder.isNegated(), this.headerBuilder.isRequired(), false, this.addressBuilder.getMemberReference(), this.addressBuilder.getDescription(), this.headerBuilder.getExtra(), this.addressBuilder.isWildcard());
    }
}

