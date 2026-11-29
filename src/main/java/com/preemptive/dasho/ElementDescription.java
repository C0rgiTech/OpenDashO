package com.preemptive.dasho;

import com.preemptive.dasho.HtmlTextConverter;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.StringUtils;
import java.util.Arrays;
import java.util.stream.Collectors;
import javax.annotation.Nullable;

public class ElementDescription {
    private String element = "<i>BLANK</i>";
    private String modifiers;
    private String type;
    private String name;
    private String annotations;

    public void setElement(String param1) {
        this.element = StringUtils.isBlank(param1) ? "<i>BLANK</i>" : HtmlTextConverter.escapeText(param1);
    }

    public void setModifiers(String param1) {
        this.modifiers = StringUtils.isBlank(param1) ? null : HtmlTextConverter.escapeText(param1.trim());
    }

    public void setName(String param1) {
        this.name = StringUtils.isBlank(param1) ? null : HtmlTextConverter.escapeText(param1.trim());
    }

    public void setType(String param1) {
        this.type = StringUtils.isBlank(param1) ? null : HtmlTextConverter.escapeText(ElementDescription.describeType(param1));
    }

    @NonNull
    public static String describeType(@Nullable String param02) {
        if (StringUtils.isBlank(param02)) {
            return "";
        }
        return Arrays.stream(param02.split(";")).map(param0 -> String.format("is-a %s", param0.trim())).collect(Collectors.joining(" and "));
    }

    public void setAnnotations(String param1) {
        this.annotations = StringUtils.isBlank(param1) ? null : HtmlTextConverter.escapeText(ElementDescription.describeAnnotations(param1));
    }

    @NonNull
    public static String describeAnnotations(@Nullable String param0) {
        if (StringUtils.isBlank(param0)) {
            return "";
        }
        return "with annotations matching " + Arrays.stream(param0.split(";")).map(String::trim).collect(Collectors.joining(" and "));
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        if (this.modifiers != null) {
            v1.append(this.modifiers).append(' ');
        }
        v1.append(this.element);
        if (this.name != null) {
            v1.append(this.name);
        }
        if (this.type != null) {
            v1.append(", ").append(this.type);
        }
        if (this.annotations != null) {
            v1.append(", ").append(this.annotations);
        }
        return v1.toString();
    }
}

