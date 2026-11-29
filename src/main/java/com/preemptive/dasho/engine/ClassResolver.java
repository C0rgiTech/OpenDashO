package com.preemptive.dasho.engine;

import com.preemptive.dasho.support.io.ArchiveRepository;
import com.preemptive.dasho.support.io.ClassFileSource2;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassResourceResolver;
import com.preemptive.dasho.bytecode.model.ClassStreamProvider;
import com.preemptive.dasho.bytecode.model.FieldInfo;
import com.preemptive.dasho.support.io.HostInputStreamProvider;
import com.preemptive.dasho.bytecode.model.MethodSignatureRef;
import com.preemptive.dasho.bytecode.model.ParsedClass;
import com.preemptive.dasho.support.json.TypeAdapterCodec;
import com.preemptive.exception.DashOException;
import java.util.HashMap;
import java.util.Map;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;

public class ClassResolver
extends TypeAdapterCodec<ParsedClass>
implements ClassResourceResolver {
    private final Map<ClassName, ParsedClass> cache = new HashMap<ClassName, ParsedClass>();

    public ClassResolver(ArchiveRepository param1, ArchiveRepository param2) {
        super(new HostInputStreamProvider(param1), new ClassFileSource2(param2));
    }

    public ClassResolver(ClassStreamProvider ... param1) {
        super(param1);
    }

    public ParsedClass resolveClassName(String param1) throws DashOException {
        return this.resolveClass(ClassName.createguy(param1));
    }

    @Override
    public ParsedClass resolveClass(ClassName param1) throws DashOException {
        ParsedClass v2 = this.cache.get(param1);
        if (v2 == null) {
            v2 = this.createAdapter(param1);
        }
        return v2;
    }

    public void close() {
        this.cache.clear();
    }

    @Override
    public ParsedClass resolveBytes(ClassName param1, byte[] param2) {
        ClassInfoCollector v3 = new ClassInfoCollector();
        new ClassReader(param2).accept(v3, 1);
        ParsedClass v4 = v3.getClassInfo();
        if (v4 != null) {
            this.cache.put(v4.getThisClass(), v4);
        }
        return v4;
    }

    private static class ClassInfoCollector
    extends ClassVisitor {
        private ParsedClass classInfo;

        public ClassInfoCollector() {
            super(589824);
        }

        @Override
        public void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
            this.classInfo = new ParsedClass(param3.replace('/', '.'), param2, param5, param6);
            super.visit(param1, param2, param3, param4, param5, param6);
        }

        @Override
        public FieldVisitor visitField(int param1, String param2, String param3, String param4, Object param5) {
            if (this.classInfo != null) {
                this.classInfo.addField(new FieldInfo(param2, param1, param3));
            }
            return super.visitField(param1, param2, param3, param4, param5);
        }

        @Override
        public MethodVisitor visitMethod(int param1, String param2, String param3, String param4, String[] param5) {
            if (this.classInfo != null) {
                this.classInfo.addMethod(new MethodSignatureRef(param2, param1, param3));
            }
            return super.visitMethod(param1, param2, param3, param4, param5);
        }

        public ParsedClass getClassInfo() {
            return this.classInfo;
        }
    }
}
