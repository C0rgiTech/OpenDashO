package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedTypeMatchRule;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.DescribedMethodType;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import java.util.StringTokenizer;

public class PrimitiveTypeReference
extends JavaTypeProperty<DescribedMethodType> {
    private final String descriptor;
    private final String internalName;
    private final String sourceName;
    private final String signature;
    private final AnnotationExpression typeHierarchy;

    public PrimitiveTypeReference(String param1, String param2, String param3) {
        super(new DescribedMethodType(param2, param3));
        this.descriptor = param1;
        this.internalName = param1.replace('.', '/');
        this.sourceName = param2;
        this.typeHierarchy = new AnnotatedTypeMatchRule((AnnotatedJavaType)this.getJavaType());
        this.signature = PrimitiveTypeReference.withDimensions(param3);
    }

    public String getDescriptor() {
        return this.descriptor;
    }

    public String getInternalName() {
        return this.internalName;
    }

    @Override
    public String getName() {
        return this.getName();
    }

    public int hashCode() {
        return this.descriptor.hashCode() + this.getName().hashCode() - this.getSignature().hashCode();
    }

    private static String withDimensions(String param0) {
        param0 = param0.trim();
        StringBuilder v1 = new StringBuilder("(");
        if (param0.length() > 0) {
            StringTokenizer v2 = new StringTokenizer(param0, ",");
            if (!v2.hasMoreTokens()) {
                v1.append(PrimitiveTypeReference.elementOf(param0));
            }
            while (v2.hasMoreTokens()) {
                v1.append(PrimitiveTypeReference.elementOf(v2.nextToken()));
            }
        }
        v1.append(")");
        return v1.toString();
    }

    private static String elementOf(String param0) {
        String v1 = PrimitiveTypeReference.qualifiedName(param0);
        int v2 = param0.indexOf(91);
        if (v2 != -1) {
            param0 = param0.substring(0, v2);
        }
        switch (param0.trim()) {
            case "char": {
                return v1 + "C";
            }
            case "int": {
                return v1 + "I";
            }
            case "double": {
                return v1 + "D";
            }
            case "float": {
                return v1 + "F";
            }
            case "boolean": {
                return v1 + "Z";
            }
            case "byte": {
                return v1 + "B";
            }
            case "long": {
                return v1 + "J";
            }
            case "short": {
                return v1 + "S";
            }
        }
        return v1 + "L" + param0.replace('.', '/') + ";";
    }

    private static String qualifiedName(String param0) {
        int v1 = StringUtils.indexOfSequence(param0, "[]");
        StringBuilder v2 = new StringBuilder();
        for (int v3 = 0; v3 < v1; ++v3) {
            v2.append('[');
        }
        return v2.toString();
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof PrimitiveTypeReference)) return false;
        PrimitiveTypeReference v2 = (PrimitiveTypeReference)param1;
        if (!this.descriptor.equals(v2.getDescriptor())) return false;
        if (!this.getName().equals(v2.getName())) return false;
        if (!this.getSignature().matches(v2.getSignature())) return false;
        return true;
    }

    @Override
    public void setSignature(String param1) {
        ((DescribedMethodType)this.javaType).setSignature(param1);
        this.reset();
    }

    @Override
    public String getSignature() {
        return ((DescribedMethodType)this.javaType).getSignature();
    }

    @Override
    public AnnotationExpression getJavaType() {
        return this.typeHierarchy;
    }
}

