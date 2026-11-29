package com.preemptive.dasho.project.model;

import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.project.rules.RuleKind;

public interface FluentMemberBuilder<TBuilderType extends FluentMemberBuilder<TBuilderType, TBuiltType>, TBuiltType extends MemberDescriptor> {
    public TBuilderType withPathAsHeader(String var1);

    public TBuilderType clearHeaders();

    public TBuilderType withHostAsAddress(String var1);

    public TBuilderType withPortAsAddress();

    public TBuilderType withSchemeAsAddress(String var1);

    public TBuilderType withMethodAsAddress(String var1);

    public TBuilderType withHeadersAsAddress();

    public TBuilderType withHeaderAsAddress(RuleKind var1);

    public TBuilderType setFollowRedirects(boolean var1);

    public TBuiltType build();
}
