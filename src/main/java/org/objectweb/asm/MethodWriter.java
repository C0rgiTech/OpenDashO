package org.objectweb.asm;

import com.preemptive.dasho.ExpandingFrame;
import com.preemptive.dasho.LabelOffsetNode;
import com.preemptive.dasho.TryCatchBlock;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.AnnotationWriter;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.AttributeSet;
import org.objectweb.asm.ByteVector;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Frame;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodTooLargeException;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Symbol;
import org.objectweb.asm.SymbolTable;
import org.objectweb.asm.Type;
import org.objectweb.asm.TypePath;

public final class MethodWriter
extends MethodVisitor {
    private static final int[] STACK_SIZE_DELTA = new int[]{0, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 1, 1, 1, 2, 2, 1, 1, 1, 0, 0, 1, 2, 1, 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, -1, 0, -1, 0, -1, -1, -1, -1, -1, -2, -1, -2, -1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, -3, -4, -3, -4, -3, -3, -3, -3, -1, -2, 1, 1, 1, 2, 2, 2, 0, -1, -2, -1, -2, -1, -2, -1, -2, -1, -2, -1, -2, -1, -2, -1, -2, -1, -2, -1, -2, 0, 0, 0, 0, -1, -1, -1, -1, -1, -1, -1, -2, -1, -2, -1, -2, 0, 1, 0, 1, -1, -1, 0, 0, 1, 1, -1, 0, -1, 0, 0, 0, -3, -1, -1, -3, -3, -1, -1, -1, -1, -1, -1, -2, -2, -2, -2, -2, -2, -2, -2, 0, 1, 0, -1, -1, -1, -2, -1, -2, -1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, -1, -1, 0, 0, -1, -1, 0, 0};
    private final SymbolTable symbolTable;
    private final int accessFlags;
    private final int nameIndex;
    private final String name;
    private final int descriptorIndex;
    private final String descriptor;
    private int maxStack;
    private int maxLocals;
    private final ByteVector code = new ByteVector();
    private TryCatchBlock firstTryCatchBlock;
    private TryCatchBlock lastTryCatchBlock;
    private int lineNumberCount;
    private ByteVector lineNumberTable;
    private int localVariableCount;
    private ByteVector localVariableTable;
    private int localVariableTypeCount;
    private ByteVector localVariableTypeTable;
    private int frameCount;
    private ByteVector stackMapTable;
    private AnnotationWriter lastVisibleCodeTypeAnnotation;
    private AnnotationWriter lastInvisibleCodeTypeAnnotation;
    private Attribute firstAttribute;
    private final int exceptionCount;
    private final int[] exceptionTypeIndexes;
    private final int signatureIndex;
    private AnnotationWriter lastVisibleAnnotation;
    private AnnotationWriter lastInvisibleAnnotation;
    private int visibleAnnotableParameterCount;
    private AnnotationWriter[] lastVisibleParameterAnnotation;
    private int invisibleAnnotableParameterCount;
    private AnnotationWriter[] lastInvisibleParameterAnnotation;
    private AnnotationWriter lastVisibleTypeAnnotation;
    private AnnotationWriter lastInvisibleTypeAnnotation;
    private ByteVector annotationDefault;
    private int methodParameterCount;
    private ByteVector methodParameters;
    private Attribute lastAttribute;
    private final int computeMode;
    private Label firstLabel;
    private Label lastLabel;
    private Label currentBasicBlock;
    private int relativeStackSize;
    private int maxRelativeStackSize;
    private int currentLocals;
    private int previousFrameOffset;
    private int[] previousFrame;
    private int[] currentFrame;
    private boolean hasSubroutines;
    private boolean codeChanges;
    private int currentBytecodeOffset;
    private int copiedCodeOffset;
    private int copiedCodeLength;

    public MethodWriter(SymbolTable param1, int param2, String param3, String param4, String param5, String[] param6, int param7) {
        super(589824);
        int v8;
        this.symbolTable = param1;
        this.accessFlags = "<init>".equals(param3) ? param2 | 0x40000 : param2;
        this.nameIndex = param1.addUtf8Constant(param3);
        this.name = param3;
        this.descriptorIndex = param1.addUtf8Constant(param4);
        this.descriptor = param4;
        int n = this.signatureIndex = param5 == null ? 0 : param1.addUtf8Constant(param5);
        if (param6 == null || param6.length <= 0) {
            this.exceptionCount = 0;
            this.exceptionTypeIndexes = null;
        } else {
            this.exceptionCount = param6.length;
            this.exceptionTypeIndexes = new int[this.exceptionCount];
            for (v8 = 0; v8 < this.exceptionCount; ++v8) {
                this.exceptionTypeIndexes[v8] = param1.addClassConstant((String)param6[v8]).index;
            }
        }
        this.computeMode = param7;
        if (param7 == 0) return;
        v8 = Type.getArgumentsAndReturnSizes(param4) >> 2;
        if ((param2 & 8) != 0) {
            v8 += -1;
        }
        this.maxLocals = v8;
        this.currentLocals = v8;
        this.firstLabel = new Label();
        this.visitLabel(this.firstLabel);
    }

    public final boolean hasFrames() {
        return this.frameCount > 0;
    }

    public final boolean hasCodeChanges() {
        return this.codeChanges;
    }

    public void visitParameter(String param1, int param2) {
        if (this.methodParameters == null) {
            this.methodParameters = new ByteVector();
        }
        ++this.methodParameterCount;
        this.methodParameters.putShort(param1 == null ? 0 : this.symbolTable.addUtf8Constant(param1)).putShort(param2);
    }

    public AnnotationVisitor visitAnnotationDefault() {
        this.annotationDefault = new ByteVector();
        return new AnnotationWriter(this.symbolTable, false, this.annotationDefault, null);
    }

    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        if (param2) {
            this.lastVisibleAnnotation = AnnotationWriter.createAnnotation(this.symbolTable, param1, this.lastVisibleAnnotation);
            return this.lastVisibleAnnotation;
        }
        this.lastInvisibleAnnotation = AnnotationWriter.createAnnotation(this.symbolTable, param1, this.lastInvisibleAnnotation);
        return this.lastInvisibleAnnotation;
    }

    public AnnotationVisitor visitTypeAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (param4) {
            this.lastVisibleTypeAnnotation = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1, param2, param3, this.lastVisibleTypeAnnotation);
            return this.lastVisibleTypeAnnotation;
        }
        this.lastInvisibleTypeAnnotation = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1, param2, param3, this.lastInvisibleTypeAnnotation);
        return this.lastInvisibleTypeAnnotation;
    }

    public void visitAnnotableParameterCount(int param1, boolean param2) {
        if (param2) {
            this.visibleAnnotableParameterCount = param1;
            return;
        }
        this.invisibleAnnotableParameterCount = param1;
    }

    public AnnotationVisitor visitParameterAnnotation(int param1, String param2, boolean param3) {
        if (param3) {
            if (this.lastVisibleParameterAnnotation == null) {
                this.lastVisibleParameterAnnotation = new AnnotationWriter[Type.getArgumentCount(this.descriptor)];
            }
        } else {
            if (this.lastInvisibleParameterAnnotation == null) {
                this.lastInvisibleParameterAnnotation = new AnnotationWriter[Type.getArgumentCount(this.descriptor)];
            }
            this.lastInvisibleParameterAnnotation[param1] = AnnotationWriter.createAnnotation(this.symbolTable, param2, this.lastInvisibleParameterAnnotation[param1]);
            return this.lastInvisibleParameterAnnotation[param1];
        }
        this.lastVisibleParameterAnnotation[param1] = AnnotationWriter.createAnnotation(this.symbolTable, param2, this.lastVisibleParameterAnnotation[param1]);
        return this.lastVisibleParameterAnnotation[param1];
    }

    public void visitAttribute(Attribute param1) {
        if (param1.isUnknown()) {
            param1.nextAttribute = this.firstAttribute;
            this.firstAttribute = param1;
            return;
        }
        param1.nextAttribute = this.lastAttribute;
        this.lastAttribute = param1;
    }

    public void endMethod() {
    }

   public void visitFrame(int param1, int param2, Object[] param3, int param4, Object[] param5) {
      if (this.computeMode != 4) {
         if (this.computeMode == 3) {
            if (this.currentBasicBlock.frame == null) {
               this.currentBasicBlock.frame = new ExpandingFrame(this.currentBasicBlock);
               this.currentBasicBlock.frame.setInputFrameFromDescriptor(this.symbolTable, this.accessFlags, this.descriptor, param2);
               this.currentBasicBlock.frame.accept(this);
            } else {
               if (param1 == -1) {
                  this.currentBasicBlock.frame.setInputFrameFromApiFormat(this.symbolTable, param2, param3, param4, param5);
               }

               this.currentBasicBlock.frame.accept(this);
            }
         } else if (param1 == -1) {
            if (this.previousFrame == null) {
               int var8 = Type.getArgumentsAndReturnSizes(this.descriptor) >> 2;
               Frame var13 = new Frame(new Label());
               var13.setInputFrameFromDescriptor(this.symbolTable, this.accessFlags, this.descriptor, var8);
               var13.accept(this);
            }

            this.currentLocals = param2;
            int var9 = this.startFrame(this.code.length, param2, param4);

            for (int var14 = 0; var14 < param2; var14++) {
               this.currentFrame[var9++] = Frame.getAbstractTypeFromApiFormat(this.symbolTable, param3[var14]);
            }

            for (int var15 = 0; var15 < param4; var15++) {
               this.currentFrame[var9++] = Frame.getAbstractTypeFromApiFormat(this.symbolTable, param5[var15]);
            }

            this.endFrame();
         } else {
            if (this.symbolTable.getMajorVersion() < 50) {
               throw new IllegalArgumentException("Class versions V1_5 or less must use F_NEW frames.");
            }

            int v6;
            if (this.stackMapTable == null) {
               this.stackMapTable = new ByteVector();
               v6 = this.code.length;
            } else {
               v6 = this.code.length - this.previousFrameOffset - 1;
               if (v6 < 0) {
                  if (param1 == 3) {
                     return;
                  }

                  throw new IllegalStateException();
               }
            }

            switch (param1) {
               case 0:
                  this.currentLocals = param2;
                  this.stackMapTable.putByte(255).putShort(v6).putShort(param2);

                  for (int var11 = 0; var11 < param2; var11++) {
                     this.writeFrameType(param3[var11]);
                  }

                  this.stackMapTable.putShort(param4);

                  for (int var12 = 0; var12 < param4; var12++) {
                     this.writeFrameType(param5[var12]);
                  }
                  break;
               case 1:
                  this.currentLocals += param2;
                  this.stackMapTable.putByte(251 + param2).putShort(v6);

                  for (int v7 = 0; v7 < param2; v7++) {
                     this.writeFrameType(param3[v7]);
                  }
                  break;
               case 2:
                  this.currentLocals -= param2;
                  this.stackMapTable.putByte(251 - param2).putShort(v6);
                  break;
               case 3:
                  if (v6 < 64) {
                     this.stackMapTable.putByte(v6);
                  } else {
                     this.stackMapTable.putByte(251).putShort(v6);
                  }
                  break;
               case 4:
                  if (v6 < 64) {
                     this.stackMapTable.putByte(64 + v6);
                  } else {
                     this.stackMapTable.putByte(247).putShort(v6);
                  }

                  this.writeFrameType(param5[0]);
                  break;
               default:
                  throw new IllegalArgumentException();
            }

            this.previousFrameOffset = this.code.length;
            this.frameCount++;
         }

         if (this.computeMode == 2) {
            this.relativeStackSize = param4;

            for (int var10 = 0; var10 < param4; var10++) {
               if (param5[var10] == null || param5[var10] == null) {
                  this.relativeStackSize++;
               }
            }

            if (this.relativeStackSize > this.maxRelativeStackSize) {
               this.maxRelativeStackSize = this.relativeStackSize;
            }
         }

         this.maxStack = Math.max(this.maxStack, param4);
         this.maxLocals = Math.max(this.maxLocals, this.currentLocals);
      }
   }

    public void visitVarInsn(int param1) {
        this.currentBytecodeOffset = this.code.length;
        this.code.putByte(param1);
        if (this.currentBasicBlock == null) return;
        if (this.computeMode == 4 || this.computeMode == 3) {
            this.currentBasicBlock.frame.execute(param1, 0, null, null);
        } else {
            int v2 = this.relativeStackSize + STACK_SIZE_DELTA[param1];
            if (v2 > this.maxRelativeStackSize) {
                this.maxRelativeStackSize = v2;
            }
            this.relativeStackSize = v2;
        }
        if (param1 < 172 || param1 > 177) {
            if (param1 != 191) return;
        }
        this.endBasicBlock();
    }

    public void visitVariable(int param1, int param2) {
        this.currentBytecodeOffset = this.code.length;
        if (param1 == 17) {
            this.code.putByteShort(param1, param2);
        } else {
            this.code.putBytePair(param1, param2);
        }
        if (this.currentBasicBlock == null) return;
        if (this.computeMode == 4 || this.computeMode == 3) {
            this.currentBasicBlock.frame.execute(param1, param2, null, null);
            return;
        }
        if (param1 == 188) return;
        int v3 = this.relativeStackSize + 1;
        if (v3 > this.maxRelativeStackSize) {
            this.maxRelativeStackSize = v3;
        }
        this.relativeStackSize = v3;
    }

    public void visitVarInsn(int param1, int param2) {
        int v3;
        this.currentBytecodeOffset = this.code.length;
        if (param2 < 4 && param1 != 169) {
            v3 = param1 < 54 ? 26 + (param1 - 21 << 2) + param2 : 59 + (param1 - 54 << 2) + param2;
            this.code.putByte(v3);
        } else if (param2 >= 256) {
            this.code.putByte(196).putByteShort(param1, param2);
        } else {
            this.code.putBytePair(param1, param2);
        }
        if (this.currentBasicBlock != null) {
            if (this.computeMode == 4 || this.computeMode == 3) {
                this.currentBasicBlock.frame.execute(param1, param2, null, null);
            } else if (param1 == 169) {
                this.currentBasicBlock.flags = (short)(this.currentBasicBlock.flags | 0x40);
                this.currentBasicBlock.outputStackSize = (short)this.relativeStackSize;
                this.endBasicBlock();
            } else {
                v3 = this.relativeStackSize + STACK_SIZE_DELTA[param1];
                if (v3 > this.maxRelativeStackSize) {
                    this.maxRelativeStackSize = v3;
                }
                this.relativeStackSize = v3;
            }
        }
        if (this.computeMode != 0) {
            v3 = param1 != 22 && param1 != 24 && param1 != 55 && param1 != 57 ? param2 + 1 : param2 + 2;
            if (v3 > this.maxLocals) {
                this.maxLocals = v3;
            }
        }
        if (param1 < 54) return;
        if (this.computeMode != 4) return;
        if (this.firstTryCatchBlock == null) return;
        this.visitLabel(new Label());
    }

    public void visitTypeInsn(int param1, String param2) {
        this.currentBytecodeOffset = this.code.length;
        Symbol v3 = this.symbolTable.addClassConstant(param2);
        this.code.putByteShort(param1, v3.index);
        if (this.currentBasicBlock == null) return;
        if (this.computeMode != 4 && this.computeMode != 3) {
            if (param1 != 187) return;
            int v4 = this.relativeStackSize + 1;
            if (v4 > this.maxRelativeStackSize) {
                this.maxRelativeStackSize = v4;
            }
            this.relativeStackSize = v4;
            return;
        }
        this.currentBasicBlock.frame.execute(param1, this.currentBytecodeOffset, v3, this.symbolTable);
    }

   public void invokeInterface(int param1, String param2, String param3, String param4) {
      this.currentBytecodeOffset = this.code.length;
      var v5 = this.symbolTable.addFieldrefConstant(param2, param3, param4);
      this.code.putByteShort(param1, v5.index);
      if (this.currentBasicBlock != null) {
         if (this.computeMode != 4 && this.computeMode != 3) {
            int v7;
            label77: {
               int v6 = param4.charAt(0);
               switch (param1) {
                  case 178:
                     v7 = this.relativeStackSize + (v6 != 'D' && v6 != 'J' ? 1 : 2);
                     break label77;
                  case 179:
                     v7 = this.relativeStackSize + (v6 != 'D' && v6 != 'J' ? -1 : -2);
                     break label77;
                  case 180:
                     v7 = this.relativeStackSize + (v6 != 'D' && v6 != 'J' ? 0 : 1);
                     break label77;
                  case 181:
               }

               v7 = this.relativeStackSize + (v6 != 'D' && v6 != 'J' ? -2 : -3);
            }

            if (v7 > this.maxRelativeStackSize) {
               this.maxRelativeStackSize = v7;
            }

            this.relativeStackSize = v7;
         } else {
            this.currentBasicBlock.frame.execute(param1, 0, v5, this.symbolTable);
         }
      }
   }

    public void visitMethodInsn(int param1, String param2, String param3, String param4, boolean param5) {
        int v9;
        this.currentBytecodeOffset = this.code.length;
        Symbol v6 = this.symbolTable.addMethodrefConstant(param2, param3, param4, param5);
        if (param1 == 185) {
            this.code.putByteShort(185, v6.index).putBytePair(v6.getArgumentsAndReturnSizes() >> 2, 0);
        } else {
            this.code.putByteShort(param1, v6.index);
        }
        if (this.currentBasicBlock == null) return;
        if (this.computeMode != 4 && this.computeMode != 3) {
            int v7 = v6.getArgumentsAndReturnSizes();
            int v8 = (v7 & 3) - (v7 >> 2);
            v9 = param1 == 184 ? this.relativeStackSize + v8 + 1 : this.relativeStackSize + v8;
        } else {
            this.currentBasicBlock.frame.execute(param1, 0, v6, this.symbolTable);
            return;
        }
        if (v9 > this.maxRelativeStackSize) {
            this.maxRelativeStackSize = v9;
        }
        this.relativeStackSize = v9;
    }

    public void visitInvokeDynamicInsn(String param1, String param2, Handle param3, Object ... param4) {
        Symbol v5;
        block6: {
            block5: {
                this.currentBytecodeOffset = this.code.length;
                v5 = this.symbolTable.addInvokeDynamic(param1, param2, param3, param4);
                this.code.putByteShort(186, v5.index);
                this.code.putShort(0);
                if (this.currentBasicBlock == null) break block5;
                if (this.computeMode == 4 || this.computeMode == 3) break block6;
                int v6 = v5.getArgumentsAndReturnSizes();
                int v7 = (v6 & 3) - (v6 >> 2) + 1;
                int v8 = this.relativeStackSize + v7;
                if (v8 > this.maxRelativeStackSize) {
                    this.maxRelativeStackSize = v8;
                }
                this.relativeStackSize = v8;
            }
            return;
        }
        this.currentBasicBlock.frame.execute(186, 0, v5, this.symbolTable);
    }

    public void visitJumpInsn(int param1, Label param2) {
        boolean v4;
        int v3;
        block14: {
            block17: {
                block18: {
                    block15: {
                        block16: {
                            this.currentBytecodeOffset = this.code.length;
                            v3 = param1 >= 200 ? param1 - 33 : param1;
                            v4 = false;
                            if ((param2.flags & 4) == 0 || param2.bytecodeOffset - this.code.length >= Short.MIN_VALUE) break block15;
                            if (v3 != 167) break block16;
                            this.code.putByte(200);
                            break block17;
                        }
                        if (v3 != 168) break block18;
                        this.code.putByte(201);
                        break block17;
                    }
                    if (v3 != param1) {
                        this.code.putByte(param1);
                        ByteVector byteVector = this.code;
                        param2.put(byteVector, byteVector.length - 1, true);
                        break block14;
                    } else {
                        this.code.putByte(v3);
                        ByteVector byteVector = this.code;
                        param2.put(byteVector, byteVector.length - 1, false);
                    }
                    break block14;
                }
                this.code.putByte(v3 >= 198 ? v3 ^ 1 : (v3 + 1 ^ 1) - 1);
                this.code.putShort(8);
                this.code.putByte(220);
                this.codeChanges = true;
                v4 = true;
            }
            ByteVector byteVector = this.code;
            param2.put(byteVector, byteVector.length - 1, true);
        }
        if (this.currentBasicBlock == null) return;
        Label v5 = null;
        if (this.computeMode == 4) {
            this.currentBasicBlock.frame.execute(v3, 0, null, null);
            param2.getCanonicalInstance().flags = (short)(param2.getCanonicalInstance().flags | 2);
            this.addLabelInstruction(0, param2);
            if (v3 != 167) {
                v5 = new Label();
            }
        } else if (this.computeMode == 3) {
            this.currentBasicBlock.frame.execute(v3, 0, null, null);
        } else if (this.computeMode == 2) {
            this.relativeStackSize += STACK_SIZE_DELTA[v3];
        } else if (v3 == 168) {
            if ((param2.flags & 0x20) == 0) {
                param2.flags = (short)(param2.flags | 0x20);
                this.hasSubroutines = true;
            }
            this.currentBasicBlock.flags = (short)(this.currentBasicBlock.flags | 0x10);
            this.addLabelInstruction(this.relativeStackSize + 1, param2);
            v5 = new Label();
        } else {
            this.relativeStackSize += STACK_SIZE_DELTA[v3];
            this.addLabelInstruction(this.relativeStackSize, param2);
        }
        if (v5 != null) {
            if (v4) {
                v5.flags = (short)(v5.flags | 2);
            }
            this.visitLabel(v5);
        }
        if (v3 != 167) return;
        this.endBasicBlock();
    }

    public void visitLabel(Label param1) {
        block9: {
            block12: {
                block11: {
                    block10: {
                        block8: {
                            this.codeChanges |= param1.resolve(this.code.data, this.stackMapTable, this.code.length);
                            if ((param1.flags & 1) != 0) {
                                return;
                            }
                            if (this.computeMode != 4) break block8;
                            if (this.currentBasicBlock == null) break block9;
                            if (param1.bytecodeOffset == this.currentBasicBlock.bytecodeOffset) {
                                this.currentBasicBlock.flags = (short)(this.currentBasicBlock.flags | param1.flags & 2);
                                param1.frame = this.currentBasicBlock.frame;
                                return;
                            }
                            break block10;
                        }
                        if (this.computeMode != 3) break block11;
                        if (this.currentBasicBlock == null) {
                            this.currentBasicBlock = param1;
                            return;
                        }
                        break block12;
                    }
                    this.addLabelInstruction(0, param1);
                    break block9;
                }
                if (this.computeMode != 1) {
                    if (this.computeMode != 2) return;
                    if (this.currentBasicBlock != null) return;
                    this.currentBasicBlock = param1;
                    return;
                }
                if (this.currentBasicBlock != null) {
                    this.currentBasicBlock.outputStackMax = (short)this.maxRelativeStackSize;
                    this.addLabelInstruction(this.relativeStackSize, param1);
                }
                this.currentBasicBlock = param1;
                this.relativeStackSize = 0;
                this.maxRelativeStackSize = 0;
                if (this.lastLabel != null) {
                    this.lastLabel.nextBasicBlock = param1;
                }
                this.lastLabel = param1;
                return;
            }
            this.currentBasicBlock.frame.owner = param1;
            return;
        }
        if (this.lastLabel != null) {
            if (param1.bytecodeOffset == this.lastLabel.bytecodeOffset) {
                this.lastLabel.flags = (short)(this.lastLabel.flags | param1.flags & 2);
                param1.frame = this.lastLabel.frame;
                this.currentBasicBlock = this.lastLabel;
                return;
            }
            this.lastLabel.nextBasicBlock = param1;
        }
        this.lastLabel = param1;
        this.currentBasicBlock = param1;
        param1.frame = new Frame(param1);
    }

    public void visitLdcInsn(Object param1) {
        char v4;
        this.currentBytecodeOffset = this.code.length;
        Symbol v2 = this.symbolTable.addConstantValue(param1);
        int v3 = v2.index;
        boolean bl = v2.tag == 5 || v2.tag == 6 || v2.tag == 17 && ((v4 = v2.descriptor.charAt(0)) == 'J' || v4 == 'D');
        boolean v5 = bl;
        if (v5) {
            this.code.putByteShort(20, v3);
        } else if (v3 >= 256) {
            this.code.putByteShort(19, v3);
        } else {
            this.code.putBytePair(18, v3);
        }
        if (this.currentBasicBlock == null) return;
        if (this.computeMode != 4 && this.computeMode != 3) {
            int v6 = this.relativeStackSize + (v5 ? 2 : 1);
            if (v6 > this.maxRelativeStackSize) {
                this.maxRelativeStackSize = v6;
            }
            this.relativeStackSize = v6;
            return;
        }
        this.currentBasicBlock.frame.execute(18, 0, v2, this.symbolTable);
    }

    public void visitIincInsn(int param1, int param2) {
        this.currentBytecodeOffset = this.code.length;
        if (param1 <= 255 && param2 <= 127 && param2 >= -128) {
            this.code.putByte(132).putBytePair(param1, param2);
        } else {
            this.code.putByte(196).putByteShort(132, param1).putShort(param2);
        }
        if (this.currentBasicBlock != null && (this.computeMode == 4 || this.computeMode == 3)) {
            this.currentBasicBlock.frame.execute(132, param1, null, null);
        }
        if (this.computeMode == 0) return;
        int v3 = param1 + 1;
        if (v3 <= this.maxLocals) return;
        this.maxLocals = v3;
    }

    public void visitTableSwitchInsn(int param1, int param2, Label param3, Label ... param4) {
        this.currentBytecodeOffset = this.code.length;
        this.code.putByte(170).putByteArray(null, 0, (4 - this.code.length % 4) % 4);
        param3.put(this.code, this.currentBytecodeOffset, true);
        this.code.putInt(param1).putInt(param2);
        int v5 = param4.length;
        for (int v6 = 0; v6 < v5; ++v6) {
            Label v7 = param4[v6];
            v7.put(this.code, this.currentBytecodeOffset, true);
        }
        this.writeSwitchInsn(param3, param4);
    }

    public void visitLookupSwitchInsn(Label param1, int[] param2, Label[] param3) {
        this.currentBytecodeOffset = this.code.length;
        this.code.putByte(171).putByteArray(null, 0, (4 - this.code.length % 4) % 4);
        param1.put(this.code, this.currentBytecodeOffset, true);
        this.code.putInt(param3.length);
        for (int v4 = 0; v4 < param3.length; ++v4) {
            this.code.putInt(param2[v4]);
            param3[v4].put(this.code, this.currentBytecodeOffset, true);
        }
        this.writeSwitchInsn(param1, param3);
    }

    private final void writeSwitchInsn(Label param1, Label[] param2) {
        if (this.currentBasicBlock == null) return;
        if (this.computeMode == 4) {
            Label v5;
            this.currentBasicBlock.frame.execute(171, 0, null, null);
            this.addLabelInstruction(0, param1);
            param1.getCanonicalInstance().flags = (short)(param1.getCanonicalInstance().flags | 2);
            int v3 = param2.length;
            for (int v4 = 0; v4 < v3; v5.getCanonicalInstance().flags = (short)(v5.getCanonicalInstance().flags | 2), ++v4) {
                v5 = param2[v4];
                this.addLabelInstruction(0, v5);
            }
        } else if (this.computeMode == 1) {
            --this.relativeStackSize;
            this.addLabelInstruction(this.relativeStackSize, param1);
            for (Label v5 : param2) {
                this.addLabelInstruction(this.relativeStackSize, v5);
            }
        }
        this.endBasicBlock();
    }

    public void visitMultiANewArrayInsn(String param1, int param2) {
        block4: {
            block3: {
                this.currentBytecodeOffset = this.code.length;
                Symbol v3 = this.symbolTable.addClassConstant(param1);
                this.code.putByteShort(197, v3.index).putByte(param2);
                if (this.currentBasicBlock == null) break block3;
                if (this.computeMode != 4 && this.computeMode != 3) break block4;
                this.currentBasicBlock.frame.execute(197, param2, v3, this.symbolTable);
            }
            return;
        }
        this.relativeStackSize += 1 - param2;
    }

    public AnnotationVisitor visitInsnAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (param4) {
            this.lastVisibleCodeTypeAnnotation = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1 & 0xFF0000FF | this.currentBytecodeOffset << 8, param2, param3, this.lastVisibleCodeTypeAnnotation);
            return this.lastVisibleCodeTypeAnnotation;
        }
        this.lastInvisibleCodeTypeAnnotation = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1 & 0xFF0000FF | this.currentBytecodeOffset << 8, param2, param3, this.lastInvisibleCodeTypeAnnotation);
        return this.lastInvisibleCodeTypeAnnotation;
    }

    public void visitTryCatchBlock(Label param1, Label param2, Label param3, String param4) {
        TryCatchBlock v5 = new TryCatchBlock(param1, param2, param3, param4 != null ? this.symbolTable.addClassConstant((String)param4).index : 0, param4);
        if (this.firstTryCatchBlock == null) {
            this.firstTryCatchBlock = v5;
        } else {
            this.lastTryCatchBlock.next = v5;
        }
        this.lastTryCatchBlock = v5;
    }

    public AnnotationVisitor visitTryCatchAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (param4) {
            this.lastVisibleCodeTypeAnnotation = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1, param2, param3, this.lastVisibleCodeTypeAnnotation);
            return this.lastVisibleCodeTypeAnnotation;
        }
        this.lastInvisibleCodeTypeAnnotation = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1, param2, param3, this.lastInvisibleCodeTypeAnnotation);
        return this.lastInvisibleCodeTypeAnnotation;
    }

    public void visitLocalVariable(String param1, String param2, String param3, Label param4, Label param5, int param6) {
        char v7;
        int v8;
        if (param3 != null) {
            if (this.localVariableTypeTable == null) {
                this.localVariableTypeTable = new ByteVector();
            }
            ++this.localVariableTypeCount;
            this.localVariableTypeTable.putShort(param4.bytecodeOffset).putShort(param5.bytecodeOffset - param4.bytecodeOffset).putShort(this.symbolTable.addUtf8Constant(param1)).putShort(this.symbolTable.addUtf8Constant(param3)).putShort(param6);
        }
        if (this.localVariableTable == null) {
            this.localVariableTable = new ByteVector();
        }
        ++this.localVariableCount;
        this.localVariableTable.putShort(param4.bytecodeOffset).putShort(param5.bytecodeOffset - param4.bytecodeOffset).putShort(this.symbolTable.addUtf8Constant(param1)).putShort(this.symbolTable.addUtf8Constant(param2)).putShort(param6);
        if (this.computeMode != 0 && (v8 = param6 + ((v7 = param2.charAt(0)) == 'J' || v7 == 'D' ? 2 : 1)) > this.maxLocals) {
            this.maxLocals = v8;
        }
    }

    public AnnotationVisitor visitLocalVariableAnnotation(int param1, TypePath param2, Label[] param3, Label[] param4, int[] param5, String param6, boolean param7) {
        ByteVector v8 = new ByteVector();
        v8.putByte(param1 >>> 24).putShort(param3.length);
        for (int v9 = 0; v9 < param3.length; ++v9) {
            v8.putShort(param3[v9].bytecodeOffset).putShort(param4[v9].bytecodeOffset - param3[v9].bytecodeOffset).putShort(param5[v9]);
        }
        TypePath.put(param2, v8);
        v8.putShort(this.symbolTable.addUtf8Constant(param6)).putShort(0);
        if (param7) {
            this.lastVisibleCodeTypeAnnotation = new AnnotationWriter(this.symbolTable, true, v8, this.lastVisibleCodeTypeAnnotation);
            return this.lastVisibleCodeTypeAnnotation;
        }
        this.lastInvisibleCodeTypeAnnotation = new AnnotationWriter(this.symbolTable, true, v8, this.lastInvisibleCodeTypeAnnotation);
        return this.lastInvisibleCodeTypeAnnotation;
    }

    public void visitLineNumber(int param1, Label param2) {
        if (this.lineNumberTable == null) {
            this.lineNumberTable = new ByteVector();
        }
        ++this.lineNumberCount;
        this.lineNumberTable.putShort(param2.bytecodeOffset);
        this.lineNumberTable.putShort(param1);
    }

    public void visitMaxs(int param1, int param2) {
        if (this.computeMode == 4) {
            this.computeFrames();
            return;
        }
        if (this.computeMode == 1) {
            this.computeMaxStackAndLocals();
            return;
        }
        if (this.computeMode == 2) {
            this.maxStack = this.maxRelativeStackSize;
            return;
        }
        this.maxStack = param1;
        this.maxLocals = param2;
    }

   private final void computeFrames() {
      for (TryCatchBlock v1 = this.firstTryCatchBlock; v1 != null; v1 = v1.next) {
         var v2 = v1.typeDescriptor == null ? "java/lang/Throwable" : v1.typeDescriptor;
         int v3 = Frame.getAbstractTypeFromInternalName(this.symbolTable, v2);
         var v4 = v1.handler.getCanonicalInstance();
         v4.flags = (short)(v4.flags | 2);
         var v5 = v1.start.getCanonicalInstance();

         for (Label v6 = v1.end.getCanonicalInstance(); v5 != v6; v5 = v5.nextBasicBlock) {
            v5.subroutineRetSuccessors = new LabelOffsetNode(v3, v4, v5.subroutineRetSuccessors);
         }
      }

      var var10 = this.firstLabel.frame;
      var10.setInputFrameFromDescriptor(this.symbolTable, this.accessFlags, this.descriptor, this.maxLocals);
      var10.accept(this);
      Label var11 = this.firstLabel;
      var11.nextListElement = Label.EMPTY_LIST;
      var var12 = 0;

      while (var11 != Label.EMPTY_LIST) {
         var var13 = var11;
         var11 = var11.nextListElement;
         var13.nextListElement = null;
         var13.flags = (short)(var13.flags | 8);
         var var15 = var13.frame.getInputStackSize() + var13.outputStackMax;
         if (var15 > var12) {
            var12 = var15;
         }

         for (LabelOffsetNode v7 = var13.subroutineRetSuccessors; v7 != null; v7 = v7.next) {
            var v8 = v7.label.getCanonicalInstance();
            boolean v9 = var13.frame.merge(this.symbolTable, v8.frame, v7.offset);
            if (v9 && v8.nextListElement == null) {
               v8.nextListElement = var11;
               var11 = v8;
            }
         }
      }

      for (Label var14 = this.firstLabel; var14 != null; var14 = var14.nextBasicBlock) {
         if ((var14.flags & 10) == 10) {
            var14.frame.accept(this);
         }

         if ((var14.flags & 8) == 0) {
            var var16 = var14.nextBasicBlock;
            var var17 = var14.bytecodeOffset;
            var var18 = (var16 == null ? this.code.length : var16.bytecodeOffset) - 1;
            if (var18 >= var17) {
               for (int var19 = var17; var19 < var18; var19++) {
                  this.code.data[var19] = 0;
               }

               this.code.data[var18] = -65;
               int var20 = this.startFrame(var17, 0, 1);
               this.currentFrame[var20] = Frame.getAbstractTypeFromInternalName(this.symbolTable, "java/lang/Throwable");
               this.endFrame();
               this.firstTryCatchBlock = TryCatchBlock.moveLabels(this.firstTryCatchBlock, var14, var16);
               var12 = Math.max(var12, 1);
            }
         }
      }

      this.maxStack = var12;
   }

   private final void computeMaxStackAndLocals() {
      for (TryCatchBlock v1 = this.firstTryCatchBlock; v1 != null; v1 = v1.next) {
         Label v2 = v1.handler;
         Label v3 = v1.start;

         for (Label v4 = v1.end; v3 != v4; v3 = v3.nextBasicBlock) {
            if ((v3.flags & 16) == 0) {
               v3.subroutineRetSuccessors = new LabelOffsetNode(Integer.MAX_VALUE, v2, v3.subroutineRetSuccessors);
            } else {
               v3.subroutineRetSuccessors.next.next = new LabelOffsetNode(Integer.MAX_VALUE, v2, v3.subroutineRetSuccessors.next.next);
            }
         }
      }

      if (this.hasSubroutines) {
         int var9 = 1;
         this.firstLabel.markSubroutine((short)1);

         for (int var11 = 1; var11 <= var9; var11++) {
            for (Label var14 = this.firstLabel; var14 != null; var14 = var14.nextBasicBlock) {
               if ((var14.flags & 16) != 0 && var14.subroutineId == var11) {
                  var v5 = var14.subroutineRetSuccessors.next.label;
                  if (v5.subroutineId == 0) {
                     v5.markSubroutine((short)(++var9));
                  }
               }
            }
         }

         for (Label var12 = this.firstLabel; var12 != null; var12 = var12.nextBasicBlock) {
            if ((var12.flags & 16) != 0) {
               var var15 = var12.subroutineRetSuccessors.next.label;
               var15.addSubroutineRetSuccessors(var12);
            }
         }
      }

      Label var10 = this.firstLabel;
      var10.nextListElement = Label.EMPTY_LIST;
      int var13 = this.maxStack;

      while (var10 != Label.EMPTY_LIST) {
         var var16 = var10;
         var10 = var10.nextListElement;
         var var17 = var16.inputStackSize;
         int v6 = var17 + var16.outputStackMax;
         if (v6 > var13) {
            var13 = v6;
         }

         var v7 = var16.subroutineRetSuccessors;
         if ((var16.flags & 16) != 0) {
            v7 = v7.next;
         }

         for (; v7 != null; v7 = v7.next) {
            var v8 = v7.label;
            if (v8.nextListElement == null) {
               v8.inputStackSize = (short)(v7.offset == Integer.MAX_VALUE ? 1 : var17 + v7.offset);
               v8.nextListElement = var10;
               var10 = v8;
            }
         }
      }

      this.maxStack = var13;
   }

    public void visitMaxs() {
    }

    private final void addLabelInstruction(int param1, Label param2) {
        this.currentBasicBlock.subroutineRetSuccessors = new LabelOffsetNode(param1, param2, this.currentBasicBlock.subroutineRetSuccessors);
    }

    private final void endBasicBlock() {
        if (this.computeMode == 4) {
            Label v1 = new Label();
            v1.frame = new Frame(v1);
            v1.resolve(this.code.data, this.stackMapTable, this.code.length);
            this.lastLabel.nextBasicBlock = v1;
            this.lastLabel = v1;
            this.currentBasicBlock = null;
        } else if (this.computeMode == 1) {
            this.currentBasicBlock.outputStackMax = (short)this.maxRelativeStackSize;
            this.currentBasicBlock = null;
        }
    }

    public final int startFrame(int param1, int param2, int param3) {
        int v4 = 3 + param2 + param3;
        if (this.currentFrame == null || this.currentFrame.length < v4) {
            this.currentFrame = new int[v4];
        }
        this.currentFrame[0] = param1;
        this.currentFrame[1] = param2;
        this.currentFrame[2] = param3;
        return 3;
    }

    public final void setFrameType(int param1, int param2) {
        this.currentFrame[param1] = param2;
    }

    public final void endFrame() {
        if (this.previousFrame != null) {
            if (this.stackMapTable == null) {
                this.stackMapTable = new ByteVector();
            }
            this.writeFrame();
            ++this.frameCount;
        }
        this.previousFrame = this.currentFrame;
        this.currentFrame = null;
    }

   private final void writeFrame() {
      int v1 = this.currentFrame[1];
      int v2 = this.currentFrame[2];
      if (this.symbolTable.getMajorVersion() < 50) {
         this.stackMapTable.putShort(this.currentFrame[0]).putShort(v1);
         this.writeFrameTypes(3, 3 + v1);
         this.stackMapTable.putShort(v2);
         this.writeFrameTypes(3 + v1, 3 + v1 + v2);
      } else {
         int v3 = this.frameCount == 0 ? this.currentFrame[0] : this.currentFrame[0] - this.previousFrame[0] - 1;
         int v4 = this.previousFrame[1];
         int v5 = v1 - v4;
         int v6 = 255;
         if (v2 == 0) {
            switch (v5) {
               case -3:
               case -2:
               case -1:
                  v6 = 248;
                  break;
               case 0:
                  v6 = v3 < 64 ? 0 : 251;
                  break;
               case 1:
               case 2:
               case 3:
                  v6 = 252;
            }
         } else if (v5 == 0 && v2 == 1) {
            v6 = v3 < 63 ? 64 : 247;
         }

         if (v6 != 255) {
            int v7 = 3;

            for (int v8 = 0; v8 < v4 && v8 < v1; v8++) {
               if (this.currentFrame[v7] != this.previousFrame[v7]) {
                  v6 = 255;
                  break;
               }

               v7++;
            }
         }

         switch (v6) {
            case 0:
               this.stackMapTable.putByte(v3);
               break;
            case 64:
               this.stackMapTable.putByte(64 + v3);
               this.writeFrameTypes(3 + v1, 4 + v1);
               break;
            case 247:
               this.stackMapTable.putByte(247).putShort(v3);
               this.writeFrameTypes(3 + v1, 4 + v1);
               break;
            case 248:
               this.stackMapTable.putByte(251 + v5).putShort(v3);
               break;
            case 251:
               this.stackMapTable.putByte(251).putShort(v3);
               break;
            case 252:
               this.stackMapTable.putByte(251 + v5).putShort(v3);
               this.writeFrameTypes(3 + v4, 3 + v1);
               break;
            case 255:
            default:
               this.stackMapTable.putByte(255).putShort(v3).putShort(v1);
               this.writeFrameTypes(3, 3 + v1);
               this.stackMapTable.putShort(v2);
               this.writeFrameTypes(3 + v1, 3 + v1 + v2);
         }
      }
   }

    private final void writeFrameTypes(int param1, int param2) {
        int v3 = param1;
        while (v3 < param2) {
            Frame.putVerificationType(this.symbolTable, this.currentFrame[v3], this.stackMapTable);
            ++v3;
        }
    }

    private final void writeFrameType(Object param1) {
        if (param1 instanceof Integer) {
            this.stackMapTable.putByte((Integer)param1);
            return;
        }
        if (param1 instanceof String) {
            this.stackMapTable.putByte(7).putShort(this.symbolTable.addClassConstant((String)((String)param1)).index);
            return;
        }
        this.stackMapTable.putByte(8);
        ((Label)param1).put(this.stackMapTable);
    }

    public final boolean canCopyMethodInfo(ClassReader param1, boolean param2, boolean param3, int param4, int param5, int param6) {
        block6: {
            int v9;
            int v8;
            block5: {
                if (param1 != this.symbolTable.getClassReader()) return false;
                if (param4 != this.descriptorIndex) return false;
                if (param5 != this.signatureIndex) return false;
                if (param3 != ((this.accessFlags & 0x20000) != 0)) {
                    return false;
                }
                boolean v7 = this.symbolTable.getMajorVersion() < 49 && (this.accessFlags & 0x1000) != 0;
                if (param2 != v7) {
                    return false;
                }
                if (param6 == 0) {
                    if (this.exceptionCount == 0) return true;
                    return false;
                }
                if (param1.readUnsignedShort(param6) != this.exceptionCount) return true;
                v8 = param6 + 2;
                v9 = 0;
                if (!true) break block5;
                if (v9 >= this.exceptionCount) return true;
                if (param1.readUnsignedShort(v8) != this.exceptionTypeIndexes[v9]) break block6;
            }
            do {
                v8 += 2;
                ++v9;
                if (v9 >= this.exceptionCount) return true;
            } while (param1.readUnsignedShort(v8) == this.exceptionTypeIndexes[v9]);
        }
        return false;
    }

    public final void setCopiedCodeRange(int param1, int param2) {
        this.copiedCodeOffset = param1 + 6;
        this.copiedCodeLength = param2 - 6;
    }

    public final int computeMethodInfoSize() {
        if (this.copiedCodeOffset != 0) {
            return 6 + this.copiedCodeLength;
        }
        int v1 = 8;
        if (this.code.length > 0) {
            if (this.code.length > 65535) {
                throw new MethodTooLargeException(this.symbolTable.getClassName(), this.name, this.descriptor, this.code.length);
            }
            this.symbolTable.addUtf8Constant("Code");
            v1 = 8 + (16 + this.code.length + TryCatchBlock.compareEnd(this.firstTryCatchBlock));
            if (this.stackMapTable != null) {
                boolean v2 = this.symbolTable.getMajorVersion() >= 50;
                this.symbolTable.addUtf8Constant(v2 ? "StackMapTable" : "StackMap");
                v1 += 8 + this.stackMapTable.length;
            }
            if (this.lineNumberTable != null) {
                this.symbolTable.addUtf8Constant("LineNumberTable");
                v1 += 8 + this.lineNumberTable.length;
            }
            if (this.localVariableTable != null) {
                this.symbolTable.addUtf8Constant("LocalVariableTable");
                v1 += 8 + this.localVariableTable.length;
            }
            if (this.localVariableTypeTable != null) {
                this.symbolTable.addUtf8Constant("LocalVariableTypeTable");
                v1 += 8 + this.localVariableTypeTable.length;
            }
            if (this.lastVisibleCodeTypeAnnotation != null) {
                v1 += this.lastVisibleCodeTypeAnnotation.computeAnnotationSize("RuntimeVisibleTypeAnnotations");
            }
            if (this.lastInvisibleCodeTypeAnnotation != null) {
                v1 += this.lastInvisibleCodeTypeAnnotation.computeAnnotationSize("RuntimeInvisibleTypeAnnotations");
            }
            if (this.firstAttribute != null) {
                v1 += this.firstAttribute.computeSize(this.symbolTable, this.code.data, this.code.length, this.maxStack, this.maxLocals);
            }
        }
        if (this.exceptionCount > 0) {
            this.symbolTable.addUtf8Constant("Exceptions");
            v1 += 8 + 2 * this.exceptionCount;
        }
        v1 += Attribute.computeCommonAttributesSize(this.symbolTable, this.accessFlags, this.signatureIndex);
        v1 += AnnotationWriter.computeTypeAnnotationsSize(this.lastVisibleAnnotation, this.lastInvisibleAnnotation, this.lastVisibleTypeAnnotation, this.lastInvisibleTypeAnnotation);
        if (this.lastVisibleParameterAnnotation != null) {
            v1 += AnnotationWriter.computeAnnotationsSize("RuntimeVisibleParameterAnnotations", this.lastVisibleParameterAnnotation, this.visibleAnnotableParameterCount == 0 ? this.lastVisibleParameterAnnotation.length : this.visibleAnnotableParameterCount);
        }
        if (this.lastInvisibleParameterAnnotation != null) {
            v1 += AnnotationWriter.computeAnnotationsSize("RuntimeInvisibleParameterAnnotations", this.lastInvisibleParameterAnnotation, this.invisibleAnnotableParameterCount == 0 ? this.lastInvisibleParameterAnnotation.length : this.invisibleAnnotableParameterCount);
        }
        if (this.annotationDefault != null) {
            this.symbolTable.addUtf8Constant("AnnotationDefault");
            v1 += 6 + this.annotationDefault.length;
        }
        if (this.methodParameters != null) {
            this.symbolTable.addUtf8Constant("MethodParameters");
            v1 += 7 + this.methodParameters.length;
        }
        if (this.lastAttribute == null) return v1;
        return v1 += this.lastAttribute.getSize(this.symbolTable);
    }

    public final void putMethodInfo(ByteVector param1) {
        boolean v2 = this.symbolTable.getMajorVersion() < 49;
        int v3 = v2 ? 4096 : 0;
        param1.putShort(this.accessFlags & ~v3).putShort(this.nameIndex).putShort(this.descriptorIndex);
        if (this.copiedCodeOffset != 0) {
            param1.putByteArray(this.symbolTable.getClassReader().classFileBuffer, this.copiedCodeOffset, this.copiedCodeLength);
            return;
        }
        int v4 = 0;
        if (this.code.length > 0) {
            v4 = 1;
        }
        if (this.exceptionCount > 0) {
            ++v4;
        }
        if ((this.accessFlags & 0x1000) != 0 && v2) {
            ++v4;
        }
        if (this.signatureIndex != 0) {
            ++v4;
        }
        if ((this.accessFlags & 0x20000) != 0) {
            ++v4;
        }
        if (this.lastVisibleAnnotation != null) {
            ++v4;
        }
        if (this.lastInvisibleAnnotation != null) {
            ++v4;
        }
        if (this.lastVisibleParameterAnnotation != null) {
            ++v4;
        }
        if (this.lastInvisibleParameterAnnotation != null) {
            ++v4;
        }
        if (this.lastVisibleTypeAnnotation != null) {
            ++v4;
        }
        if (this.lastInvisibleTypeAnnotation != null) {
            ++v4;
        }
        if (this.annotationDefault != null) {
            ++v4;
        }
        if (this.methodParameters != null) {
            ++v4;
        }
        if (this.lastAttribute != null) {
            v4 += this.lastAttribute.getCount();
        }
        param1.putShort(v4);
        if (this.code.length > 0) {
            int v5 = 10 + this.code.length + TryCatchBlock.compareEnd(this.firstTryCatchBlock);
            int v6 = 0;
            if (this.stackMapTable != null) {
                v5 += 8 + this.stackMapTable.length;
                v6 = 1;
            }
            if (this.lineNumberTable != null) {
                v5 += 8 + this.lineNumberTable.length;
                ++v6;
            }
            if (this.localVariableTable != null) {
                v5 += 8 + this.localVariableTable.length;
                ++v6;
            }
            if (this.localVariableTypeTable != null) {
                v5 += 8 + this.localVariableTypeTable.length;
                ++v6;
            }
            if (this.lastVisibleCodeTypeAnnotation != null) {
                v5 += this.lastVisibleCodeTypeAnnotation.computeAnnotationSize("RuntimeVisibleTypeAnnotations");
                ++v6;
            }
            if (this.lastInvisibleCodeTypeAnnotation != null) {
                v5 += this.lastInvisibleCodeTypeAnnotation.computeAnnotationSize("RuntimeInvisibleTypeAnnotations");
                ++v6;
            }
            if (this.firstAttribute != null) {
                v5 += this.firstAttribute.computeSize(this.symbolTable, this.code.data, this.code.length, this.maxStack, this.maxLocals);
                v6 += this.firstAttribute.getCount();
            }
            param1.putShort(this.symbolTable.addUtf8Constant("Code")).putInt(v5).putShort(this.maxStack).putShort(this.maxLocals).putInt(this.code.length).putByteArray(this.code.data, 0, this.code.length);
            TryCatchBlock.writeTo(this.firstTryCatchBlock, param1);
            param1.putShort(v6);
            if (this.stackMapTable != null) {
                int v7 = this.symbolTable.getMajorVersion() >= 50 ? 1 : 0;
                param1.putShort(this.symbolTable.addUtf8Constant(v7 != 0 ? "StackMapTable" : "StackMap")).putInt(2 + this.stackMapTable.length).putShort(this.frameCount).putByteArray(this.stackMapTable.data, 0, this.stackMapTable.length);
            }
            if (this.lineNumberTable != null) {
                param1.putShort(this.symbolTable.addUtf8Constant("LineNumberTable")).putInt(2 + this.lineNumberTable.length).putShort(this.lineNumberCount).putByteArray(this.lineNumberTable.data, 0, this.lineNumberTable.length);
            }
            if (this.localVariableTable != null) {
                param1.putShort(this.symbolTable.addUtf8Constant("LocalVariableTable")).putInt(2 + this.localVariableTable.length).putShort(this.localVariableCount).putByteArray(this.localVariableTable.data, 0, this.localVariableTable.length);
            }
            if (this.localVariableTypeTable != null) {
                param1.putShort(this.symbolTable.addUtf8Constant("LocalVariableTypeTable")).putInt(2 + this.localVariableTypeTable.length).putShort(this.localVariableTypeCount).putByteArray(this.localVariableTypeTable.data, 0, this.localVariableTypeTable.length);
            }
            if (this.lastVisibleCodeTypeAnnotation != null) {
                this.lastVisibleCodeTypeAnnotation.putAnnotation(this.symbolTable.addUtf8Constant("RuntimeVisibleTypeAnnotations"), param1);
            }
            if (this.lastInvisibleCodeTypeAnnotation != null) {
                this.lastInvisibleCodeTypeAnnotation.putAnnotation(this.symbolTable.addUtf8Constant("RuntimeInvisibleTypeAnnotations"), param1);
            }
            if (this.firstAttribute != null) {
                this.firstAttribute.putAttribute(this.symbolTable, this.code.data, this.code.length, this.maxStack, this.maxLocals, param1);
            }
        }
        if (this.exceptionCount > 0) {
            param1.putShort(this.symbolTable.addUtf8Constant("Exceptions")).putInt(2 + 2 * this.exceptionCount).putShort(this.exceptionCount);
            for (int v8 : this.exceptionTypeIndexes) {
                param1.putShort(v8);
            }
        }
        Attribute.putCommonAttributes(this.symbolTable, this.accessFlags, this.signatureIndex, param1);
        AnnotationWriter.putTypeAnnotations(this.symbolTable, this.lastVisibleAnnotation, this.lastInvisibleAnnotation, this.lastVisibleTypeAnnotation, this.lastInvisibleTypeAnnotation, param1);
        if (this.lastVisibleParameterAnnotation != null) {
            AnnotationWriter.putAnnotations(this.symbolTable.addUtf8Constant("RuntimeVisibleParameterAnnotations"), this.lastVisibleParameterAnnotation, this.visibleAnnotableParameterCount == 0 ? this.lastVisibleParameterAnnotation.length : this.visibleAnnotableParameterCount, param1);
        }
        if (this.lastInvisibleParameterAnnotation != null) {
            AnnotationWriter.putAnnotations(this.symbolTable.addUtf8Constant("RuntimeInvisibleParameterAnnotations"), this.lastInvisibleParameterAnnotation, this.invisibleAnnotableParameterCount == 0 ? this.lastInvisibleParameterAnnotation.length : this.invisibleAnnotableParameterCount, param1);
        }
        if (this.annotationDefault != null) {
            param1.putShort(this.symbolTable.addUtf8Constant("AnnotationDefault")).putInt(this.annotationDefault.length).putByteArray(this.annotationDefault.data, 0, this.annotationDefault.length);
        }
        if (this.methodParameters != null) {
            param1.putShort(this.symbolTable.addUtf8Constant("MethodParameters")).putInt(1 + this.methodParameters.length).putByte(this.methodParameterCount).putByteArray(this.methodParameters.data, 0, this.methodParameters.length);
        }
        if (this.lastAttribute == null) return;
        this.lastAttribute.putAttributes(this.symbolTable, param1);
    }

    public final void acceptAttributes(AttributeSet param1) {
        param1.add(this.lastAttribute);
        param1.add(this.firstAttribute);
    }
}

