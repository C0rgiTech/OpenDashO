package com.preemptive.dasho;

import com.preemptive.dasho.AbstractListIterator;
import com.preemptive.dasho.AnnotationDirectory;
import com.preemptive.dasho.AnnotationInfo;
import com.preemptive.dasho.BaseStringReference;
import com.preemptive.dasho.ClassTypeInfo;
import com.preemptive.dasho.ConnectionTarget;
import com.preemptive.dasho.DexBackedClassDef;
import com.preemptive.dasho.DexBuffer2;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.ImmutableFieldReference;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.LazyTypeAttribute;
import com.preemptive.dasho.MethodReferenceInstruction;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PoolCursorIterator;
import java.util.AbstractList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;

public class MethodCodeModel
extends BaseStringReference
implements ClassTypeInfo {
    @NonNull
    public final DexFileReader bytecodeData;
    private final int codeOffset;
    @Nullable
    private final InstructionTable stackMapTable;
    private final int codeLength;
    private int cursor = 0;
    private int dispatchCount = 0;
    private int lineNumber = 0;
    private final int firstPc;
    private final int lastPc;
    private final int maxStack;
    private final int maxLocals;
    @Nullable
    private AnnotationDirectory instructionCache;

    public MethodCodeModel(@NonNull DexFileReader param1, int param2, int param3) {
        this.bytecodeData = param1;
        this.codeOffset = param2;
        int v4 = param1.getTypeIds().readSmallUint(param2 + 24);
        if (v4 == 0) {
            this.codeLength = -1;
            this.firstPc = 0;
            this.lastPc = 0;
            this.maxStack = 0;
            this.maxLocals = 0;
        } else {
            DexInstructionReader<? extends DexBuffer2> v5 = param1.getProtoIds().sliceAt(v4);
            this.firstPc = v5.readShort();
            this.lastPc = v5.readShort();
            this.maxStack = v5.readShort();
            this.maxLocals = v5.readShort();
            this.codeLength = v5.readByte();
        }
        if (param3 == 0) {
            this.stackMapTable = null;
            return;
        }
        this.stackMapTable = new InstructionTable(param3);
    }

    @Override
    @NonNull
    public String getName() {
        return (String)this.bytecodeData.getMethodIds().get(this.bytecodeData.getTypeIds().readSmallUint(this.codeOffset + 0));
    }

    @Override
    @Nullable
    public String getDescriptor() {
        return this.bytecodeData.getMethodIds().get2(this.bytecodeData.getTypeIds().readOptionalUint(this.codeOffset + 8));
    }

    @Override
    public int getAccessFlags() {
        return this.bytecodeData.getTypeIds().readSmallUint(this.codeOffset + 4);
    }

    @Override
    @Nullable
    public String getInternalName() {
        return this.bytecodeData.getFieldIds().get2(this.bytecodeData.getTypeIds().readOptionalUint(this.codeOffset + 16));
    }

    @Override
    @NonNull
    public List<String> getAttributeNames() {
        final int v1 = this.bytecodeData.getTypeIds().readSmallUint(this.codeOffset + 12);
        if (v1 > 0) {
            final int v2 = this.bytecodeData.getProtoIds().readSmallUint(v1);
            return new AbstractList<String>(){

                @Override
                @NonNull
                public String get(int param1) {
                    return (String)MethodCodeModel.this.bytecodeData.getMethodIds().get(MethodCodeModel.this.bytecodeData.getProtoIds().readUshort(v1 + 4 + 2 * param1));
                }

                @Override
                public int size() {
                    return v2;
                }
            };
        }
        return ImmutableList.asList2();
    }

    @NonNull
    public Set<? extends AnnotationInfo> getReferencedTypes() {
        return this.getInstructionTable().getClassAnnotations();
    }

    @NonNull
    public Iterable<? extends MethodReferenceInstruction> getMacroIterable() {
        return this.getInstructionsWithFrames(true);
    }

    @NonNull
    public Iterable<? extends MethodReferenceInstruction> getInstructionsWithFrames(final boolean param1) {
        if (this.firstPc <= 0) {
            this.cursor = this.codeLength;
            return ImmutableHashSet.emptySet();
        }
        DexInstructionReader<? extends DexBuffer2> v2 = this.bytecodeData.getProtoIds().sliceAt(this.codeLength);
        final AnnotationDirectory v3 = this.getInstructionTable();
        final int v4 = this.bytecodeData.getTypeIds().readSmallUint(this.codeOffset + 28);
        final int v5 = v2.readByte();
        final AbstractListIterator v6 = this.stackMapTable == null ? null : this.stackMapTable.getInstructionTable();
        return new Iterable<MethodReferenceInstruction>(){

            @Override
            @NonNull
            public Iterator<MethodReferenceInstruction> iterator() {
                final AnnotationDirectory.AnnotationSetRef v1 = v3.getFieldAnnotationRefs();
                final LazyTypeAttribute v2 = LazyTypeAttribute.create(MethodCodeModel.this.bytecodeData, v4);
                return new PoolCursorIterator<MethodReferenceInstruction>(MethodCodeModel.this.bytecodeData.getProtoIds(), v5){
                    private int capturedIndex;
                    @Nullable
                    private FieldReference2 capturedLimit;
                    private int capturedStep;

                    @Nullable
                    public MethodReferenceInstruction readInstructionBridge(@NonNull DexInstructionReader reader) {
                        MethodReferenceInstruction v3;
                        ImmutableFieldReference v5b;
                        FieldReference2 v4;
                        do {
                            if (++this.capturedIndex > MethodCodeModel.this.firstPc) {
                                MethodCodeModel.getBranchTarget(MethodCodeModel.this, reader.readByte());
                                return (MethodReferenceInstruction)this.endOfData();
                            }
                            int v22 = 7;
                            if (v6 != null) {
                                v22 = (Integer)v6.next();
                            }
                            v3 = new MethodReferenceInstruction(MethodCodeModel.this.bytecodeData, reader, MethodCodeModel.this, this.capturedStep, v2, v1, v22);
                            v4 = this.capturedLimit;
                            v5b = ImmutableFieldReference.creater5(v3);
                            this.capturedLimit = v5b;
                            this.capturedStep = v3.address;
                        } while (param1 && v4 != null && v4.equals(v5b));
                        return v3;
                    }
                };
            }
        };
    }

    @NonNull
    public Iterable<? extends MethodReferenceInstruction> getAutoImportIterable() {
        return this.getTryBlocks(true);
    }

    @NonNull
    public Iterable<? extends MethodReferenceInstruction> getTryBlocks(final boolean param1) {
        if (this.lastPc > 0) {
            DexInstructionReader<? extends DexBuffer2> v2 = this.bytecodeData.getProtoIds().sliceAt(this.getMaxStack());
            final AnnotationDirectory v3 = this.getInstructionTable();
            final int v4 = v2.readByte();
            final Iterator v5 = this.stackMapTable == null ? null : this.stackMapTable.getIterator();
            return new Iterable<MethodReferenceInstruction>(){

                @Override
                @NonNull
                public Iterator<MethodReferenceInstruction> iterator() {
                    final AnnotationDirectory.AnnotationSetRef v1 = v3.getFieldAnnotationRefs();
                    return new PoolCursorIterator<MethodReferenceInstruction>(MethodCodeModel.this.bytecodeData.getProtoIds(), v4){
                        private int capturedIndex;
                        @Nullable
                        private FieldReference2 capturedLimit;
                        private int capturedStep;

                        @Nullable
                        public MethodReferenceInstruction readInstructionBridge(@NonNull DexInstructionReader reader) {
                            MethodReferenceInstruction v3;
                            ImmutableFieldReference v5b;
                            FieldReference2 v4;
                            do {
                                if (++this.capturedIndex > MethodCodeModel.this.lastPc) {
                                    MethodCodeModel.getWideOperand(MethodCodeModel.this, reader.readByte());
                                    return (MethodReferenceInstruction)this.endOfData();
                                }
                                int v2 = 7;
                                if (v5 != null) {
                                    v2 = (Integer)v5.next();
                                }
                                v3 = new MethodReferenceInstruction(MethodCodeModel.this.bytecodeData, reader, MethodCodeModel.this, this.capturedStep, v1, v2);
                                v4 = this.capturedLimit;
                                v5b = ImmutableFieldReference.creater5(v3);
                                this.capturedLimit = v5b;
                                this.capturedStep = v3.address;
                            } while (param1 && v4 != null && v4.equals(v5b));
                            return v3;
                        }
                    };
                }
            };
        }
        if (this.cursor > 0) {
            this.dispatchCount = this.cursor;
        }
        return ImmutableHashSet.emptySet();
    }

    @NonNull
    public Iterable<? extends DexBackedClassDef> getAutoIncludeIterable() {
        return this.getCatchBlocks(true);
    }

    @NonNull
    public Iterable<? extends DexBackedClassDef> getCatchBlocks(final boolean param1) {
        if (this.maxStack <= 0) {
            if (this.dispatchCount <= 0) return ImmutableHashSet.emptySet();
            this.lineNumber = this.dispatchCount;
            return ImmutableHashSet.emptySet();
        }
        DexInstructionReader<? extends DexBuffer2> v2 = this.bytecodeData.getProtoIds().sliceAt(this.getMaxLocals());
        final AnnotationDirectory v3 = this.getInstructionTable();
        final int v4 = v2.readByte();
        final Iterator v5 = this.stackMapTable == null ? null : this.stackMapTable.getInstructionIterator();
        return new Iterable<DexBackedClassDef>(){

            @Override
            @NonNull
            public Iterator<DexBackedClassDef> iterator() {
                final AnnotationDirectory.AnnotationSetRef v1 = v3.getMethodAnnotationRefs();
                final AnnotationDirectory.AnnotationSetRef v2 = v3.getParameterAnnotationRefs();
                return new PoolCursorIterator<DexBackedClassDef>(MethodCodeModel.this.bytecodeData.getProtoIds(), v4){
                    private int capturedIndex;
                    @Nullable
                    private DiagnosticMessage2 capturedLimit;
                    private int capturedStep;

                    @Nullable
                    public DexBackedClassDef readInstructionBridge(@NonNull DexInstructionReader reader) {
                        DexBackedClassDef v3;
                        ConnectionTarget v5b;
                        DiagnosticMessage2 v4;
                        do {
                            if (++this.capturedIndex > MethodCodeModel.this.maxStack) {
                                MethodCodeModel.getSwitchTarget(MethodCodeModel.this, reader.readByte());
                                return (DexBackedClassDef)this.endOfData();
                            }
                            int v22 = 7;
                            if (v5 != null) {
                                v22 = (Integer)v5.next();
                            }
                            v3 = new DexBackedClassDef(MethodCodeModel.this.bytecodeData, reader, MethodCodeModel.this, this.capturedStep, v1, v2, v22);
                            v4 = this.capturedLimit;
                            v5b = ConnectionTarget.createFrom(v3);
                            this.capturedLimit = v5b;
                            this.capturedStep = v3.typeIndex;
                        } while (param1 && v4 != null && v4.equals(v5b));
                        return v3;
                    }
                };
            }
        };
    }

    @NonNull
    public Iterable<? extends DexBackedClassDef> getStackMapEntries(final boolean param1) {
        if (this.maxLocals > 0) {
            DexInstructionReader<? extends DexBuffer2> v2 = this.bytecodeData.getProtoIds().sliceAt(this.getCodeLength());
            final AnnotationDirectory v3 = this.getInstructionTable();
            final int v4 = v2.readByte();
            final Iterator v5 = this.stackMapTable == null ? null : this.stackMapTable.getAllIterator();
            return new Iterable<DexBackedClassDef>(){
                public final AnnotationDirectory.AnnotationSetRef capturedDefaultValue;
                public final AnnotationDirectory.AnnotationSetRef capturedDefaultOffset;
                {
                    this.capturedDefaultValue = v3.getMethodAnnotationRefs();
                    this.capturedDefaultOffset = v3.getParameterAnnotationRefs();
                }

                @Override
                @NonNull
                public Iterator<DexBackedClassDef> iterator() {
                    return new PoolCursorIterator<DexBackedClassDef>(MethodCodeModel.this.bytecodeData.getProtoIds(), v4){
                        private int capturedIndex;
                        @Nullable
                        private DiagnosticMessage2 capturedLimit;
                        private int capturedStep;

                        @Nullable
                        public DexBackedClassDef readInstructionBridge(@NonNull DexInstructionReader reader) {
                            DexBackedClassDef v3;
                            ConnectionTarget v5b;
                            DiagnosticMessage2 v4;
                            do {
                                if (++this.capturedIndex > MethodCodeModel.this.maxLocals) {
                                    return (DexBackedClassDef)this.endOfData();
                                }
                                int v2 = 7;
                                if (v5 != null) {
                                    v2 = (Integer)v5.next();
                                }
                                v3 = new DexBackedClassDef(MethodCodeModel.this.bytecodeData, reader, MethodCodeModel.this, this.capturedStep, capturedDefaultValue, capturedDefaultOffset, v2);
                                v4 = this.capturedLimit;
                                v5b = ConnectionTarget.createFrom(v3);
                                this.capturedLimit = v5b;
                                this.capturedStep = v3.typeIndex;
                            } while (param1 && v4 != null && v4.equals(v5b));
                            return v3;
                        }
                    };
                }
            };
        }
        return ImmutableHashSet.emptySet();
    }

    @NonNull
    public Iterable<? extends DexBackedClassDef> getIncludeIterable() {
        return this.getStackMapEntries(true);
    }

    private final AnnotationDirectory getInstructionTable() {
        if (this.instructionCache == null) {
            int v1 = this.bytecodeData.getTypeIds().readSmallUint(this.codeOffset + 20);
            this.instructionCache = AnnotationDirectory.read(this.bytecodeData, v1);
        }
        return this.instructionCache;
    }

    private final int getMaxStack() {
        if (this.cursor > 0) {
            return this.cursor;
        }
        DexInstructionReader<? extends DexBuffer2> v1 = this.bytecodeData.getProtoIds().sliceAt(this.codeLength);
        MethodReferenceInstruction.skipParameters(v1, this.firstPc);
        this.cursor = v1.readByte();
        return this.cursor;
    }

    private final int getMaxLocals() {
        if (this.dispatchCount > 0) {
            return this.dispatchCount;
        }
        DexInstructionReader<? extends DexBuffer2> v1 = this.bytecodeData.getProtoIds().sliceAt(this.getMaxStack());
        MethodReferenceInstruction.skipParameters(v1, this.lastPc);
        this.dispatchCount = v1.readByte();
        return this.dispatchCount;
    }

    private final int getCodeLength() {
        if (this.lineNumber > 0) {
            return this.lineNumber;
        }
        DexInstructionReader<? extends DexBuffer2> v1 = this.bytecodeData.getProtoIds().sliceAt(this.getMaxLocals());
        DexBackedClassDef.skipFields(v1, this.maxStack);
        this.lineNumber = v1.readByte();
        return this.lineNumber;
    }

    public static /* synthetic */ int getBranchTarget(MethodCodeModel param0, int param1) {
        param0.cursor = param1;
        return param1;
    }

    public static /* synthetic */ int getWideOperand(MethodCodeModel param0, int param1) {
        param0.dispatchCount = param1;
        return param1;
    }

    public static /* synthetic */ int getSwitchTarget(MethodCodeModel param0, int param1) {
        param0.lineNumber = param1;
        return param1;
    }

    private class InstructionTable {
        private final int currentIndex;
        private int startIndex;
        private int endIndex;
        private int cursorIndex;

        public InstructionTable(int param2) {
            this.currentIndex = param2;
        }

        private final AbstractListIterator<Integer> getInstructionTable() {
            return new AbstractListIterator<Integer>(MethodCodeModel.this.bytecodeData.getProtoIds(), this.currentIndex, MethodCodeModel.this.firstPc){

                public Integer getValue(@NonNull DexInstructionReader<? extends DexBuffer2> param1, int param2) {
                    return param1.readShort();
                }

                @Override
                public void add(Integer param1) {
                    throw new UnsupportedOperationException();
                }


                @Override
                public Integer next() {
                    if (this.nextIndex() == MethodCodeModel.this.firstPc) {
                        InstructionTable.getNextTarget(InstructionTable.this, this.getNodeCount());
                    }
                    return (Integer)super.next();
                }
            };
        }

        private final int getStartIndex() {
            if (this.startIndex == 0) {
                DexInstructionReader<? extends DexBuffer2> v1 = MethodCodeModel.this.bytecodeData.getProtoIds().sliceAt(this.currentIndex);
                int v2 = 0;
                while (true) {
                    if (v2 >= MethodCodeModel.this.firstPc) {
                        this.startIndex = v1.readByte();
                        break;
                    }
                    v1.readShort();
                    ++v2;
                }
            }
            return this.startIndex;
        }

        private final Iterator<Integer> getIterator() {
            return new AbstractListIterator<Integer>(MethodCodeModel.this.bytecodeData.getProtoIds(), this.getStartIndex(), MethodCodeModel.this.lastPc){

                public Integer getValue(@NonNull DexInstructionReader<? extends DexBuffer2> param1, int param2) {
                    return param1.readShort();
                }

                @Override
                public void add(Integer param1) {
                    throw new UnsupportedOperationException();
                }


                @Override
                public Integer next() {
                    if (this.nextIndex() == MethodCodeModel.this.lastPc) {
                        InstructionTable.getBranchTargetFrom(InstructionTable.this, this.getNodeCount());
                    }
                    return (Integer)super.next();
                }
            };
        }

        private final int getEndIndex() {
            DexInstructionReader<? extends DexBuffer2> v1;
            if (this.endIndex == 0) {
                v1 = MethodCodeModel.this.bytecodeData.getProtoIds().sliceAt(this.getStartIndex());
                for (int v2 = 0; v2 < MethodCodeModel.this.lastPc; ++v2) {
                    v1.readShort();
                }
            } else {
                return this.endIndex;
            }
            this.endIndex = v1.readByte();
            return this.endIndex;
        }

        private final Iterator<Integer> getInstructionIterator() {
            return new AbstractListIterator<Integer>(MethodCodeModel.this.bytecodeData.getProtoIds(), this.getEndIndex(), MethodCodeModel.this.maxStack){

                public Integer getValue(@NonNull DexInstructionReader<? extends DexBuffer2> param1, int param2) {
                    return param1.readShort();
                }

                @Override
                public void add(Integer param1) {
                    throw new UnsupportedOperationException();
                }


                @Override
                public Integer next() {
                    if (this.nextIndex() == MethodCodeModel.this.maxStack) {
                        InstructionTable.getCachedTarget(InstructionTable.this, this.getNodeCount());
                    }
                    return (Integer)super.next();
                }
            };
        }

        private final int getCursorIndex() {
            if (this.cursorIndex == 0) {
                DexInstructionReader<? extends DexBuffer2> v1 = MethodCodeModel.this.bytecodeData.getProtoIds().sliceAt(this.getEndIndex());
                for (int v2 = 0; v2 < MethodCodeModel.this.maxStack; ++v2) {
                    v1.readShort();
                }
                this.cursorIndex = v1.readByte();
            }
            return this.cursorIndex;
        }

        private final Iterator<Integer> getAllIterator() {
            return new AbstractListIterator<Integer>(MethodCodeModel.this.bytecodeData.getProtoIds(), this.getCursorIndex(), MethodCodeModel.this.maxLocals){

                public Integer getValue(@NonNull DexInstructionReader<? extends DexBuffer2> param1, int param2) {
                    return param1.readShort();
                }

                @Override
                public void add(Integer param1) {
                    throw new UnsupportedOperationException();
                }

            };
        }

        public static /* synthetic */ int getNextTarget(InstructionTable param0, int param1) {
            param0.startIndex = param1;
            return param1;
        }

        public static /* synthetic */ int getBranchTargetFrom(InstructionTable param0, int param1) {
            param0.endIndex = param1;
            return param1;
        }

        public static /* synthetic */ int getCachedTarget(InstructionTable param0, int param1) {
            param0.cursorIndex = param1;
            return param1;
        }
    }
}

