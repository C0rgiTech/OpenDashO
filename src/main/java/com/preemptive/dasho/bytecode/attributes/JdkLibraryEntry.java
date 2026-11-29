package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassPoolAware;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.support.logging.DashoLogger;
import com.preemptive.dasho.bytecode.constantpool.NameAndTypeConstant;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.logging.Level;

public final class JdkLibraryEntry
extends ClassFileAttribute
implements ClassPoolAware {
    private ClassConstant2 jdkHome;
    private NameAndTypeConstant libraryEntries;
    private ClassInfo classPath;
    private BytecodeMethodModel sourceFiles;

    public JdkLibraryEntry(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        int v5 = param3.readUnsignedShort();
        this.jdkHome = (ClassConstant2)(v5 == 0 ? null : param4.getEntry(v5));
        v5 = param3.readUnsignedShort();
        this.libraryEntries = (NameAndTypeConstant)(v5 == 0 ? null : param4.getEntry(v5));
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        if (this.classPath != null) {
            param1.writeShort(this.classPath.getConstantPool().getIndex());
        } else {
            param1.writeShort(this.jdkHome == null ? 0 : this.jdkHome.getIndex());
            param1.writeShort(this.libraryEntries == null ? 0 : this.libraryEntries.getIndex());
            return;
        }
        param1.writeShort(this.sourceFiles == null ? 0 : this.sourceFiles.getClassData().getNameAndType().getIndex());
    }

    @Override
    public void collectClasses(ClassRepository param1) throws DashOException {
        String v2 = this.jdkHome.getClassName();
        if (param1.hasClass(v2)) {
            param1.findClass(v2);
        }
    }

    @Override
    public void resolve(ClassRepository param1) throws DashOException {
        this.addClass(param1, null);
    }

    public void addClass(ClassRepository param1, ClassInfo param2) throws DashOException {
        this.sourceFiles = null;
        this.classPath = null;
        if (this.jdkHome != null) {
            this.removeClass(param1, param2);
        }
        if (this.libraryEntries == null || this.classPath == null) {
            return;
        }
        this.sourceFiles = this.classPath.findField(this.libraryEntries.getKey(), this.libraryEntries.getDisplayName());
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        block9: {
            block8: {
                if (!this.isResolved()) break block8;
                super.accept(param1, param2);
                if (this.classPath != null) {
                    this.classPath.getConstantPool().accept(param1, param2);
                } else if (this.jdkHome != null) {
                    this.jdkHome.accept(param1, param2);
                }
                if (this.sourceFiles != null) break block9;
                if (this.libraryEntries != null) {
                    this.libraryEntries.accept(param1, param2);
                }
            }
            return;
        }
        this.sourceFiles.getClassData().getNameAndType().accept(param1, param2);
    }

    private final void removeClass(ClassRepository param1, ClassInfo param2) throws DashOException {
        if (this.classPath == null) {
            String v3 = this.jdkHome.getClassName();
            if (param1.hasClass(v3)) {
                this.classPath = param1.findClass(v3);
                this.classPath.resolve(param1);
            } else if (param2 != null) {
                DashoLogger.getInstance().log(Level.WARNING, String.format("The 'EnclosingMethod' attribute of class '%s' references '%s' which was not part of the inputs, and will be retained unmodified in the obfuscated output.", param2.getSimpleName(), new ClassName(v3).getDottedName()));
            }
        }
    }
}
