package com.preemptive.dasho.bytecode.model;

import java.lang.reflect.Modifier;

public abstract class AccessFlags {
    private int originalFlags;
    private int flags;

    public AccessFlags() {
    }

    public AccessFlags(int param1) {
        this.originalFlags = param1;
        this.flags = param1;
    }

    public boolean isAbstract() {
        return Modifier.isAbstract(this.flags);
    }

    public boolean isSynchronized() {
        return Modifier.isSynchronized(this.flags);
    }

    public boolean isFinal() {
        return Modifier.isFinal(this.flags);
    }

    public boolean isNative() {
        return Modifier.isNative(this.flags);
    }

    public boolean isPublic() {
        return Modifier.isPublic(this.flags);
    }

    public boolean isProtected() {
        return Modifier.isProtected(this.flags);
    }

    public boolean isPrivate() {
        return Modifier.isPrivate(this.flags);
    }

    public boolean isPackagePrivate() {
        if ((this.flags & 7) != 0) return false;
        return true;
    }

    public boolean isStatic() {
        return Modifier.isStatic(this.flags);
    }

    public boolean isTransient() {
        return Modifier.isTransient(this.flags);
    }

    public boolean isVolatile() {
        return Modifier.isVolatile(this.flags);
    }

    public boolean isInterface() {
        return Modifier.isInterface(this.flags);
    }

    public boolean isEnum() {
        if ((this.flags & 0x4000) == 0) return false;
        return true;
    }

    public boolean isAnnotation() {
        return (this.flags & 0x2000) != 0;
    }

    public boolean isSuper() {
        if ((this.flags & 0x20) == 0) return false;
        return true;
    }

    public void makePublic() {
        this.flags = this.flags & 0xFFFFFFF9 | 1;
    }

    public void setFinal() {
        this.flags |= 0x10;
    }

    public void setSynthetic() {
        this.flags |= 0x1000;
    }

    public int getFlags() {
        return this.flags;
    }

    public int getOriginalFlags() {
        return this.originalFlags;
    }

    public void setFlags(int param1) {
        this.originalFlags = param1;
        this.flags = param1;
    }

    public void addFlags(int param1) {
        this.flags |= param1;
    }

    public boolean hasFlag(int param1) {
        if (param1 == 0) return true;
        if ((this.flags & param1) == 0) return false;
        return true;
    }
}
