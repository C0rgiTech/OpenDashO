package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;

public class ClassArchiveProcessor {
    private final ClassRepository classPool;
    private final LogPrintStream log;
    private final boolean verbose;

    public ClassArchiveProcessor(ClassRepository param1, LogPrintStream param2, boolean param3) {
        this.classPool = param1;
        this.log = param2;
        this.verbose = param3;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void process(File param1) throws IOException {
        block4: {
            boolean v2 = this.log.isEnabled();
            if (v2) {
                this.log.println("computeFrames: " + param1.getAbsolutePath());
            }
            ArchiveClassWriter v3 = new ArchiveClassWriter(this.classPool, v2, this.log, this.verbose);
            FileInputStream v4 = null;
            FileOutputStream v5 = null;
            try {
                v4 = new FileInputStream(param1);
                BufferedInputStream v6 = new BufferedInputStream(v4, 512);
                ClassReader v7 = new ClassReader(v6);
                v7.accept(v3, new Attribute[0], 4);
                v6.close();
                v4.close();
                v4 = null;
                if (!param1.delete() && v2) {
                    this.log.println("Unable to delete " + param1.getAbsolutePath());
                }
                v5 = new FileOutputStream(param1);
                BufferedOutputStream v8 = new BufferedOutputStream(v5);
                v8.write(v3.toByteArray());
                v8.close();
                v5.close();
                v5 = null;
                break block4;
            }
            catch (Throwable v9) {
                FileUtils.closeQuietly(v4);
                FileUtils.closeQuietly(v5);
                throw v9;
            }
        }
        FileUtils.closeQuietly(null);
        FileUtils.closeQuietly(null);
    }

    private static class ArchiveClassWriter
    extends ClassWriter {
        private final ClassRepository classPool;
        private final LogPrintStream log;
        private final boolean computingFrames;
        private final boolean warned;

        public ArchiveClassWriter(ClassRepository param1, boolean param2, LogPrintStream param3, boolean param4) {
            super(2);
            this.classPool = param1;
            this.log = param3;
            this.computingFrames = param2;
            this.warned = param4;
        }

        @Override
        public String getCommonSuperClass(String param1, String param2) {
            ClassInfo v5;
            Object v32;
            try {
                v32 = this.classPool.resolveClass(param1);
                ClassInfo v4 = this.classPool.resolveClass(param2);
                v5 = ((ClassInfo)v32).findCommonSuperclass(v4, this.classPool, this.warned);
            }
            catch (DashOException v32x) {
                throw new DashOError("Unable to resolve common supertype for: " + param1 + " and " + param2 + ". " + v32x.getMessage(), v32x);
            }
            v32 = v5.getResolvedRef().getInternalName();
            if (this.computingFrames) {
                this.log.println("commonClass(" + param1 + ", " + param2 + ") -> " + (String)v32);
            }
            return (String)v32;
        }
    }
}
