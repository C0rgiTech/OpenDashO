package com.preemptive.dasho.bytecode.model;

public class MemberDescriptorBuilder {
    private String descriptor = null;
    private String memberName = "";
    private boolean required = false;
    private String extra = "";

    public void setWildcardDescriptor() {
        this.descriptor = "**";
    }

    public void setDescriptor(String param1) {
        this.descriptor = param1;
    }

    public String getDescriptor() {
        return this.descriptor;
    }

    public void setExtra(String param1) {
        this.extra = param1;
    }

    public void setMemberName(String param1) {
        this.memberName = param1;
    }

    public void setRequired(boolean param1) {
        this.required = param1;
    }

    public boolean isRequired() {
        return this.required;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getExtra() {
        return this.extra;
    }
}
