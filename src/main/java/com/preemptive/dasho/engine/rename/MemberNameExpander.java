package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.bytecode.asm.AbstractClassVisitor;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.engine.DashOClassPool;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.bytecode.model.SignatureParser;
import com.preemptive.dasho.bytecode.model.TypeNotFoundException;
import com.preemptive.exception.DashOClassNotFoundException;
import com.preemptive.exception.DashOException;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.HashMap;
import java.util.Stack;

public final class MemberNameExpander
implements NameMapper {
    private final HashMap<String, String> nameCache = new HashMap();
    private final ClassRepository currentClass;
    private final boolean verbose;

    public MemberNameExpander(ClassRepository param1, boolean param2) {
        this.currentClass = param1;
        this.verbose = param2;
    }

    public final void clearCache(DashOClassPool param1) throws DashOException {
        try {
            this.nameCache.clear();
            for (ClassInfo v3 : param1.getAllClassNames()) {
                v3.refreshDescriptorReference(this);
            }
        }
        finally {
            this.nameCache.clear();
        }
    }

    @Override
    public String expandName(String param1) throws DashOException {
        String v2 = this.nameCache.get(param1);
        if (v2 == null) {
            NameBuilder v3 = new NameBuilder(this.currentClass, this.verbose);
            try {
                new SignatureParser(param1).parseSignature(v3);
            }
            catch (UndeclaredThrowableException v4) {
                throw (DashOException)v4.getCause();
            }
            v2 = v3.toString();
            this.nameCache.put(param1, v2);
        }
        return v2;
    }

    private static class NameBuilder
    extends AbstractClassVisitor {
        private final Stack nameStack = new Stack();
        private String currentName = "";
        private final StringBuilder nameBuffer = new StringBuilder();
        private boolean inMethodName;
        private boolean inFieldName;
        private int depth;
        private final ClassRepository currentClass;
        private final boolean inInnerClass;

        public NameBuilder(ClassRepository param1, boolean param2) {
            super(589824);
            this.currentClass = param1;
            this.inInnerClass = param2;
        }

        @Override
        public void visitFormalTypeParameter(String param1) {
            if (!this.inMethodName) {
                this.inMethodName = true;
                this.nameBuffer.append('<');
            }
            this.nameBuffer.append(param1);
            this.nameBuffer.append(':');
        }

        @Override
        public AbstractClassVisitor disableHtmlEscaping() {
            return this;
        }

        @Override
        public AbstractClassVisitor visitInterfaceBound() {
            this.nameBuffer.append(':');
            return this;
        }

        @Override
        public AbstractClassVisitor setFieldNamingPolicy() {
            this.appendCloseParen();
            return this;
        }

        @Override
        public AbstractClassVisitor setPrettyPrinting() {
            return this;
        }

        @Override
        public AbstractClassVisitor beginMethodName() {
            this.appendCloseParen();
            if (!this.inFieldName) {
                this.inFieldName = true;
                this.nameBuffer.append('(');
            }
            return this;
        }

        @Override
        public AbstractClassVisitor visitAnnotationBegin() {
            this.appendCloseParen();
            if (!this.inFieldName) {
                this.nameBuffer.append('(');
            }
            this.nameBuffer.append(')');
            return this;
        }

        @Override
        public AbstractClassVisitor visitAnnotationEnd() {
            this.nameBuffer.append('^');
            return this;
        }

        @Override
        public void addTypeHierarchyAdapter(char param1) {
            this.nameBuffer.append(param1);
        }

        @Override
        public void visitTypeVariable(String param1) {
            this.nameBuffer.append('T');
            this.nameBuffer.append(param1);
            this.nameBuffer.append(';');
        }

        @Override
        public AbstractClassVisitor enableComplexMapKeys() {
            this.nameBuffer.append('[');
            return this;
        }

        @Override
        public void visitAttributeName(String param1) {
            this.nameBuffer.append('L');
            this.currentName = param1;
            this.nameBuffer.append(this.resolveClassName(param1));
            this.depth <<= 1;
        }

        @Override
        public void addSerializationFilter(String param1) {
            this.appendComma();
            this.currentName = this.currentName + "$" + param1;
            String v2 = this.resolveClassName(this.currentName);
            this.nameBuffer.append('.');
            this.nameBuffer.append(v2.substring(v2.lastIndexOf(36) + 1));
            this.depth <<= 1;
        }

        @Override
        public void reset() {
            if (this.depth % 2 == 0) {
                ++this.depth;
                this.nameBuffer.append('<');
            }
            this.nameBuffer.append('*');
        }

        @Override
        public AbstractClassVisitor setLongSerializationPolicy(char param1) {
            if (this.depth % 2 == 0) {
                ++this.depth;
                this.nameBuffer.append('<');
                this.pushFrame();
            }
            if (param1 == '=') {
                return this;
            }
            this.nameBuffer.append(param1);
            return this;
        }

        @Override
        public void appendOpenParen() {
            this.appendComma();
            this.nameBuffer.append(';');
        }

        public String toString() {
            return this.nameBuffer.toString();
        }

        private final void appendCloseParen() {
            if (this.inMethodName) {
                this.inMethodName = false;
                this.nameBuffer.append('>');
            }
        }

        private final void appendComma() {
            if (this.depth % 2 != 0) {
                this.popFrame();
                this.nameBuffer.append('>');
            }
            this.depth /= 2;
        }

        private final String resolveClassName(String param1) {
            String v2;
            block4: {
                ClassInfo v3;
                block3: {
                    block2: {
                        v2 = null;
                        if (!this.currentClass.hasClass(param1)) break block2;
                        v3 = this.currentClass.getClassByName(param1);
                        if (v3 != null) break block3;
                        if (!this.inInnerClass) {
                            throw new UndeclaredThrowableException(new DashOClassNotFoundException("Renamer encountered late load for " + param1, param1));
                        }
                        break block4;
                    }
                    return v2 == null ? param1 : v2;
                }
                v2 = v3.getRenamedName();
                return v2 == null ? param1 : v2;
            }
            DashoCommandRuntime.logger.printMessage(new TypeNotFoundException(param1));
            return v2 == null ? param1 : v2;
        }

        private final void pushFrame() {
            this.nameStack.push(this.currentName);
            this.currentName = "";
        }

        private final void popFrame() {
            if (!this.nameStack.isEmpty()) {
                this.currentName = (String)this.nameStack.pop();
            }
        }
    }
}
