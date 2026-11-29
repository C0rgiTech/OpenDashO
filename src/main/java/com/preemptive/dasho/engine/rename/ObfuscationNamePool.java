package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolItem;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.bytecode.constantpool.JvmNameConstants;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.instructions.ConstantOperandScanner;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.bytecode.constantpool.RefConstant;
import com.preemptive.dasho.engine.protection.ReflectionUse;
import com.preemptive.dasho.bytecode.constantpool.StringConstant;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.CPENotFoundException;
import com.preemptive.exception.DashOClassNotFoundException;
import com.preemptive.exception.DashOException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class ObfuscationNamePool {
    private final Set<ClassName> reservedNames = new HashSet<ClassName>();
    private final Set<ClassName> excludedNames = new HashSet<ClassName>();
    private final ProjectConfig classNameMapper;
    private final ClassRepository classPool;
    private final LogPrintStream log;

    public ObfuscationNamePool(ProjectConfig param1, ClassRepository param2, LogPrintStream param3) {
        this.classNameMapper = param1;
        this.classPool = param2;
        this.log = param3;
    }

    public final Set<ClassName> getReservedNames() {
        return this.excludedNames;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void collectNames(ReflectionUse param1, ConstantPool param2, ConstantOperandScanner param3, int param4) throws DashOClassNotFoundException {
        try {
            if (this.isReserved(param1, param2, param3, param4)) {
                return;
            }
        }
        catch (CPENotFoundException cPENotFoundException) {
            return;
        }
        {
            if (!this.isExcluded(param1, param2, param3, param4)) return;
            return;
        }
    }

    private final boolean isReserved(ReflectionUse param1, ConstantPool param2, ConstantOperandScanner param3, int param4) throws DashOClassNotFoundException {
        int v5;
        ConstantPoolItem v6;
        if (param4 >= 2 && param3.readInt(param4 - 2) == 18 && (v6 = param2.getEntry(v5 = param3.readInt(param4 - 1))) instanceof StringConstant) {
            this.addReserved(param1, (StringConstant)v6);
            return true;
        }
        if (param4 >= 3 && param3.readInt(param4 - 3) == 19 && (v6 = param2.getEntry(param3.readByte(param4 - 3))) instanceof StringConstant) {
            this.addReserved(param1, (StringConstant)v6);
            return true;
        }
        return false;
    }

    private final boolean isExcluded(ReflectionUse param1, ConstantPool param2, ConstantOperandScanner param3, int param4) {
        RefConstant v5 = (RefConstant)param2.getEntry(param3.readByte(param4));
        String v6 = v5.getClassName();
        if (!JvmNameConstants.isJavaLangClass(v6)) return false;
        if (!v5.getNameAndType().getDescriptorRef().getValue().equals("newInstance")) return false;
        int v7 = param4 + 3;
        if (param3.readInt(v7) != 192) return false;
        ClassConstant2 v8 = (ClassConstant2)param2.getEntry(param3.readByte(v7));
        ClassName v9 = ObfuscationNamePool.resolveClassName(v8.getClassName());
        if (v9 == null) return true;
        param1.setResolvedRule(v9);
        if (JvmNameConstants.isJavaLangObject(v6)) return true;
        try {
            this.registerClass(param1, v9);
            return true;
        }
        catch (DashOException v10) {
            v10.printStackTrace();
            this.log.printMessage(new UnsupportedFormatException("Issue processing: " + param1));
            return true;
        }
    }

    private final void addReserved(ReflectionUse param1, StringConstant param2) throws DashOClassNotFoundException {
        ClassName v3 = ObfuscationNamePool.resolveClassName(param2.getStringValue());
        if (v3 == null) return;
        if (v3.toString().isEmpty()) {
            return;
        }
        param1.setResolvedRule(v3);
        if (this.excludedNames.contains(v3)) return;
        if (!this.classPool.containsClassForType(v3)) return;
        if (this.classNameMapper.isEntryPoint(v3)) return;
        this.isRegistered(v3);
    }

    private final void registerClass(ReflectionUse param1, ClassName param2) throws DashOException {
        if (!this.reservedNames.add(param2)) return;
        Iterator<ClassName> v3 = DashoCommandRuntime.classRepository.getInputOptions().getClassArchives(param2).iterator();
        while (v3.hasNext()) {
            ClassName v4 = v3.next();
            if (this.excludedNames.contains(param2) || !this.classPool.containsClassForType(v4)) continue;
            param1.addPossibleRule(param2);
            if (this.classNameMapper.isEntryPoint(v4) || !this.isRegistered(v4)) continue;
            this.registerClass(param1, v4);
        }
        return;
    }

    private final boolean isRegistered(ClassName param1) throws DashOClassNotFoundException {
        boolean v2 = false;
        try {
            this.classPool.loadClassByType(param1).incrementReferenceCount();
            this.excludedNames.add(param1);
            if (!this.classNameMapper.isKeepMainClassEnabled()) {
                v2 = DashoCommandRuntime.needsInstrumentation(param1, true);
            }
        } catch (DashOClassNotFoundException v3) {
            if (!this.classNameMapper.isClassAccessRewritten()) {
                throw v3;
            }
        } catch (DashOException v1) {
        }
        if (v2) {
            return v2;
        }
        DashoCommandRuntime.logger.printMessage(new UnsupportedFormatException(param1.getDottedName() + " determined as dynamically loaded but could not be found"));
        return v2;
    }

    private static ClassName resolveClassName(String param0) {
        if (param0.charAt(0) != '[') {
            return new ClassName(param0);
        }
        int v1 = 1;
        while (param0.charAt(v1) == '[') {
            ++v1;
        }
        if (param0.charAt(v1) != 'L') {
            return null;
        }
        return ClassName.fromDescriptor(param0.substring(v1));
    }
}
