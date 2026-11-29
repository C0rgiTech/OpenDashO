package org.objectweb.asm;

import org.objectweb.asm.ByteVector;
import org.objectweb.asm.ModuleVisitor;
import org.objectweb.asm.SymbolTable;

public final class ModuleWriter
extends ModuleVisitor {
    private final SymbolTable symbolTable;
    private final int moduleNameIndex;
    private final int moduleFlags;
    private final int moduleVersion;
    private int requiresCount;
    private final ByteVector requiresBuffer;
    private int exportsCount;
    private final ByteVector exportsBuffer;
    private int opensCount;
    private final ByteVector opensBuffer;
    private int usesCount;
    private final ByteVector usesBuffer;
    private int providesCount;
    private final ByteVector providesBuffer;
    private int packagesCount;
    private final ByteVector packagesBuffer;
    private int mainClassIndex;

    public ModuleWriter(SymbolTable param1, int param2, int param3, int param4) {
        super(589824);
        this.symbolTable = param1;
        this.moduleNameIndex = param2;
        this.moduleFlags = param3;
        this.moduleVersion = param4;
        this.requiresBuffer = new ByteVector();
        this.exportsBuffer = new ByteVector();
        this.opensBuffer = new ByteVector();
        this.usesBuffer = new ByteVector();
        this.providesBuffer = new ByteVector();
        this.packagesBuffer = new ByteVector();
    }

    public void visitMainClass(String param1) {
        this.mainClassIndex = this.symbolTable.addClassConstant((String)param1).index;
    }

    public void visitPackage(String param1) {
        this.packagesBuffer.putShort(this.symbolTable.addPackageConstant((String)param1).index);
        ++this.packagesCount;
    }

    public void visitRequire(String param1, int param2, String param3) {
        this.requiresBuffer.putShort(this.symbolTable.addModuleConstant((String)param1).index).putShort(param2).putShort(param3 == null ? 0 : this.symbolTable.addUtf8Constant(param3));
        ++this.requiresCount;
    }

    public void visitExport(String param1, int param2, String ... param3) {
        this.exportsBuffer.putShort(this.symbolTable.addPackageConstant((String)param1).index).putShort(param2);
        if (param3 == null) {
            this.exportsBuffer.putShort(0);
        } else {
            this.exportsBuffer.putShort(param3.length);
            for (String v6 : param3) {
                this.exportsBuffer.putShort(this.symbolTable.addModuleConstant((String)v6).index);
            }
        }
        ++this.exportsCount;
    }

    public void visitOpen(String param1, int param2, String ... param3) {
        this.opensBuffer.putShort(this.symbolTable.addPackageConstant((String)param1).index).putShort(param2);
        if (param3 == null) {
            this.opensBuffer.putShort(0);
        } else {
            this.opensBuffer.putShort(param3.length);
            for (String v6 : param3) {
                this.opensBuffer.putShort(this.symbolTable.addModuleConstant((String)v6).index);
            }
        }
        ++this.opensCount;
    }

    public void visitUse(String param1) {
        this.usesBuffer.putShort(this.symbolTable.addClassConstant((String)param1).index);
        ++this.usesCount;
    }

    public void visitProvide(String param1, String ... param2) {
        this.providesBuffer.putShort(this.symbolTable.addClassConstant((String)param1).index);
        this.providesBuffer.putShort(param2.length);
        for (String v5 : param2) {
            this.providesBuffer.putShort(this.symbolTable.addClassConstant((String)v5).index);
        }
        ++this.providesCount;
    }

    public void visitEnd() {
    }

    public final int getAttributeCount() {
        int n;
        int n2 = 1 + (this.packagesCount > 0 ? 1 : 0);
        if (this.mainClassIndex > 0) {
            n = 1;
            return n2 + n;
        }
        n = 0;
        return n2 + n;
    }

    public final int computeAttributesSize() {
        this.symbolTable.addUtf8Constant("Module");
        int v1 = 22 + this.requiresBuffer.length + this.exportsBuffer.length + this.opensBuffer.length + this.usesBuffer.length + this.providesBuffer.length;
        if (this.packagesCount > 0) {
            this.symbolTable.addUtf8Constant("ModulePackages");
            v1 += 8 + this.packagesBuffer.length;
        }
        if (this.mainClassIndex <= 0) {
            return v1;
        }
        this.symbolTable.addUtf8Constant("ModuleMainClass");
        v1 += 8;
        return v1;
    }

    public final void putAttributes(ByteVector param1) {
        int v2 = 16 + this.requiresBuffer.length + this.exportsBuffer.length + this.opensBuffer.length + this.usesBuffer.length + this.providesBuffer.length;
        param1.putShort(this.symbolTable.addUtf8Constant("Module")).putInt(v2).putShort(this.moduleNameIndex).putShort(this.moduleFlags).putShort(this.moduleVersion).putShort(this.requiresCount).putByteArray(this.requiresBuffer.data, 0, this.requiresBuffer.length).putShort(this.exportsCount).putByteArray(this.exportsBuffer.data, 0, this.exportsBuffer.length).putShort(this.opensCount).putByteArray(this.opensBuffer.data, 0, this.opensBuffer.length).putShort(this.usesCount).putByteArray(this.usesBuffer.data, 0, this.usesBuffer.length).putShort(this.providesCount).putByteArray(this.providesBuffer.data, 0, this.providesBuffer.length);
        if (this.packagesCount > 0) {
            param1.putShort(this.symbolTable.addUtf8Constant("ModulePackages")).putInt(2 + this.packagesBuffer.length).putShort(this.packagesCount).putByteArray(this.packagesBuffer.data, 0, this.packagesBuffer.length);
        }
        if (this.mainClassIndex > 0) {
            param1.putShort(this.symbolTable.addUtf8Constant("ModuleMainClass")).putInt(2).putShort(this.mainClassIndex);
        }
    }
}

