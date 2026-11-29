package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.NonNull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ParsedMethodDescriptor {
    private static final Map<Character, ReturnTypeKind> TYPE_MAP;
    private final String className;
    private final String methodName;
    private final String parameterDescriptor;
    private final boolean[] parameterMask;
    private final ReturnTypeKind returnType;
    private boolean processed;

    public ParsedMethodDescriptor(ClassInfo param1, BytecodeMethodModel param2, String param3) {
        this(param1.getInternalName(), param2.getOriginalName(), param2.getDescriptor().getValue(), param3);
    }

   public ParsedMethodDescriptor(@NonNull String param1, @NonNull String param2, @NonNull String param3, @NonNull String param4) {
      this.className = param1;
      this.methodName = param2;
      this.parameterDescriptor = param4;
      var v5 = new ArrayList();
      ReturnTypeKind v6 = null;
      boolean v7 = false;

      for (int v8 = 1; v8 < param3.length(); v8++) {
         int v9 = param3.charAt(v8);
         switch (v9) {
            case ')':
               if (++v8 < param3.length()) {
                  v9 = param3.charAt(v8);
                  v6 = TYPE_MAP.get(v9);
               }

               v8 = param3.length();
               break;
            case 'B':
            case 'C':
            case 'F':
            case 'I':
            case 'S':
            case 'Z':
               v5.add(false);
               v7 = false;
               break;
            case 'D':
            case 'J':
               v5.add(!v7);
               v7 = false;
               break;
            case 'L':
               v5.add(false);
               v8 = param3.indexOf(59, v8);
               v7 = false;
               break;
            case '[':
               v7 = true;
               break;
            default:
               throw new IllegalArgumentException("Unexpected FieldType in method descriptor '" + v9 + "' for " + param1 + "." + param2 + param3);
         }
      }

      if (v6 == null) {
         throw new IllegalArgumentException("Method descriptor has an invalid return type: " + param1 + "." + param2 + param3);
      } else {
         this.returnType = v6;
         this.parameterMask = new boolean[v5.size()];

         for (int var11 = 0; var11 < v5.size(); var11++) {
            this.parameterMask[var11] = (Boolean)v5.get(var11);
         }
      }
   }

    public boolean[] getParameterMask() {
        return this.parameterMask;
    }

    public ReturnTypeKind getReturnType() {
        return this.returnType;
    }

    public void setProcessed(boolean param1) {
        this.processed = param1;
    }

    public boolean isProcessed() {
        return this.processed;
    }

    public String toString() {
        return this.className + "." + this.methodName + "(" + this.parameterDescriptor + ")";
    }

    static {
        HashMap<Character, ReturnTypeKind> v0 = new HashMap<Character, ReturnTypeKind>();
        v0.put(Character.valueOf('V'), ReturnTypeKind.VOID);
        v0.put(Character.valueOf('D'), ReturnTypeKind.DOUBLE);
        v0.put(Character.valueOf('F'), ReturnTypeKind.FLOAT);
        v0.put(Character.valueOf('J'), ReturnTypeKind.LONG);
        v0.put(Character.valueOf('I'), ReturnTypeKind.INT);
        v0.put(Character.valueOf('S'), ReturnTypeKind.INT);
        v0.put(Character.valueOf('C'), ReturnTypeKind.INT);
        v0.put(Character.valueOf('B'), ReturnTypeKind.INT);
        v0.put(Character.valueOf('Z'), ReturnTypeKind.INT);
        v0.put(Character.valueOf('['), ReturnTypeKind.OBJECT);
        v0.put(Character.valueOf('L'), ReturnTypeKind.OBJECT);
        TYPE_MAP = Collections.unmodifiableMap(v0);
    }

    public static enum ReturnTypeKind {
        VOID(0),
        DOUBLE(14),
        FLOAT(11),
        LONG(9),
        INT(3),
        OBJECT(1);

        private final int typeCode;

        private ReturnTypeKind(int param3) {
            this.typeCode = param3;
        }

        public int getTypeCode() {
            return this.typeCode;
        }
    }
}

