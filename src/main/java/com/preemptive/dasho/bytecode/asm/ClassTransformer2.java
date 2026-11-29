package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.support.collections.MutableInt;
import com.preemptive.dasho.bytecode.attributes.NamedAttributeSet;
import com.preemptive.dasho.support.collections.ObjectHolder;
import com.preemptive.dasho.project.model.ProjectConfig;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;

public abstract class ClassTransformer2 {
    public void startTransform() {
    }

    public void endTransform() {
    }

    public boolean requiresResolution() {
        return true;
    }

    public boolean isEnabled() {
        return false;
    }

    public abstract ClassVisitor wrapClassVisitor(ClassVisitor var1);

    public static byte[] transform(List<ClassTransformer2> param0, byte[] param1, List<? extends ClassModel<?>> param2, ProjectConfig param3) {
        Iterator v62;
        if (param0.isEmpty()) {
            return param1;
        }
        boolean v4 = false;
        for (ClassTransformer2 v60 : param0) {
            if (!v60.requiresResolution()) continue;
            v4 = true;
            break;
        }
        boolean v5 = v4 && ClassTransformer2.needsResolution(param2, param1, param3);
        v62 = param0.iterator();
        while (v62.hasNext()) {
            ClassTransformer2 v7 = (ClassTransformer2)v62.next();
            if (v5 && v7.requiresResolution()) continue;
            v7.startTransform();
            ClassReader v8 = new ClassReader(param1);
            ClassWriter v9 = new ClassWriter(v8, v7.isEnabled() ? 1 : 0);
            ClassVisitor v10 = v7.wrapClassVisitor(v9);
            v8.accept(v10, 4);
            param1 = v9.toByteArray();
            v7.endTransform();
        }
        return param1;
    }

    private static boolean needsResolution(List<? extends ClassModel<?>> param0, byte[] param1, ProjectConfig param2) {
        final ObjectHolder v3 = new ObjectHolder();
        final MutableInt v4 = new MutableInt();
        final HashSet<String> v5 = new HashSet<String>();
        ClassReader v6 = new ClassReader(param1);
        ClassVisitor v7 = new ClassVisitor(589824){

            @Override
            public void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
                v3.set(new ClassName(param3).getDottedName());
                v4.setValue(param2);
            }

            @Override
            public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
                v5.add(ClassName.fromDescriptor(param1).getDottedName());
                return super.visitAnnotation(param1, param2);
            }
        };
        v6.accept(v7, 4);
        return AbstractPatternRule.matchesTypeList(param0, new NamedAttributeSet((String)v3.get(), v4.intValue(), v5));
    }
}
