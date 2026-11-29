package org.objectweb.asm;

import com.preemptive.dasho.LabelOffsetNode;
import org.objectweb.asm.ByteVector;
import org.objectweb.asm.Frame;
import org.objectweb.asm.MethodVisitor;

public class Label {
    public static final Label EMPTY_LIST = new Label();
    public short flags;
    private short lineNumber;
    private int[] otherLineNumbers;
    public int bytecodeOffset;
    private int[] forwardReferences;
    public short inputStackSize;
    public short outputStackSize;
    public short outputStackMax;
    public short subroutineId;
    public Frame frame;
    public Label nextBasicBlock;
    public LabelOffsetNode subroutineRetSuccessors;
    public Label nextListElement;

    public final Label getCanonicalInstance() {
        return this.frame == null ? this : this.frame.owner;
    }

    public final void addLineNumber(int param1) {
        int v2;
        if ((this.flags & 0x80) == 0) {
            this.flags = (short)(this.flags | 0x80);
            this.lineNumber = (short)param1;
            return;
        }
        if (this.otherLineNumbers == null) {
            this.otherLineNumbers = new int[4];
        }
        if ((v2 = (this.otherLineNumbers[0] = this.otherLineNumbers[0] + 1)) >= this.otherLineNumbers.length) {
            int[] v3 = new int[this.otherLineNumbers.length + 4];
            System.arraycopy(this.otherLineNumbers, 0, v3, 0, this.otherLineNumbers.length);
            this.otherLineNumbers = v3;
        }
        this.otherLineNumbers[v2] = param1;
    }

    public final void accept(MethodVisitor param1, boolean param2) {
        param1.visitLabel(this);
        if (!param2 || (this.flags & 0x80) == 0) return;
        param1.visitLineNumber(this.lineNumber & 0xFFFF, this);
        if (this.otherLineNumbers == null) return;
        int v3 = 1;
        while (v3 <= this.otherLineNumbers[0]) {
            param1.visitLineNumber(this.otherLineNumbers[v3], this);
            ++v3;
        }
        return;
    }

    public final void put(ByteVector param1, int param2, boolean param3) {
        if ((this.flags & 4) == 0) {
            if (param3) {
                this.addForwardReference(param2, 0x20000000, param1.length);
                param1.putInt(-1);
                return;
            } else {
                this.addForwardReference(param2, 0x10000000, param1.length);
                param1.putShort(-1);
            }
            return;
        }
        if (param3) {
            param1.putInt(this.bytecodeOffset - param2);
            return;
        }
        param1.putShort(this.bytecodeOffset - param2);
    }

    public final void put(ByteVector param1) {
        if ((this.flags & 4) == 0) {
            this.addForwardReference(0, 0x30000000, param1.length);
        }
        param1.putShort(this.bytecodeOffset);
    }

    private final void addForwardReference(int param1, int param2, int param3) {
        int v4;
        if (this.forwardReferences == null) {
            this.forwardReferences = new int[6];
        }
        if ((v4 = this.forwardReferences[0]) + 2 >= this.forwardReferences.length) {
            int[] v5 = new int[this.forwardReferences.length + 6];
            System.arraycopy(this.forwardReferences, 0, v5, 0, this.forwardReferences.length);
            this.forwardReferences = v5;
        }
        this.forwardReferences[++v4] = param1;
        this.forwardReferences[++v4] = param2 | param3;
        this.forwardReferences[0] = v4;
    }

   public final boolean resolve(byte[] param1, ByteVector param2, int param3) {
      this.flags = (short)(this.flags | 4);
      this.bytecodeOffset = param3;
      if (this.forwardReferences == null) {
         return false;
      } else {
         boolean v4 = false;

         for (int v5 = this.forwardReferences[0]; v5 > 0; v5 += -2) {
            int v6 = this.forwardReferences[v5 - 1];
            int v7 = this.forwardReferences[v5];
            int v8 = param3 - v6;
            int v9 = v7 & 268435455;
            if ((v7 & -268435456) == 268435456) {
               if (v8 < -32768 || v8 > 32767) {
                  int v10 = param1[v6] & 255;
                  if (v10 < 198) {
                     param1[v6] = (byte)(v10 + 49);
                  } else {
                     param1[v6] = (byte)(v10 + 20);
                  }

                  v4 = true;
               }

               param1[v9++] = (byte)(v8 >>> 8);
               param1[v9] = (byte)v8;
            } else if ((v7 & -268435456) == 536870912) {
               param1[v9++] = (byte)(v8 >>> 24);
               param1[v9++] = (byte)(v8 >>> 16);
               param1[v9++] = (byte)(v8 >>> 8);
               param1[v9] = (byte)v8;
            } else {
               param2.data[v9++] = (byte)(param3 >>> 8);
               param2.data[v9] = (byte)param3;
            }
         }

         return v4;
      }
   }

    public final void markSubroutine(short param1) {
        Label v2 = this;
        v2.nextListElement = EMPTY_LIST;
        while (v2 != EMPTY_LIST) {
            Label v3 = v2;
            v2 = v2.nextListElement;
            v3.nextListElement = null;
            if (v3.subroutineId != 0) continue;
            v3.subroutineId = param1;
            v2 = v3.pushSuccessors(v2);
        }
        return;
    }

    public final void addSubroutineRetSuccessors(Label param1) {
        Label v2 = EMPTY_LIST;
        Label v3 = this;
        v3.nextListElement = EMPTY_LIST;
        while (true) {
            Label v4;
            if (v3 == EMPTY_LIST) {
                while (v2 != EMPTY_LIST) {
                    v4 = v2.nextListElement;
                    v2.nextListElement = null;
                    v2 = v4;
                }
                return;
            }
            v4 = v3;
            v3 = v4.nextListElement;
            v4.nextListElement = v2;
            v2 = v4;
            if ((v4.flags & 0x40) != 0 && v4.subroutineId != param1.subroutineId) {
                v4.subroutineRetSuccessors = new LabelOffsetNode(v4.outputStackSize, param1.subroutineRetSuccessors.label, v4.subroutineRetSuccessors);
            }
            v3 = v4.pushSuccessors(v3);
        }
    }

    private final Label pushSuccessors(Label param1) {
        Label v2 = param1;
        LabelOffsetNode v3 = this.subroutineRetSuccessors;
        while (v3 != null) {
            boolean v4 = (this.flags & 0x10) != 0 && v3 == this.subroutineRetSuccessors.next;
            if (!v4 && v3.label.nextListElement == null) {
                v3.label.nextListElement = v2;
                v2 = v3.label;
            }
            v3 = v3.next;
        }
        return v2;
    }

    public String toString() {
        return Label.stringConcat$0(System.identityHashCode(this));
    }

    private static /* synthetic */ String stringConcat$0(int param0) {
        return "L" + param0;
    }
}

