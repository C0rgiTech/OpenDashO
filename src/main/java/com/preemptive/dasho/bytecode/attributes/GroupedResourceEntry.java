package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.asm.AbstractClassVisitor;
import com.preemptive.dasho.bytecode.model.ClassPoolAware;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.engine.rename.NameMapper;
import com.preemptive.dasho.bytecode.model.SignatureParser;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Stack;

public final class GroupedResourceEntry
extends ClassFileAttribute
implements ClassPoolAware {
    private Utf8Constant2 group;

    public GroupedResourceEntry(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        this.group = (Utf8Constant2)param4.getEntry(param3.readUnsignedShort());
    }

    @Override
    public String getName() {
        return this.group.getValue();
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.group.getIndex());
    }

    @Override
    public void collectClasses(ClassRepository param1) throws DashOException {
        NestedEntryBuilder v2 = new NestedEntryBuilder(param1);
        try {
            new SignatureParser(this.group.getValue()).parseSignature(v2);
            return;
        }
        catch (UndeclaredThrowableException v3) {
            throw (DashOException)v3.getCause();
        }
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            super.accept(param1, param2);
            this.group.accept(param1, param2);
        }
    }

    @Override
    public void accept(NameMapper param1) throws DashOException {
        String v2;
        block2: {
            DashOException dashOException;
            try {
                v2 = param1.expandName(this.group.getValue());
                break block2;
            }
            catch (DashOException v3) {
                dashOException = new DashOException("refreshRef() failed Descriptor: " + this.group.getValue(), v3);
            }
            throw dashOException;
        }
        this.group = Utf8Constant2.intern(v2);
    }

    private static class NestedEntryBuilder
    extends AbstractClassVisitor {
        private final Stack nestingStack = new Stack();
        private String currentName = "";
        private int depth;
        private final ClassRepository classModel;

        public NestedEntryBuilder(ClassRepository param1) {
            super(589824);
            this.classModel = param1;
        }

        @Override
        public void visitFormalTypeParameter(String param1) {
        }

        @Override
        public AbstractClassVisitor disableHtmlEscaping() {
            return this;
        }

        @Override
        public AbstractClassVisitor visitInterfaceBound() {
            return this;
        }

        @Override
        public AbstractClassVisitor setFieldNamingPolicy() {
            return this;
        }

        @Override
        public AbstractClassVisitor setPrettyPrinting() {
            return this;
        }

        @Override
        public AbstractClassVisitor beginMethodName() {
            return this;
        }

        @Override
        public AbstractClassVisitor visitAnnotationBegin() {
            return this;
        }

        @Override
        public AbstractClassVisitor visitAnnotationEnd() {
            return this;
        }

        @Override
        public void addTypeHierarchyAdapter(char param1) {
        }

        @Override
        public void visitTypeVariable(String param1) {
        }

        @Override
        public AbstractClassVisitor enableComplexMapKeys() {
            return this;
        }

        @Override
        public void visitAttributeName(String param1) {
            this.currentName = param1;
            this.openFile(param1);
            this.depth <<= 1;
        }

        @Override
        public void addSerializationFilter(String param1) {
            this.writeDefault();
            this.currentName = this.currentName + "$" + param1;
            this.openFile(this.currentName);
            this.depth <<= 1;
        }

        @Override
        public void reset() {
            if (this.depth % 2 == 0) {
                ++this.depth;
            }
        }

        @Override
        public AbstractClassVisitor setLongSerializationPolicy(char param1) {
            if (this.depth % 2 == 0) {
                ++this.depth;
                this.closeFile();
            }
            return this;
        }

        @Override
        public void appendOpenParen() {
            this.writeDefault();
        }

        private final void writeDefault() {
            if (this.depth % 2 != 0) {
                this.flushFile();
            }
            this.depth /= 2;
        }

        private final void openFile(String param1) {
            if (!this.classModel.hasClass(param1)) return;
            try {
                this.classModel.findClass(param1);
                return;
            }
            catch (DashOException v2) {
                throw new UndeclaredThrowableException(v2);
            }
        }

        private final void closeFile() {
            this.nestingStack.push(this.currentName);
            this.currentName = "";
        }

        private final void flushFile() {
            if (!this.nestingStack.isEmpty()) {
                this.currentName = (String)this.nestingStack.pop();
            }
        }
    }
}
