package com.preemptive.dasho.engine.flow;

import com.preemptive.dasho.bytecode.attributes.AbstractLocalVariableRemover;
import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassMemberCollector;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.bytecode.instructions.CodeBlock;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.bytecode.instructions.InstructionLocation;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.attributes.ExceptionTableEntry;
import com.preemptive.dasho.bytecode.instructions.MethodNodeList;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.ClassWriter;

public class TryCatchControlFlowInjector
extends AbstractLocalVariableRemover {
    private final int maxBlocks;
    private static Map<String, ClassInfo> exceptionClasses = null;
    private final ClassRepository constantPool;
    private static final List<String> EXCEPTION_SUFFIXES = Collections.unmodifiableList(Arrays.asList("$NullPointerException", "$ArrayOutOfBoundsException", "$ParseException", "$IOException", "$Exception"));

    public TryCatchControlFlowInjector(ProjectConfig param1, ClassRepository param2, LogPrintStream param3) {
        super(param1, param3);
        assert (param1.isDebugCheckEnabled());
        this.constantPool = param2;
        this.maxBlocks = param1.getLicenseCheckInterval();
    }

    @Override
    public boolean shouldTransformMethod(BytecodeMethodModel param1) {
        if (!super.shouldTransformMethod(param1)) {
            return false;
        }
        if (param1.getAttributes().getCode().length <= Short.MAX_VALUE) {
            return true;
        }
        this.log.printMessage(new UnsupportedFormatException("Try/Catch Control Flow skipped on large method: " + param1.getNameWithPrefix(true)));
        return false;
    }

    @Override
    public boolean apply(ClassMemberCollector param1, ClassInfo param2, BytecodeMethodModel param3, MethodNodeList param4) {
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.TRY_CATCH);
        if (param4.isEmpty()) {
            TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.TRY_CATCH);
            return false;
        }
        int v5 = 0;
        if (this.hasBlocks(param3)) {
            v5 = this.injectLoopBlocks(param4, this.maxBlocks);
        } else if (param3.isEmpty()) {
            v5 = this.injectIntoBlocks(param4, param3, this.maxBlocks);
        } else {
            int v6 = this.maxBlocks;
            if (this.injectBranchBlock(param4, param3)) {
                v6 += -1;
                v5 = 1;
            }
            if (v6 > 0) {
                v5 += this.injectIntoBlocks(param4, param3, v6);
            }
        }
        if (v5 <= 0) {
            TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.TRY_CATCH);
            return false;
        }
        if (this.log.isVerboseEnabled()) {
            String v6 = String.format("Control Flow Try/Catch active for %s", param3.getName());
            if (this.log.isEnabled()) {
                v6 = v6 + String.format("(added %d catch block%s)", v5, v5 != 1 ? "s" : "");
            }
            this.log.println(v6);
        }
        this.process(param3);
        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.TRY_CATCH);
        return true;
    }

    private final boolean injectBranchBlock(MethodNodeList param1, BytecodeMethodModel param2) {
        boolean v3 = false;
        if (param2.isEmpty()) {
            return false;
        }
        InstructionBlockList v4 = param1.getFirstEntry();
        InstructionBlockList v5 = param1.getLastEntry();
        ClassInfo v6 = exceptionClasses.get(TryCatchControlFlowInjector.exceptionClassName((ClassInfo)param2.getClassDefinition(), this.constantPool));
        if (v4 == null) return v3;
        if (v5 == null) return v3;
        BytecodeInstruction v7 = v4.getFirstInstruction();
        BytecodeInstruction v8 = v5.getLastInstruction();
        if (v8.offset - v7.offset < 5) {
            return false;
        }
        String v9 = param2.getInternalName();
        int v10 = TryCatchControlFlowInjector.returnOpcodeForType(v9);
        BytecodeInstruction v11 = TryCatchControlFlowInjector.loadOpcodeForType(v10);
        BytecodeInstruction v12 = BytecodeInstruction.create(param2.getAttributes().getMaxLocals() > 0 ? 75 : 87);
        BytecodeInstruction v13 = BytecodeInstruction.create(v10);
        BytecodeInstruction v14 = BytecodeInstruction.create(200).withOperandInstruction(v7);
        BytecodeInstruction v15 = BytecodeInstruction.create(param2.getAttributes().getMaxLocals() > 0 ? 75 : 87);
        BytecodeInstruction v16 = BytecodeInstruction.create(167).withOperandInstruction(v13);
        BytecodeInstruction v17 = BytecodeInstruction.create(param2.getAttributes().getMaxLocals() > 0 ? 75 : 191);
        v5.addEntry(v14);
        v5.addEntry(v15);
        v5.addEntry(v16);
        v5.addEntry(v17);
        v5.addEntry(v12);
        if (v11 != null) {
            v5.addEntry(v11);
        }
        v5.addEntry(v13);
        InstructionLocation v18 = new InstructionLocation(v7, v14, v12, v6);
        param2.getAttributes().getExceptionTable().add(v18);
        v4.addVariableEntry(v18);
        return true;
    }

    private final int injectIntoBlocks(MethodNodeList param1, BytecodeMethodModel param2, int param3) {
        int v4 = 0;
        Iterator<CodeBlock> v5 = param1.iterator();
        while (true) {
            CodeBlock v6;
            if (v5.hasNext()) {
                v6 = v5.next();
                if (v6 instanceof InstructionBlockList && param3 > 0) {
                    InstructionBlockList v7 = (InstructionBlockList)v6;
                    int v8 = v7.size();
                    ClassInfo v9 = exceptionClasses.get(TryCatchControlFlowInjector.exceptionClassName((ClassInfo)param2.getClassDefinition(), this.constantPool));
                    if (v8 <= 3) continue;
                    BytecodeInstruction v10 = v7.getEntry(0);
                    v7.setEntry(0, BytecodeInstruction.create(167).withOperandInstruction(v10));
                    BytecodeInstruction v11 = BytecodeInstruction.create(191);
                    v7.setEntry(1, v11);
                    v7.setEntry(2, BytecodeInstruction.create(167).withOperandInstruction(v10));
                    BytecodeInstruction v12 = BytecodeInstruction.create(87);
                    v7.setEntry(3, v12);
                    InstructionLocation v13 = new InstructionLocation(v11, v12, v12, v9);
                    param2.getAttributes().getExceptionTable().add(v13);
                    v7.addVariableEntry(v13);
                    ++v4;
                    param3 += -1;
                    continue;
                }
            } else {
                return v4;
            }
            if (!(v6 instanceof MethodNodeList)) continue;
            int v7 = this.injectIntoBlocks((MethodNodeList)v6, param2, param3);
            param3 -= v7;
            v4 += v7;
        }
    }

    private final int injectLoopBlocks(MethodNodeList param1, int param2) {
        return this.injectRecursiveBlocks(param1, param2);
    }

    private final int injectRecursiveBlocks(MethodNodeList param1, int param2) {
        int v3 = 0;
        Iterator<CodeBlock> v4 = param1.iterator();
        while (v4.hasNext()) {
            CodeBlock v5 = v4.next();
            if (v5 instanceof MethodNodeList) {
                int v6 = this.injectRecursiveBlocks((MethodNodeList)v5, param2);
                param2 -= v6;
                v3 += v6;
                continue;
            }
            if (!(v5 instanceof InstructionBlockList) || param2 <= 0) continue;
            InstructionBlockList v6b = (InstructionBlockList)v5;
            if (v6b.size() <= 3) continue;
            BytecodeInstruction v8 = v6b.getEntry(1);
            v6b.setEntry(1, BytecodeInstruction.create(167).withOperandInstruction(v8));
            v6b.setEntry(2, BytecodeInstruction.create(191));
            v6b.setEntry(3, BytecodeInstruction.create(167).withOperandInstruction(v8));
        }
        return v3;
    }

    private final boolean hasBlocks(BytecodeMethodModel param1) {
        ArrayList<ExceptionTableEntry> v2 = param1.getAttributes().getExceptionTable();
        if (v2 == null) return false;
        if (v2.size() <= 0) return false;
        return true;
    }

    public static Collection<ClassInfo> createExceptionClasses(ProjectConfig param0, ClassRepository param1, Set<ClassInfo> param2) throws DashOException {
        exceptionClasses = new HashMap<String, ClassInfo>();
        for (ClassInfo v4 : param2) {
            String v5;
            if (AbstractPatternRule.matchesTypeList(param0.getNativeLibraryEntries(), v4) || exceptionClasses.containsKey(v5 = TryCatchControlFlowInjector.exceptionClassName(v4, param1))) continue;
            ClassWriter v6 = new ClassWriter(1);
            v6.visit(196653, 1, v5, null, "java/lang/RuntimeException", null);
            v6.visitEnd();
            try {
                ClassInfo v7 = ClassInfo.fromBytes(v5, v6.toByteArray());
                v7.incrementReferenceCount();
                exceptionClasses.put(v5, v7);
            }
            catch (DashOException v8) {
                throw new DashOException("Unable to read generated class: " + v5, v8);
            }
        }
        return exceptionClasses.values();
    }

    public static String exceptionClassName(ClassInfo param0, ClassRepository param1) {
        String v5;
        String v2 = param0.getOriginalName();
        int v3 = v2.lastIndexOf(36);
        if (v3 != -1 && !param1.hasClass(v2 = v2.substring(0, v3))) {
            v2 = param0.getOriginalName();
        }
        int v4 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v4;
            }
            if (v4 >= EXCEPTION_SUFFIXES.size()) {
                throw new DashOError("Unable to find exception class name for base name: " + v2);
            }
            v3 = (v2.length() + v4) % EXCEPTION_SUFFIXES.size();
        } while (param1.hasClass(v5 = v2 + EXCEPTION_SUFFIXES.get(v3)));
        return v5;
    }

   public static int returnOpcodeForType(String param0) {
      switch (param0) {
         case "void":
            return 177;
         case "byte":
         case "char":
         case "int":
         case "short":
         case "boolean":
            return 172;
         case "double":
            return 175;
         case "float":
            return 174;
         case "long":
            return 173;
         default:
            return 176;
      }
   }

    public static BytecodeInstruction loadOpcodeForType(int param0) {
        switch (param0) {
            case 173: {
                return BytecodeInstruction.create(9);
            }
            case 176: {
                return BytecodeInstruction.create(1);
            }
            case 175: {
                return BytecodeInstruction.create(14);
            }
            default: {
                return null;
            }
            case 172: {
                return BytecodeInstruction.create(3);
            }
            case 174:
        }
        return BytecodeInstruction.create(11);
    }
}
