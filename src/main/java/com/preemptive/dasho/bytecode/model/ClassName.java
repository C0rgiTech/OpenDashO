package com.preemptive.dasho.bytecode.model;

import java.util.Comparator;
import org.objectweb.asm.Type;

public class ClassName
implements Comparable<ClassName> {
    public static final ClassName OBJECT = new ClassName("java/lang/Object");
    private final String binaryName;
    private String qualifier;

    public ClassName(String param1) {
        if (param1 == null) {
            throw new IllegalArgumentException("Class name cannot be null");
        }
        this.binaryName = param1.replace('/', '.');
    }

    public ClassName(Type param1) {
        if (param1 == null) {
            throw new IllegalArgumentException("Type cannot be null");
        }
        this.binaryName = param1.getClassName();
    }

    public static ClassName fromDescriptor(String param0) {
        return new ClassName(param0.substring(1, param0.length() - 1));
    }

    public static ClassName createguy(String param0) {
        if (param0 == null) {
            return null;
        }
        return new ClassName(param0);
    }

    public String getDottedName() {
        return this.binaryName;
    }

    public String getInternalName() {
        return this.binaryName.replace('.', '/');
    }

    public int hashCode() {
        if (this.qualifier != null) {
            return this.binaryName.hashCode() + this.qualifier.hashCode();
        }
        return this.binaryName.hashCode();
    }

    public boolean equals(Object param1) {
        if (this.qualifier != null && param1 instanceof ClassName) {
            if (!this.binaryName.equals(((ClassName)param1).binaryName)) return false;
            if (!this.qualifier.equals(((ClassName)param1).qualifier)) return false;
            return true;
        }
        if (param1 instanceof ClassName) {
            return this.binaryName.equals(((ClassName)param1).binaryName);
        }
        if (!(param1 instanceof String)) return false;
        if (!this.binaryName.equals(new ClassName((String)((String)param1)).binaryName)) return false;
        return true;
    }

    public ClassName getOuterClass() {
        int v1 = this.binaryName.indexOf(36);
        if (v1 == -1) {
            return null;
        }
        return new ClassName(this.binaryName.substring(0, v1));
    }

    public boolean isNested() {
        return this.binaryName.contains("$");
    }

    public String toString() {
        return this.getInternalName();
    }

    public String getName() {
        return this.getDottedName();
    }

    public String getPackageName() {
        int v1 = this.binaryName.lastIndexOf(46);
        if (v1 < 0) {
            return "+";
        }
        String string = this.binaryName.substring(0, v1);
        return string;
    }

    public String getSimpleName() {
        int v1 = this.binaryName.lastIndexOf(46);
        return v1 < 0 ? this.binaryName : this.binaryName.substring(v1 + 1);
    }

    public String getPackagePath() {
        return this.getPackageName().replace('.', '/');
    }

    public String getTypeDescriptor() {
        return "L" + this.getInternalName() + ";";
    }

    private final String toArrayDescriptor() {
        return "[L" + this.getInternalName() + ";";
    }

    public Type toAsmType() {
        return Type.getType(this.getTypeDescriptor());
    }

    public Type toArrayAsmType() {
        return Type.getType(this.toArrayDescriptor());
    }

    public String getBinaryName() {
        return this.binaryName;
    }

    public String getQualifier() {
        if (this.qualifier == null) {
            return "";
        }
        return this.qualifier;
    }

    @Override
    public int compareTo(ClassName param1) {
        return Comparator.comparing(ClassName::getBinaryName).thenComparing(ClassName::getQualifier).compare(this, param1);
    }
}
