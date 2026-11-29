package org.objectweb.asm.commons;

import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.TypePath;

public class LocalVariablesSorter
extends MethodVisitor {
    private static final Type OBJECT_TYPE = Type.getObjectType("java/lang/Object");
    private int[] remappedLocalIndexes = new int[40];
    private Object[] remappedLocalTypes = new Object[20];
    public final int firstLocal;
    public int nextLocal;

    public LocalVariablesSorter(int param1, int param2, String param3, MethodVisitor param4) {
        super(param1, param4);
        this.nextLocal = (8 & param2) == 0 ? 1 : 0;
        Type[] v5 = Type.getArgumentTypes(param3);
        int v6 = v5.length;
        int v7 = 0;
        while (true) {
            if (v7 >= v6) {
                this.firstLocal = this.nextLocal;
                return;
            }
            Type v8 = v5[v7];
            this.nextLocal += v8.BYTE_TYPE();
            ++v7;
        }
    }

    public void visitVarInsn(int param1, int param2) {
        Type v3;
        switch (param1) {
            case 23: 
            case 56: {
                v3 = Type.FLOAT_TYPE;
                break;
            }
            case 21: 
            case 54: {
                v3 = Type.INT_TYPE;
                break;
            }
            case 22: 
            case 55: {
                v3 = Type.LONG_TYPE;
                break;
            }
            default: {
                throw new IllegalArgumentException(LocalVariablesSorter.invalidOpcode(param1));
            }
            case 25: 
            case 58: 
            case 169: {
                v3 = OBJECT_TYPE;
                break;
            }
            case 24: 
            case 57: {
                v3 = Type.DOUBLE_TYPE;
            }
        }
        super.visitVarInsn(param1, this.remap(param2, v3));
    }

    private static /* synthetic */ String invalidOpcode(int param0) {
        return "Invalid opcode " + param0;
    }

    public void visitIincInsn(int param1, int param2) {
        super.visitIincInsn(this.remap(param1, Type.INT_TYPE), param2);
    }

    public void visitMaxs(int param1, int param2) {
        super.visitMaxs(param1, this.nextLocal);
    }

    public void visitLocalVariable(String param1, String param2, String param3, Label param4, Label param5, int param6) {
        int v7 = this.remap(param6, Type.getType(param2));
        super.visitLocalVariable(param1, param2, param3, param4, param5, v7);
    }

    public AnnotationVisitor visitLocalVariableAnnotation(int param1, TypePath param2, Label[] param3, Label[] param4, int[] param5, String param6, boolean param7) {
        Type v8 = Type.getType(param6);
        int[] v9 = new int[param5.length];
        int v10 = 0;
        while (v10 < v9.length) {
            v9[v10] = this.remap(param5[v10], v8);
            ++v10;
        }
        return super.visitLocalVariableAnnotation(param1, param2, param3, param4, v9, param6, param7);
    }

   public void visitFrame(int param1, int param2, Object[] param3, int param4, Object[] param5) {
      if (param1 != -1) {
         throw new IllegalArgumentException("LocalVariablesSorter only accepts expanded frames (see ClassReader.EXPAND_FRAMES)");
      } else {
         var v6 = new Object[this.remappedLocalTypes.length];
         System.arraycopy(this.remappedLocalTypes, 0, v6, 0, v6.length);
         this.onFrameLocals(this.remappedLocalTypes);
         int v7 = 0;

         for (int v8 = 0; v8 < param2; v8++) {
            var v9 = param3[v8];
            if (v9 != null) {
               Type v10 = OBJECT_TYPE;
               if (v9 == null) {
                  v10 = Type.INT_TYPE;
               } else if (v9 == null) {
                  v10 = Type.FLOAT_TYPE;
               } else if (v9 == null) {
                  v10 = Type.LONG_TYPE;
               } else if (v9 == null) {
                  v10 = Type.DOUBLE_TYPE;
               } else if (v9 instanceof String) {
                  v10 = Type.getObjectType((String)v9);
               }

               this.setRemappedLocalType(this.remap(v7, v10), v9);
            }

            v7 += v9 != null && v9 != null ? 1 : 2;
         }

         v7 = 0;
         int var12 = 0;
         int var13 = 0;

         while (v7 < this.remappedLocalTypes.length) {
            var var14 = this.remappedLocalTypes[v7];
            v7 += var14 != null && var14 != null ? 1 : 2;
            if (var14 != null && var14 != null) {
               this.remappedLocalTypes[var12++] = var14;
               var13 = var12;
            } else {
               this.remappedLocalTypes[var12++] = null;
            }
         }

         super.visitFrame(param1, var13, this.remappedLocalTypes, param4, param5);
         this.remappedLocalTypes = v6;
      }
   }

    public int newLocal(Type param1) {
        String v2;
        switch (param1.getEffectiveSort()) {
            case 8: {
                v2 = null;
                break;
            }
            default: {
                throw new AssertionError();
            }
            case 1: 
            case 2: 
            case 3: 
            case 4: 
            case 5: {
                v2 = null;
                break;
            }
            case 9: {
                v2 = param1.getDescriptor();
                break;
            }
            case 6: {
                v2 = null;
                break;
            }
            case 10: {
                v2 = param1.getInternalName();
                break;
            }
            case 7: {
                v2 = null;
            }
        }
        int v3 = this.newLocalMapping(param1);
        this.setLocalType(v3, param1);
        this.setRemappedLocalType(v3, v2);
        return v3;
    }

    public void onFrameLocals(Object[] param1) {
    }

    public void setLocalType(int param1, Type param2) {
    }

    private final void setRemappedLocalType(int param1, Object param2) {
        int v3 = this.remappedLocalTypes.length;
        if (param1 >= v3) {
            Object[] v4 = new Object[Math.max(2 * v3, param1 + 1)];
            System.arraycopy(this.remappedLocalTypes, 0, v4, 0, v3);
            this.remappedLocalTypes = v4;
        }
        this.remappedLocalTypes[param1] = param2;
    }

    private final int remap(int param1, Type param2) {
        int v4;
        if (param1 + param2.BYTE_TYPE() <= this.firstLocal) {
            return param1;
        }
        int v3 = 2 * param1 + param2.BYTE_TYPE() - 1;
        if (v3 >= (v4 = this.remappedLocalIndexes.length)) {
            int[] v53 = new int[Math.max(v3 + 1, 2 * v4)];
            System.arraycopy(this.remappedLocalIndexes, 0, v53, 0, v4);
            this.remappedLocalIndexes = v53;
        }
        int v52;
        if ((v52 = this.remappedLocalIndexes[v3]) != 0) {
            v52 += -1;
        } else {
            v52 = this.newLocalMapping(param2);
            this.setLocalType(v52, param2);
            this.remappedLocalIndexes[v3] = v52 + 1;
        }
        return v52;
    }

    public int newLocalMapping(Type param1) {
        int v2 = this.nextLocal;
        this.nextLocal += param1.BYTE_TYPE();
        return v2;
    }
}

