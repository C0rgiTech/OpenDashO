package com.preemptive.dasho;

import com.preemptive.dasho.ClassIdentity;
import com.preemptive.dasho.CodeItem;
import com.preemptive.dasho.DebugItem2;
import com.preemptive.dasho.DexBackedClassDef;
import com.preemptive.dasho.DexBuffer2;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.EpilogueBeginDebugItem;
import com.preemptive.dasho.ExclusionRule;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.InstructionIterator;
import com.preemptive.dasho.LineNumberDebugItem;
import com.preemptive.dasho.LocalVariableDebugItem;
import com.preemptive.dasho.MethodHandleEntry;
import com.preemptive.dasho.MethodTypeEntry;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PoolCursorIterator;
import com.preemptive.dasho.PrologueEndDebugItem2;
import com.preemptive.dasho.SetEntryIterator;
import com.preemptive.dasho.SetSourceFileDebugItem2;
import com.preemptive.dasho.VariableNameInfo;
import java.util.Arrays;
import java.util.Iterator;
import javax.annotation.Nullable;

public abstract class MemberEnumerator
implements Iterable<DebugItem2> {
    @NonNull
    public abstract Iterator<String> iterator(@Nullable DexInstructionReader var1);

    public static MemberEnumerator create(@NonNull DexFileReader param0, int param1, @NonNull CodeItem param2) {
        if (param1 == 0) {
            return EmptyEnumerator.INSTANCE;
        }
        return new MemberIterator(param0, param1, param2);
    }

    private static class MemberIterator
    extends MemberEnumerator {
        @NonNull
        public final DexFileReader classFilter;
        private final int elementCount;
        @NonNull
        private final CodeItem nameLookup;
        private static final VariableNameInfo currentElement = new VariableNameInfo(){

            @Override
            @Nullable
            public String getOwner() {
                return null;
            }

            @Override
            @Nullable
            public String getName() {
                return null;
            }

            @Override
            @Nullable
            public String getDescriptor() {
                return null;
            }
        };

        public MemberIterator(@NonNull DexFileReader param1, int param2, @NonNull CodeItem param3) {
            this.classFilter = param1;
            this.elementCount = param2;
            this.nameLookup = param3;
        }

        @NonNull
        @Override
        public Iterator<DebugItem2> iterator() {
            DexInstructionReader v1 = this.classFilter.getProtoIds().sliceAt(this.elementCount);
            int v2 = v1.readVarLong();
            int v3 = this.nameLookup.getRegistersSize();
            final VariableNameInfo[] v4 = new VariableNameInfo[v3];
            Arrays.fill(v4, currentElement);
            DexBackedClassDef v5 = this.nameLookup.method;
            SetEntryIterator v6 = new SetEntryIterator(v5.getParameterTypes(), v5.getAnnotations(), this.getNames(v1));
            int v7 = 0;
            if (!ExclusionRule.INCLUDE.matchesMask(this.nameLookup.method.getAccessFlags())) {
                v7 = 1;
                v4[0] = new VariableNameInfo() {

                    @Override
                    @Nullable
                    public String getOwner() {
                        return "this";
                    }

                    @Override
                    @Nullable
                    public String getName() {
                        return MemberIterator.this.nameLookup.method.getDeclaringClass();
                    }

                    @Override
                    @Nullable
                    public String getDescriptor() {
                        return null;
                    }
                };
            }
            while (v6.hasNext()) {
                v4[v7++] = (VariableNameInfo)v6.next();
            }
            if (v7 < v3) {
                int v8 = v3 - 1;
                while (true) {
                    v7 += -1;
                    if (v7 <= -1) {
                        break;
                    }
                    VariableNameInfo v9 = v4[v7];
                    String v10 = v9.getName();
                    if (v10 != null && (v10.equals("J") || v10.equals("D"))) {
                        v8 += -1;
                        if (v8 == v7) {
                            break;
                        }
                    }
                    v4[v8] = v9;
                    v4[v7] = currentElement;
                    v8 += -1;
                }
            }
            return new PoolCursorIterator<DebugItem2>(this.classFilter.getProtoIds(), v1.readByte()) {
                private int fieldIndex = 0;
                private int memberIndex = v2;

                @Override
                @Nullable
                public DebugItem2 readInstructionBridge(@NonNull DexInstructionReader param1) {
                    while (true) {
                        int v2x = param1.readStringIndex();
                        switch (v2x) {
                            case 0: {
                                return this.endOfData();
                            }
                            case 1: {
                                int var14 = param1.readShort();
                                this.fieldIndex += var14;
                                break;
                            }
                            case 2: {
                                int var13 = param1.readUnsignedByte();
                                this.memberIndex += var13;
                                break;
                            }
                            case 3: {
                                int var12 = param1.readShort();
                                String var17 = MemberIterator.this.classFilter.getFieldIds().get2(param1.readShort() - 1);
                                String var20 = MemberIterator.this.classFilter.getMethodIds().get2(param1.readShort() - 1);
                                ClassIdentity var22 = new ClassIdentity(this.fieldIndex, var12, var17, var20, null);
                                if (var12 >= 0 && var12 < v4.length) {
                                    v4[var12] = var22;
                                }
                                return var22;
                            }
                            case 4: {
                                int var11 = param1.readShort();
                                String var16 = MemberIterator.this.classFilter.getFieldIds().get2(param1.readShort() - 1);
                                String var19 = MemberIterator.this.classFilter.getMethodIds().get2(param1.readShort() - 1);
                                String var21 = MemberIterator.this.classFilter.getFieldIds().get2(param1.readShort() - 1);
                                ClassIdentity v7x = new ClassIdentity(this.fieldIndex, var11, var16, var19, var21);
                                if (var11 >= 0 && var11 < v4.length) {
                                    v4[var11] = v7x;
                                }
                                return v7x;
                            }
                            case 5: {
                                int var10 = param1.readShort();
                                boolean var15 = true;
                                VariableNameInfo var18;
                                if (var10 >= 0 && var10 < v4.length) {
                                    var18 = v4[var10];
                                } else {
                                    var18 = currentElement;
                                    var15 = false;
                                }
                                if (var18 instanceof LocalVariableDebugItem) {
                                    var18 = currentElement;
                                    var15 = false;
                                }
                                MethodTypeEntry v6x = new MethodTypeEntry(this.fieldIndex, var10, var18.getOwner(), var18.getName(), var18.getDescriptor());
                                if (var15) {
                                    v4[var10] = v6x;
                                }
                                return v6x;
                            }
                            case 6: {
                                int var9 = param1.readShort();
                                VariableNameInfo v4x;
                                if (var9 >= 0 && var9 < v4.length) {
                                    v4x = v4[var9];
                                } else {
                                    v4x = currentElement;
                                }
                                MethodHandleEntry v5x = new MethodHandleEntry(this.fieldIndex, var9, v4x.getOwner(), v4x.getName(), v4x.getDescriptor());
                                if (var9 >= 0 && var9 < v4.length) {
                                    v4[var9] = v5x;
                                }
                                return v5x;
                            }
                            case 7: {
                                return new PrologueEndDebugItem2(this.fieldIndex);
                            }
                            case 8: {
                                return new EpilogueBeginDebugItem(this.fieldIndex);
                            }
                            case 9: {
                                String var8 = MemberIterator.this.classFilter.getFieldIds().get2(param1.readShort() - 1);
                                return new SetSourceFileDebugItem2(this.fieldIndex, var8);
                            }
                            default: {
                                int v3x = v2x - 10;
                                this.fieldIndex += v3x / 15;
                                this.memberIndex += v3x % 15 - 4;
                                return new LineNumberDebugItem(this.fieldIndex, this.memberIndex);
                            }
                        }
                    }
                }
            };
        }

        @Override
        @NonNull
        public Iterator<String> iterator(@Nullable DexInstructionReader param1) {
            return this.getNames(param1);
        }

        @NonNull
        public InstructionIterator<String> getNames(@Nullable DexInstructionReader param1) {
            if (param1 == null) {
                param1 = this.classFilter.getProtoIds().sliceAt(this.elementCount);
                param1.reset();
            }
            int v2 = param1.readShort();
            return new InstructionIterator<String>(param1, v2){

                public String getElementAt(@NonNull DexInstructionReader param1, int param2) {
                    return classFilter.getFieldIds().get2(param1.readShort() - 1);
                }
            };
        }

        public static /* synthetic */ VariableNameInfo getCurrentElement() {
            return currentElement;
        }
    }

    private static class EmptyEnumerator
    extends MemberEnumerator {
        public static final EmptyEnumerator INSTANCE = new EmptyEnumerator();

        private EmptyEnumerator() {
        }

        @Override
        @NonNull
        public Iterator<DebugItem2> iterator() {
            return ImmutableHashSet.<DebugItem2>emptySet().iterator();
        }

        @Override
        @NonNull
        public Iterator<String> iterator(@Nullable DexInstructionReader param1) {
            return ImmutableHashSet.<String>emptySet().iterator();
        }
    }
}

