package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeInstruction;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.CodeBlock;
import com.preemptive.dasho.InstructionBlockList;
import com.preemptive.dasho.MethodDebugInfo;
import com.preemptive.dasho.MethodIdItem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class MethodNodeList
extends CodeBlock
implements List<CodeBlock> {
    private final ArrayList<CodeBlock> entries = new ArrayList();
    private final ArrayList<MethodDebugInfo> owner = new ArrayList();

    public MethodNodeList(MethodNodeList param1) {
        super(param1);
    }

    @Override
    public Iterator<CodeBlock> iterator() {
        return this.entries.iterator();
    }

   @Override
   public void add(int param1, CodeBlock param2) {
      this.entries.add(param1, param2);
   }

    @Override
    public BytecodeInstruction getFirstInstruction() {
        return this.get(0).getFirstInstruction();
    }

    @Override
    public BytecodeInstruction getLastInstruction() {
        return this.get(this.size() - 1).getLastInstruction();
    }

    @Override
    public List<InstructionBlockList> collectBlocks(List<InstructionBlockList> param1) {
        for (CodeBlock v3 : this.entries) {
            param1 = v3.collectBlocks(param1);
        }
        return param1;
    }

    @Override
    public List<MethodIdItem> collectProtectedRanges(List<MethodIdItem> param1) {
        for (CodeBlock codeBlock : this.entries) {
            param1 = codeBlock.collectProtectedRanges(param1);
        }
        Iterator<MethodDebugInfo> v2 = this.owner.iterator();
        while (v2.hasNext()) {
            MethodDebugInfo methodDebugInfo = (MethodDebugInfo)v2.next();
            param1.add(methodDebugInfo.getLineNumbers());
        }
        return param1;
    }

    @Override
    public final void addProtectedRange(MethodDebugInfo param1) {
        this.get(0).addProtectedRange(param1);
    }

    public final void copyRange(ArrayList<BytecodeInstruction> param1, int param2, int param3, ArrayList<MethodDebugInfo> param4) {
      int v8;
      int v5 = param2;
      while (true) {
         MethodDebugInfo v6;
         while (v5 < param3) {
            v6 = this.findMethod(v5, param3, param4);
            if (v6 == null) {
               v5 = this.indexOfRange(param1, v5, param3);
               continue;
            }
            int v7 = v6.getFirstLine();
            v8 = v6.getLastLine();
            this.indexOfRange(param1, v5, v7);
            MethodNodeList v9 = new MethodNodeList(this);
            this.entries.add(v9);
            v9.copyRange(param1, v7, v8, param4);
            v5 = v8;
         }
         break;
      }
        if (this.entries.size() > 0) {
            int v6 = this.getFirstInstruction().offset;
            BytecodeInstruction v7 = this.getLastInstruction();
            v8 = v7.offset + v7.getExpectedOperandCount();
            for (MethodDebugInfo v10 : param4) {
                if (v10.getStartPc() != v6 || v10.getEndPc() != v8) continue;
                this.owner.add(v10);
            }
        }
        this.entries.trimToSize();
    }

    private final MethodDebugInfo findMethod(int param1, int param2, ArrayList<MethodDebugInfo> param3) {
        MethodDebugInfo v4 = null;
        for (MethodDebugInfo v6 : param3) {
            if (!v6.containsOffset(param1, param2) || v4 != null && v6.getFirstLine() >= v4.getFirstLine() && (v6.getFirstLine() != v4.getFirstLine() || v6.getLastLine() <= v4.getLastLine())) continue;
            v4 = v6;
        }
        return v4;
    }

   private final int indexOfRange(ArrayList<BytecodeInstruction> param1, int param2, int param3) {
      InstructionBlockList v4 = null;

      for (int v5 = param2; v5 < param3; v5++) {
         var v6 = (BytecodeInstruction)param1.get(v5);
         if (v4 == null || v6.isJumpTarget) {
            v4 = new InstructionBlockList(this);
            this.entries.add(v4);
            v6.isJumpTarget = true;
         }

         v4.addEntry(v6);
      }

      return param3;
   }

    public void setOwner(BytecodeMethodModel param1) {
        int v2 = 0;
        while (v2 < this.entries.size()) {
            CodeBlock v3 = this.entries.get(v2);
            if (v3 instanceof MethodNodeList) {
                ((MethodNodeList)v3).setOwner(param1);
            } else if (v3 instanceof InstructionBlockList) {
                v2 = ((InstructionBlockList)v3).fillVariables(param1, this, this.entries, v2);
            }
            ++v2;
        }
        return;
    }

    public void insertAt(int param1, CodeBlock param2) {
        this.entries.add(param1, param2);
    }

    @Override
    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    @Override
    public int size() {
        return this.entries.size();
    }

    public int indexOf(CodeBlock param1) {
        return this.entries.indexOf(param1);
    }

    public CodeBlock get(int param1) {
        return this.entries.get(param1);
    }

    public void swapEntries(int param1, int param2) {
        if (param1 != param2) {
            CodeBlock v3 = this.entries.set(param1, this.entries.get(param2));
            this.entries.set(param2, v3);
        }
    }

    public void replaceEntry(CodeBlock param1, CodeBlock param2) {
        int v3 = this.indexOf(param1);
        if (v3 < 0) {
            throw new IndexOutOfBoundsException();
        }
        int v4 = this.indexOf(param2);
        if (v4 < 0) {
            throw new IndexOutOfBoundsException();
        }
        this.swapEntries(v3, v4);
    }

    @Override
    public final int assignOffsets(int param1) {
        int v2 = param1;
        Iterator<CodeBlock> v3 = this.entries.iterator();
        while (v3.hasNext()) {
            CodeBlock v4 = v3.next();
            v2 = v4.assignOffsets(v2);
        }
        return v2;
    }

    @Override
    public boolean containsStack(MethodNodeList param1) {
        for (CodeBlock v3 : this.entries) {
            if (!v3.containsStack(param1)) continue;
            return true;
        }
        return false;
    }

    @Override
    public final void invalidateTargets() {
        Iterator<CodeBlock> v1 = this.entries.iterator();
        while (v1.hasNext()) {
            CodeBlock v2 = v1.next();
            v2.invalidateTargets();
        }
        return;
    }

    @Override
    public final void resetBlocks(List<InstructionBlockList> param1) {
        for (Object v3 : this.owner) {
            ((MethodDebugInfo)v3).collectScopes(this, param1);
        }
        Iterator<CodeBlock> v2 = this.entries.iterator();
        while (v2.hasNext()) {
            Object v3;
            v3 = (CodeBlock)v2.next();
            ((CodeBlock)v3).resetBlocks(param1);
        }
        return;
    }

    public InstructionBlockList insertInstruction(BytecodeInstruction param1) {
        InstructionBlockList v4;
        Iterator<CodeBlock> v2 = this.entries.iterator();
        while (true) {
            CodeBlock v3;
            if (v2.hasNext()) {
                v3 = v2.next();
                if (v3 instanceof InstructionBlockList) {
                    if (v3.getFirstInstruction() != param1) continue;
                    return (InstructionBlockList)v3;
                }
            } else {
                return null;
            }
            if (v3 instanceof MethodNodeList && (v4 = ((MethodNodeList)v3).insertInstruction(param1)) != null) break;
        }
        return v4;
    }

    @Override
    public boolean contains(Object param1) {
        return this.entries.contains(param1);
    }

    @Override
    public Object[] toArray() {
        return this.entries.toArray();
    }

    @Override
    public <T> T[] toArray(T[] param1) {
        return this.entries.toArray(param1);
    }

    public boolean containsEntry(CodeBlock param1) {
        return this.entries.add(param1);
    }

    @Override
    public boolean remove(Object param1) {
        return this.entries.remove(param1);
    }

    @Override
    public boolean containsAll(Collection<?> param1) {
        return this.entries.containsAll(param1);
    }

    @Override
    public boolean addAll(Collection<? extends CodeBlock> param1) {
        return this.entries.addAll(param1);
    }

    @Override
    public boolean addAll(int param1, Collection<? extends CodeBlock> param2) {
        return this.entries.addAll(param1, param2);
    }

    @Override
    public boolean removeAll(Collection<?> param1) {
        return this.entries.removeAll(param1);
    }

    @Override
    public boolean retainAll(Collection<?> param1) {
        return this.entries.retainAll(param1);
    }

    @Override
    public void clear() {
        this.entries.clear();
    }

    public CodeBlock removeAt(int param1, CodeBlock param2) {
        return this.entries.set(param1, param2);
    }

    @Override
    public CodeBlock remove(int param1) {
        return this.entries.remove(param1);
    }

   @Override
   public CodeBlock set(int param1, CodeBlock param2) {
      return this.entries.set(param1, param2);
   }

   @Override
   public boolean add(CodeBlock param1) {
      return this.entries.add(param1);
   }

    @Override
    public int indexOf(Object param1) {
        return this.entries.indexOf(param1);
    }

    @Override
    public int lastIndexOf(Object param1) {
        return this.entries.lastIndexOf(param1);
    }

    @Override
    public ListIterator<CodeBlock> listIterator() {
        return this.entries.listIterator();
    }

    @Override
    public ListIterator<CodeBlock> listIterator(int param1) {
        return this.entries.listIterator(param1);
    }

    @Override
    public List<CodeBlock> subList(int param1, int param2) {
        return this.entries.subList(param1, param2);
    }

    public InstructionBlockList getFirstEntry() {
        return this.getEntryAt(true);
    }

    public InstructionBlockList getLastEntry() {
        return this.getEntryAt(false);
    }

    private final InstructionBlockList getEntryAt(boolean param1) {
        InstructionBlockList v2 = null;
        if (this.entries.size() > 0) {
            CodeBlock v3;
            if (param1) {
                v3 = this.entries.get(0);
            } else {
                ArrayList<CodeBlock> arrayList = this.entries;
                v3 = arrayList.get(arrayList.size() - 1);
            }
            v2 = v3 instanceof MethodNodeList ? ((MethodNodeList)v3).getEntryAt(param1) : (InstructionBlockList)v3;
        }
        return v2;
    }
}

