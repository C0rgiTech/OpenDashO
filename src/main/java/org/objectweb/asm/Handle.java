package org.objectweb.asm;

public final class Handle {
    private final int tag;
    private final String owner;
    private final String name;
    private final String descriptor;
    private final boolean isInterface;

    public Handle(int param1, String param2, String param3, String param4, boolean param5) {
        this.tag = param1;
        this.owner = param2;
        this.name = param3;
        this.descriptor = param4;
        this.isInterface = param5;
    }

    public int getTag() {
        return this.tag;
    }

    public String getOwner() {
        return this.owner;
    }

    public String getName() {
        return this.name;
    }

    public String getDescriptor() {
        return this.descriptor;
    }

    public boolean isInterface() {
        return this.isInterface;
    }

    public boolean equals(Object param1) {
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof Handle)) {
            return false;
        }
        Handle v2 = (Handle)param1;
        if (this.tag != v2.tag) return false;
        if (this.isInterface != v2.isInterface) return false;
        if (!this.owner.equals(v2.owner)) return false;
        if (!this.name.equals(v2.name)) return false;
        if (!this.descriptor.equals(v2.descriptor)) return false;
        return true;
    }

    public int hashCode() {
        int n;
        if (this.isInterface) {
            n = 64;
            return this.tag + n + this.owner.hashCode() * this.name.hashCode() * this.descriptor.hashCode();
        }
        n = 0;
        return this.tag + n + this.owner.hashCode() * this.name.hashCode() * this.descriptor.hashCode();
    }

    public String toString() {
        String string;
        if (this.isInterface) {
            string = " itf";
            return Handle.buildReferenceString(this.owner, this.name, this.descriptor, this.tag, string);
        }
        string = "";
        return Handle.buildReferenceString(this.owner, this.name, this.descriptor, this.tag, string);
    }

    private static /* synthetic */ String buildReferenceString(String param0, String param1, String param2, int param3, String param4) {
        return param0 + "." + param1 + param2 + " (" + param3 + param4 + ")";
    }
}

