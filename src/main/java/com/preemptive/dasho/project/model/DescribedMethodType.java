package com.preemptive.dasho.project.model;

import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.dox.model.MethodType;

public class DescribedMethodType
extends MethodType {
    private String methodName;
    private String returnTypeName;
    private String parameterTypes;

    public DescribedMethodType(String param1, String param2) {
        this(param1, param2, "");
    }

    public DescribedMethodType(String param1, String param2, String param3) {
        this.methodName = param1;
        this.returnTypeName = param2;
        this.parameterTypes = param3;
    }

    public void setName(String param1) {
        this.methodName = param1;
    }

    public void setSignature(String param1) {
        this.returnTypeName = param1;
    }

    public void setModifiers(String param1) {
        this.parameterTypes = param1;
    }

    public String getName() {
        return this.methodName;
    }

    public String getModifiers() {
        return HtmlTextUtils.nullToEmpty(this.parameterTypes);
    }

    public String getSignature() {
        return HtmlTextUtils.nullToEmpty(this.returnTypeName);
    }
}
