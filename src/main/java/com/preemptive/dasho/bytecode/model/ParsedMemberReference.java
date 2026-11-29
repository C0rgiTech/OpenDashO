package com.preemptive.dasho.bytecode.model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ParsedMemberReference {
    private static final Pattern TYPE_PATTERN = Pattern.compile("[ ][ ]*");
    private static final Pattern REFERENCE_PATTERN = Pattern.compile("([^ ]*)[ ][ ]*([^(]*)[ ]*[(][ ]*([^)]*)[ ]*[)]");
    private String type;
    private String name;
    private String arguments;

    public static ParsedMemberReference parse(String param0) {
        Matcher v1;
        if (param0 != null && (v1 = REFERENCE_PATTERN.matcher(param0.trim())).matches()) {
            return new ParsedMemberReference(v1.group(1), v1.group(2), TYPE_PATTERN.matcher(v1.group(3)).replaceAll(""));
        }
        return null;
    }

    public ParsedMemberReference(String param1, String param2, String param3) {
        this.type = param1;
        this.name = param2;
        this.arguments = param3;
    }

    public String toString() {
        return this.type + " " + this.name + "(" + this.arguments + ")";
    }

    public String getType() {
        return this.type;
    }

    public String getName() {
        return this.name;
    }

    public String getArguments() {
        return this.arguments;
    }

    public void setType(String param1) {
        this.type = param1;
    }

    public void setName(String param1) {
        this.name = param1;
    }

    public void setArguments(String param1) {
        this.arguments = TYPE_PATTERN.matcher(param1).replaceAll("");
    }
}
