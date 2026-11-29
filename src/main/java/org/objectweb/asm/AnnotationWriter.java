package org.objectweb.asm;

import com.preemptive.dasho.OpcodeWriter;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ByteVector;
import org.objectweb.asm.Symbol;
import org.objectweb.asm.SymbolTable;
import org.objectweb.asm.Type;
import org.objectweb.asm.TypePath;

public final class AnnotationWriter
extends AnnotationVisitor {
    private final SymbolTable symbolTable;
    private final boolean namedValues;
    private final ByteVector annotationBytes;
    private final int elementCountOffset;
    private int numElementValues;
    private final AnnotationWriter nextAnnotation;
    private AnnotationWriter prevAnnotation;

    public AnnotationWriter(SymbolTable param1, boolean param2, ByteVector param3, AnnotationWriter param4) {
        super(589824);
        this.symbolTable = param1;
        this.namedValues = param2;
        this.annotationBytes = param3;
        this.elementCountOffset = param3.length == 0 ? -1 : param3.length - 2;
        this.nextAnnotation = param4;
        if (param4 != null) {
            param4.prevAnnotation = this;
        }
    }

    public static AnnotationWriter createAnnotation(SymbolTable param0, String param1, AnnotationWriter param2) {
        ByteVector v3 = new ByteVector();
        v3.putShort(param0.addUtf8Constant(param1)).putShort(0);
        return new AnnotationWriter(param0, true, v3, param2);
    }

    public static AnnotationWriter createTypeAnnotation(SymbolTable param0, int param1, TypePath param2, String param3, AnnotationWriter param4) {
        ByteVector v5 = new ByteVector();
        OpcodeWriter.writeInstruction(param1, v5);
        TypePath.put(param2, v5);
        v5.putShort(param0.addUtf8Constant(param3)).putShort(0);
        return new AnnotationWriter(param0, true, v5, param4);
    }

    public void visit(String param1, Object param2) {
        ++this.numElementValues;
        if (this.namedValues) {
            this.annotationBytes.putShort(this.symbolTable.addUtf8Constant(param1));
        }
        if (param2 instanceof String) {
            this.annotationBytes.putByteShort(115, this.symbolTable.addUtf8Constant((String)param2));
        } else if (param2 instanceof Byte) {
            this.annotationBytes.putByteShort(66, this.symbolTable.addIntegerConstant((int)((Byte)param2).byteValue()).index);
        } else if (param2 instanceof Boolean) {
            int v3 = (Boolean)param2 != false ? 1 : 0;
            this.annotationBytes.putByteShort(90, this.symbolTable.addIntegerConstant((int)v3).index);
        } else if (param2 instanceof Character) {
            this.annotationBytes.putByteShort(67, this.symbolTable.addIntegerConstant((int)((Character)param2).charValue()).index);
        } else if (param2 instanceof Short) {
            this.annotationBytes.putByteShort(83, this.symbolTable.addIntegerConstant((int)((Short)param2).shortValue()).index);
        } else if (param2 instanceof Type) {
            this.annotationBytes.putByteShort(99, this.symbolTable.addUtf8Constant(((Type)param2).getDescriptor()));
        } else if (param2 instanceof byte[]) {
            byte[] v3 = (byte[])param2;
            this.annotationBytes.putByteShort(91, v3.length);
            for (int v4 = 0; v4 < v3.length; ++v4) {
                this.annotationBytes.putByteShort(66, this.symbolTable.addIntegerConstant((int)v3[v4]).index);
            }
        } else if (param2 instanceof boolean[]) {
            boolean[] v3 = (boolean[])param2;
            this.annotationBytes.putByteShort(91, v3.length);
            for (int v4 = 0; v4 < v3.length; ++v4) {
                this.annotationBytes.putByteShort(90, this.symbolTable.addIntegerConstant(v3[v4] ? 1 : 0).index);
            }
        } else if (param2 instanceof short[]) {
            short[] v3 = (short[])param2;
            this.annotationBytes.putByteShort(91, v3.length);
            for (int v4 = 0; v4 < v3.length; ++v4) {
                this.annotationBytes.putByteShort(83, this.symbolTable.addIntegerConstant((int)v3[v4]).index);
            }
        } else if (param2 instanceof char[]) {
            char[] v3 = (char[])param2;
            this.annotationBytes.putByteShort(91, v3.length);
            for (int v4 = 0; v4 < v3.length; ++v4) {
                this.annotationBytes.putByteShort(67, this.symbolTable.addIntegerConstant((int)v3[v4]).index);
            }
        } else if (param2 instanceof int[]) {
            int[] v3 = (int[])param2;
            this.annotationBytes.putByteShort(91, v3.length);
            for (int v4 = 0; v4 < v3.length; ++v4) {
                this.annotationBytes.putByteShort(73, this.symbolTable.addIntegerConstant((int)v3[v4]).index);
            }
        } else if (param2 instanceof long[]) {
            long[] v3 = (long[])param2;
            this.annotationBytes.putByteShort(91, v3.length);
            for (int v4 = 0; v4 < v3.length; ++v4) {
                this.annotationBytes.putByteShort(74, this.symbolTable.addLongConstant((long)v3[v4]).index);
            }
        } else if (param2 instanceof float[]) {
            float[] v3 = (float[])param2;
            this.annotationBytes.putByteShort(91, v3.length);
            for (int v4 = 0; v4 < v3.length; ++v4) {
                this.annotationBytes.putByteShort(70, this.symbolTable.addFloatConstant((float)v3[v4]).index);
            }
        } else if (param2 instanceof double[]) {
            double[] v3 = (double[])param2;
            this.annotationBytes.putByteShort(91, v3.length);
            for (int v4 = 0; v4 < v3.length; ++v4) {
                this.annotationBytes.putByteShort(68, this.symbolTable.addDoubleConstant((double)v3[v4]).index);
            }
        } else {
            Symbol v3 = this.symbolTable.addConstantValue(param2);
            this.annotationBytes.putByteShort(".s.IFJDCS".charAt(v3.tag), v3.index);
        }
    }

    public void visitEnum(String param1, String param2, String param3) {
        ++this.numElementValues;
        if (this.namedValues) {
            this.annotationBytes.putShort(this.symbolTable.addUtf8Constant(param1));
        }
        this.annotationBytes.putByteShort(101, this.symbolTable.addUtf8Constant(param2)).putShort(this.symbolTable.addUtf8Constant(param3));
    }

    public AnnotationVisitor visitAnnotation(String param1, String param2) {
        ++this.numElementValues;
        if (this.namedValues) {
            this.annotationBytes.putShort(this.symbolTable.addUtf8Constant(param1));
        }
        this.annotationBytes.putByteShort(64, this.symbolTable.addUtf8Constant(param2)).putShort(0);
        return new AnnotationWriter(this.symbolTable, true, this.annotationBytes, null);
    }

    public AnnotationVisitor visitArray(String param1) {
        ++this.numElementValues;
        if (this.namedValues) {
            this.annotationBytes.putShort(this.symbolTable.addUtf8Constant(param1));
        }
        this.annotationBytes.putByteShort(91, 0);
        return new AnnotationWriter(this.symbolTable, false, this.annotationBytes, null);
    }

    public void visitEnd() {
        if (this.elementCountOffset != -1) {
            byte[] v1 = this.annotationBytes.data;
            v1[this.elementCountOffset] = (byte)(this.numElementValues >>> 8);
            v1[this.elementCountOffset + 1] = (byte)this.numElementValues;
        }
    }

    public final int computeAnnotationSize(String param1) {
        if (param1 != null) {
            this.symbolTable.addUtf8Constant(param1);
        }
        int v2 = 8;
        AnnotationWriter v3 = this;
        while (v3 != null) {
            v2 += v3.annotationBytes.length;
            v3 = v3.nextAnnotation;
        }
        return v2;
    }

    public static int computeTypeAnnotationsSize(AnnotationWriter param0, AnnotationWriter param1, AnnotationWriter param2, AnnotationWriter param3) {
        int v4 = 0;
        if (param0 != null) {
            v4 += param0.computeAnnotationSize("RuntimeVisibleAnnotations");
        }
        if (param1 != null) {
            v4 += param1.computeAnnotationSize("RuntimeInvisibleAnnotations");
        }
        if (param2 != null) {
            v4 += param2.computeAnnotationSize("RuntimeVisibleTypeAnnotations");
        }
        if (param3 == null) return v4;
        return v4 += param3.computeAnnotationSize("RuntimeInvisibleTypeAnnotations");
    }

    public final void putAnnotation(int param1, ByteVector param2) {
        int v3 = 2;
        int v4 = 0;
        AnnotationWriter v5 = this;
        AnnotationWriter v6 = null;
        while (v5 != null) {
            v5.visitEnd();
            v3 += v5.annotationBytes.length;
            ++v4;
            v6 = v5;
            v5 = v5.nextAnnotation;
        }
        param2.putShort(param1);
        param2.putInt(v3);
        param2.putShort(v4);
        v5 = v6;
        while (v5 != null) {
            param2.putByteArray(v5.annotationBytes.data, 0, v5.annotationBytes.length);
            v5 = v5.prevAnnotation;
        }
        return;
    }

    public static void putTypeAnnotations(SymbolTable param0, AnnotationWriter param1, AnnotationWriter param2, AnnotationWriter param3, AnnotationWriter param4, ByteVector param5) {
        if (param1 != null) {
            param1.putAnnotation(param0.addUtf8Constant("RuntimeVisibleAnnotations"), param5);
        }
        if (param2 != null) {
            param2.putAnnotation(param0.addUtf8Constant("RuntimeInvisibleAnnotations"), param5);
        }
        if (param3 != null) {
            param3.putAnnotation(param0.addUtf8Constant("RuntimeVisibleTypeAnnotations"), param5);
        }
        if (param4 == null) return;
        param4.putAnnotation(param0.addUtf8Constant("RuntimeInvisibleTypeAnnotations"), param5);
    }

   public static int computeAnnotationsSize(String param0, AnnotationWriter[] param1, int param2) {
      int v3 = 7 + 2 * param2;

      for (int v4 = 0; v4 < param2; v4++) {
         var v5 = param1[v4];
         v3 += v5 == null ? 0 : v5.computeAnnotationSize(param0) - 8;
      }

      return v3;
   }

    public static void putAnnotations(int param0, AnnotationWriter[] param1, int param2, ByteVector param3) {
        int v4 = 1 + 2 * param2;
        for (int v5 = 0; v5 < param2; ++v5) {
            AnnotationWriter v6 = param1[v5];
            v4 += v6 == null ? 0 : v6.computeAnnotationSize(null) - 8;
        }
        param3.putShort(param0);
        param3.putInt(v4);
        param3.putByte(param2);
        for (int v5 = 0; v5 < param2; ++v5) {
            AnnotationWriter v7 = null;
            int v8 = 0;
            AnnotationWriter v6 = param1[v5];
            while (v6 != null) {
                v6.visitEnd();
                ++v8;
                v7 = v6;
                v6 = v6.nextAnnotation;
            }
            param3.putShort(v8);
            for (v6 = v7; v6 != null; v6 = v6.prevAnnotation) {
                param3.putByteArray(v6.annotationBytes.data, 0, v6.annotationBytes.length);
            }
        }
    }
}

