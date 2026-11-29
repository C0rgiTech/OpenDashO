package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.bytecode.model.AsmType;
import com.preemptive.dasho.bytecode.model.WildcardTypeReference;
import java.util.ArrayList;
import java.util.Iterator;

public final class OperandStack {
    private final ArrayList<AsmType> items = new ArrayList();
    private int top = 0;
    private int maxSize = 0;

    public OperandStack copy() {
        OperandStack v1 = new OperandStack();
        int v2 = 0;
        while (v2 < this.items.size()) {
            AsmType v3 = this.items.get(v2);
            AsmType v4 = null;
            for (int v5 = 0; v4 == null && v5 < v2; ++v5) {
                if (v3 == this.items.get(v5)) {
                    v4 = v1.items.get(v5);
                }
            }
            if (v4 == null) {
                v4 = v3.copy();
            }
            v1.items.add(v4);
            ++v2;
        }
        v1.top = this.top;
        v1.maxSize = this.maxSize;
        return v1;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder().append('{');
        for (int v2 = 0; v2 < this.items.size(); ++v2) {
            if (v2 > 0) {
                v1.append(", ");
            }
            v1.append(this.items.get(v2).toString());
        }
        return v1.append('}').toString();
    }

   public String describe() {
      var v1 = new StringBuilder();

      for (int v2 = 0; v2 < this.items.size(); v2++) {
         var v3 = this.items.get(v2);
         char v4 = v3.getTypeChar();
         if (v4 != 'L' && v4 != '[') {
            v1.append(v4);
         } else {
            v1.append(v3.toString());
         }
      }

      return v1.toString();
   }

    public int size() {
        return this.maxSize;
    }

    public int getMaxSize() {
        return this.top;
    }

    public AsmType push(AsmType param1) {
        if (param1 == null) {
            throw new IllegalArgumentException();
        }
        this.removeAt(param1);
        return param1;
    }

    public boolean isEmpty() {
        AsmType v2;
        Iterator<AsmType> v1 = this.items.iterator();
        do {
            if (v1.hasNext()) continue;
            return false;
        } while (!((v2 = v1.next()) instanceof WildcardTypeReference) || ((WildcardTypeReference)v2).isConcrete());
        return true;
    }

    public AsmType peek() {
        return this.popAt(1);
    }

    public AsmType popAt(int param1) {
        assert (param1 > 0);
        ArrayList<AsmType> arrayList = this.items;
        return arrayList.get(arrayList.size() - param1);
    }

    public AsmType pop() {
        return this.getAt(this.items.size() - 1);
    }

    public AsmType popSecond() {
        AsmType v1 = this.getAt(this.items.size() - 1);
        if (v1.getSortCode() != 1) {
            throw new RuntimeException(); // no message in bytecode
        }
        return v1;
    }

    public AsmType peekSecond() {
        AsmType v1 = this.getAt(this.items.size() - 1);
        if (v1.getSortCode() == 1 && (v1 = this.getAt(this.items.size() - 1)).getSortCode() != 1) {
            throw new RuntimeException(); // no message in bytecode
        }
        return v1;
    }

    public void clear() {
        AsmType v1 = this.popAt(1);
        if (v1.getSortCode() != 1) {
            throw new RuntimeException(); // no message in bytecode
        }
        this.push(v1);
    }

    public void swap() {
        AsmType v2;
        AsmType v1 = this.popAt(1);
        if (v1.getSortCode() != 2) {
            v2 = this.popAt(2);
            if (v2.getSortCode() != 1) {
                throw new RuntimeException(); // no message in bytecode
            }
        } else {
            this.push(v1);
            return;
        }
        this.push(v2);
        this.push(v1);
    }

    public void duplicate() {
        AsmType v1 = this.popAt(1);
        if (v1.getSortCode() != 1 || this.popAt(2).getSortCode() != 1) {
            throw new RuntimeException(); // no message in bytecode
        }
        this.insertAt(this.items.size() - 2, v1);
    }

    public void duplicateTwo() {
        AsmType v1 = this.popAt(1);
        if (v1.getSortCode() != 1) {
            throw new RuntimeException(); // no message in bytecode
        }
        if (this.popAt(2).getSortCode() != 1) {
            this.insertAt(this.items.size() - 2, v1);
            return;
        }
        if (this.popAt(3).getSortCode() == 1) {
            this.insertAt(this.items.size() - 3, v1);
            return;
        }
        throw new RuntimeException(); // no message in bytecode
    }

    public void popTwo() {
        AsmType v1 = this.popAt(1);
        AsmType v2 = this.popAt(2);
        if (v1.getSortCode() != 1) {
            if (v2.getSortCode() != 1) {
                throw new RuntimeException(); // no message in bytecode
            }
        } else {
            if (v2.getSortCode() != 1 || this.popAt(3).getSortCode() != 1) {
                throw new RuntimeException(); // no message in bytecode
            }
            this.insertAt(this.items.size() - 3, v2);
            this.insertAt(this.items.size() - 3, v1);
            return;
        }
        this.insertAt(this.items.size() - 2, v1);
    }

    public void popAll() {
        block3: {
            block4: {
                AsmType v1;
                block5: {
                    block1: {
                        block6: {
                            AsmType v2;
                            block2: {
                                block0: {
                                    v1 = this.popAt(1);
                                    v2 = this.popAt(2);
                                    if (v1.getSortCode() != 1) break block0;
                                    if (v2.getSortCode() != 1) break block1;
                                    AsmType v3 = this.popAt(3);
                                    if (v3.getSortCode() != 1) break block2;
                                    if (this.popAt(4).getSortCode() != 1) break block3;
                                    this.insertAt(this.items.size() - 4, v2);
                                    this.insertAt(this.items.size() - 4, v1);
                                    break block4;
                                }
                                if (v2.getSortCode() != 1) break block5;
                                AsmType v3 = this.popAt(3);
                                if (v3.getSortCode() != 1) break block6;
                                this.insertAt(this.items.size() - 3, v1);
                                break block4;
                            }
                            this.insertAt(this.items.size() - 3, v2);
                            this.insertAt(this.items.size() - 3, v1);
                            break block4;
                        }
                        throw new RuntimeException(); // no message in bytecode
                    }
                    throw new RuntimeException(); // no message in bytecode
                }
                this.insertAt(this.items.size() - 2, v1);
            }
            return;
        }
        throw new RuntimeException(); // no message in bytecode
    }

    public void normalize() {
        AsmType v1 = this.popAt(1);
        AsmType v2 = this.popAt(2);
        if (v1.getSortCode() != 1 || v2.getSortCode() != 1) {
            throw new RuntimeException(); // no message in bytecode
        }
        int v3 = this.items.size();
        this.items.set(v3 += -1, v2);
        this.items.set(v3 += -1, v1);
    }

    public void pushAll(AsmType[] param1) {
        int v2 = param1.length - 1;
        while (v2 >= 0) {
            this.pushFrame(param1[v2]);
            v2 += -1;
        }
        return;
    }

    public AsmType pushFrame(AsmType param1) {
        AsmType asmType;
        if (param1.getSortCode() == 1) {
            asmType = this.popSecond();
            return asmType;
        }
        asmType = this.peekSecond();
        return asmType;
    }

    private final void insertAt(int param1, AsmType param2) {
        this.items.add(param1, param2);
        int v3 = param2.getSortCode();
        assert (v3 != 0) : param2.toString();
        this.top += v3;
        this.maxSize = Math.max(this.maxSize, this.top);
    }

    private final void removeAt(AsmType param1) {
        this.items.add(param1);
        int v2 = param1.getSortCode();
        assert (v2 != 0) : param1.toString();
        this.top += v2;
        this.maxSize = Math.max(this.maxSize, this.top);
    }

    private final AsmType getAt(int param1) {
        AsmType v2 = this.items.remove(param1);
        int v3 = v2.getSortCode();
        assert (v3 != 0) : v2.toString();
        this.top -= v3;
        return v2;
    }
}
