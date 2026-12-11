package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.android.dex.DoubleConstant;

import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.bytecode.constantpool.DoubleConstant2;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.CPENotFoundException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class ConstantPool {
    private final CompactMap entriesByIndex = new CompactMap(false);
    private ConstantPoolItem[] entries;
    private int size;

    public int size() {
        return this.size;
    }

    public int getCount() {
        return this.entriesByIndex.size();
    }

    public List<Object> getEntries() {
        return this.entriesByIndex.valuesList();
    }

    public void addEntry(ConstantPoolItem param1) {
        this.entriesByIndex.getAt(param1, param1.getIndex());
    }

    // NOTE(deobf): a decrypter helper class adopts method models from the generated StringCipher
    // class. Those instructions address constants by the source pool's slot numbers, so the target
    // pool has to expose the same slots. Unused constants are legal in a class file.
    public void absorb(ConstantPool param0) {
        if (param0 == null || param0 == this) {
            return;
        }
        ConstantPoolItem[] v1 = param0.toArray();
        if (v1 == null) {
            return;
        }
        if (this.entries == null || this.entries.length < v1.length) {
            ConstantPoolItem[] v2 = new ConstantPoolItem[v1.length];
            if (this.entries != null) {
                System.arraycopy(this.entries, 0, v2, 0, this.entries.length);
            }
            this.entries = v2;
        }
        for (int v3 = 1; v3 < v1.length; ++v3) {
            if (v1[v3] != null && this.entries[v3] == null) {
                this.entries[v3] = v1[v3];
            }
        }
        if (this.size < v1.length) {
            this.size = v1.length;
        }
    }

    public ConstantPoolItem findEntry(ConstantPoolItem param1) {
        // NOTE(deobf): original is a plain map lookup that returns null when absent
        // (bytecode: this.s.c(param1) with catch -> aconst_null).
        try {
            return (ConstantPoolItem)this.entriesByIndex.get(param1);
        }
        catch (RuntimeException v2) {
            return null;
        }
    }

    // NOTE(deobf): setIndex merges the collected constants - the slot array already carries the
    // layout the rewritten method bodies were stamped against, so it must stay in place. Every
    // constant that writeTo() collected but that is still missing from the array (attribute name
    // Utf8s such as "Code", "<init>" or the descriptor strings of synthesized methods) is appended
    // after it, which gives it a real slot instead of the stale number cached by another pool.
    public void setIndex(CompactMap param1) {
        this.entriesByIndex.clear();
        this.entriesByIndex.addAll(param1);
        if (param1 == null) {
            return;
        }
        Object[] v1 = param1.toArray();
        for (int v2 = 0; v2 < v1.length; ++v2) {
            if (!(v1[v2] instanceof ConstantPoolItem)) continue;
            ConstantPoolItem v3 = (ConstantPoolItem)v1[v2];
            if (this.indexOf(v3) > 0) continue;
            ConstantPool.appendConstant(this, v3);
        }
    }

    public ConstantPoolItem getEntry(int param1) {
        List<Object> v2 = this.entriesByIndex.valuesForSlot(param1);
        if (v2.size() < 1) {
            throw new CPENotFoundException("Constant Pool Entry Not Found " + param1);
        }
        if (v2.size() > 1) {
            this.addAllEntries(v2, param1);
        }
        return (ConstantPoolItem)v2.get(0);
    }

    private final void addAllEntries(List<Object> param1, int param2) {
        TaskProgressReporter.reportError(Messages.CONST_POOL_HAS_MULTIPLE_ENTRIES);
        DashoCommandRuntime.logger.printMessage(new UnsupportedFormatException("multiple constant pool entries for requested index " + param2));
        DashoCommandRuntime.logger.println();
        for (Object v4 : param1) {
            DashoCommandRuntime.logger.println(v4);
        }
    }

   public void readPool(DataInput param1) throws IOException {
      int v2 = param1.readUnsignedShort();
      this.size = v2;
      ArrayList<ConstantPoolItem> v3 = new ArrayList<ConstantPoolItem>();
      int v4 = 1;

      while (v4 < v2) {
         var v5 = ConstantPoolItem.read(param1);
         v5.setIndex(v4);
         v3.add(v5);
         v4 += !(v5 instanceof LongConstant) && !(v5 instanceof DoubleConstant2) ? 1 : 2;
      }

      // NOTE(deobf): remember the slot of every entry as read. removeEntry() canonicalizes the
      // entries through the shared ConstantPoolItem cache, so two equal constants collapse into
      // one instance whose index is re-stamped to the *last* slot. Reading getIndex() afterwards
      // therefore left the earlier slot of a duplicate empty, and the hole desynchronised every
      // following slot when ClassReader walked the constant pool of the written class.
      java.util.IdentityHashMap<ConstantPoolItem, Integer> v10 = new java.util.IdentityHashMap<ConstantPoolItem, Integer>();
      for (ConstantPoolItem v11 : v3) {
         v10.put(v11, Integer.valueOf(v11.getIndex()));
      }

      Collections.sort(v3, new ConstantPool.EntryComparator());

      for (ConstantPoolItem v6 : v3) {
         this.removeEntry(v6);
      }
      // NOTE(deobf): the slot-indexed ConstantPoolItem[] must exist right after reading; the
      // original does this while parsing, LocalVariableRebuilder.sortBlocks indexes it by raw
      // pool slot (DoubleConstant/LongConstant leave a hole, exactly like a real class file).
      ConstantPoolItem[] v7 = new ConstantPoolItem[this.size];
      for (ConstantPoolItem v8 : v3) {
         int v9;
         Integer v12 = v10.get(v8);
         if ((v9 = v12 == null ? v8.getIndex() : v12.intValue()) > 0 && v9 < v7.length) {
            v7[v9] = v8;
         }
      }
      this.entries = v7;
      this.__originalPool = java.util.Arrays.copyOf(v7, v7.length);
   }

    private final void removeEntry(ConstantPoolItem param1) {
        param1.resolve(this);
        int v2 = param1.getIndex();
        param1 = param1.canonicalize();
        param1.setIndex(v2);
        this.addEntry(param1);
    }

    // NOTE(deobf): clear() renumbers the entries 1..n.  Method models that were handed out before
    // that renumbering still carry the OLD slot numbers, so keep the old slot array around.
    public transient ConstantPoolItem[] __preClearEntries;
    // NOTE(deobf): slot layout exactly as read from the class file
    public transient ConstantPoolItem[] __originalPool;

    public void clear() {
        this.__preClearEntries = this.entries;
        Object v4;
        ArrayList v1 = new ArrayList(this.entriesByIndex);
        Collections.sort(v1, new SingleValueComparator());
        int v2 = v1.size();
        Iterator v3 = v1.iterator();
        boolean bl = true;
        block0: while (true) {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            while (v3.hasNext()) {
                v4 = v3.next();
                if (!(v4 instanceof DoubleConstant2) && !(v4 instanceof LongConstant)) continue;
                continue block0;
            }
            break;
        }
        this.entries = new ConstantPoolItem[v2 + 1];
        v2 = 1;
        v3 = v1.iterator();
        while (v3.hasNext()) {
            ConstantPoolItem v5;
            v4 = v3.next();
            this.entries[v2] = v5 = (ConstantPoolItem)v4;
            v5.setIndex(v2++);
            if (!(v5 instanceof LongConstant) && !(v5 instanceof DoubleConstant2)) continue;
            ++v2;
        }
        return;
    }

    // NOTE(deobf): slot map for shared constants. ConstantPoolItem instances live in static
    // caches shared by every class pool, so `getIndex()` may hold a slot number of a *different*
    // pool. While a pool is being written the composite entries (Class/String/NameAndType/member
    // refs/MethodType) must emit the slot of the pool they belong to, therefore every child is
    // looked up in this identity map. Children that never made it into the pool are appended here,
    // which repairs the out-of-range indexes seen on synthesized classes.
    private static java.util.IdentityHashMap<ConstantPoolItem, Integer> WRITING;

    public static int slotOf(ConstantPoolItem param1) {
        if (param1 == null) {
            return 0;
        }
        java.util.IdentityHashMap<ConstantPoolItem, Integer> v1 = ConstantPool.WRITING;
        if (v1 != null) {
            Integer v2 = v1.get(param1);
            if (v2 != null) {
                return v2;
            }
        }
        return param1.getIndex();
    }

    private void completePool() {
        boolean v1 = true;
        while (v1) {
            v1 = false;
            ConstantPoolItem[] v2 = this.entries;
            if (v2 == null) {
                return;
            }
            java.util.IdentityHashMap<ConstantPoolItem, Integer> v3 = new java.util.IdentityHashMap<ConstantPoolItem, Integer>();
            for (int v4 = 1; v4 < v2.length; ++v4) {
                if (v2[v4] != null) {
                    v3.put(v2[v4], Integer.valueOf(v4));
                }
            }
            for (int v4 = 1; v4 < v2.length; ++v4) {
                ConstantPoolItem v5 = v2[v4];
                if (v5 == null) continue;
                java.util.List<ConstantPoolItem> v6 = ConstantPool.childrenOf(v5);
                for (int v7 = 0; v7 < v6.size(); ++v7) {
                    ConstantPoolItem v8 = v6.get(v7);
                    if (v8 == null || v3.containsKey(v8)) continue;
                    ConstantPool.appendConstant(this, v8);
                    v1 = true;
                }
                if (v1) break;
            }
        }
    }

    static java.util.List<ConstantPoolItem> childrenOf(ConstantPoolItem param0) {
        java.util.ArrayList<ConstantPoolItem> v1 = new java.util.ArrayList<ConstantPoolItem>();
        try {
            if (param0 instanceof ClassConstant2) {
                v1.add(((ClassConstant2)param0).getUtf8Constant());
            } else if (param0 instanceof StringConstant) {
                v1.add(((StringConstant)param0).getUtf8());
            } else if (param0 instanceof NameAndTypeConstant) {
                v1.add(((NameAndTypeConstant)param0).getDescriptorRef());
                v1.add(((NameAndTypeConstant)param0).getDescriptor());
            } else if (param0 instanceof RefConstant) {
                v1.add(((RefConstant)param0).getClassReference());
                v1.add(((RefConstant)param0).getNameAndType());
            } else if (param0 instanceof MethodTypeConstant) {
                v1.add(((MethodTypeConstant)param0).getDescriptorReference());
            } else if (param0 instanceof MemberRefItem) {
                v1.add(((MemberRefItem)param0).getReference());
            }
        }
        catch (RuntimeException v2) {
            // a half resolved entry must not abort the write
        }
        return v1;
    }

    public void writePool(DataOutput param1) throws IOException {
        this.completePool();
        ConstantPool.SERIALIZING = true;
        ConstantPoolItem[] v2 = this.entries;
        int v3 = v2.length;
        // NOTE(deobf): re-stamp pool slots. ConstantPoolItem instances (Utf8 / Class / NameAndType /
        // member refs) are interned in static caches and therefore shared between the class pools of
        // different classes. Their cached `index` may still hold the slot number of another pool
        // (the official build compacts every pool right before it is written, which hides this).
        // Re-stamping here makes each reference emit the slot number of *this* pool.
        java.util.IdentityHashMap<ConstantPoolItem, Integer> v6 = new java.util.IdentityHashMap<ConstantPoolItem, Integer>();
        for (int v5 = 1; v5 < v3; ++v5) {
            if (v2[v5] != null) {
                v2[v5].setIndex(v5);
                v6.put(v2[v5], Integer.valueOf(v5));
            }
        }
        ConstantPool.WRITING = v6;
        try {
            param1.writeShort(v3);
            int v4 = 1;
            while (v4 < v3) {
                if (v2[v4] != null) {
                    v2[v4].write(param1);
                }
                ++v4;
            }
        }
        finally {
            ConstantPool.WRITING = null;
            ConstantPool.SERIALIZING = false;
        }
        return;
    }

    // NOTE(deobf): appendConstant - an instruction can reference a constant that never made it
    // into this class pool (a method model adopted from a template class keeps source-pool
    // entries).  Appending it here gives it a real slot instead of leaving index -1 (0xFFFF).
    // NOTE(deobf): adoptSlots
    // Adopted template methods keep the code bytes they were authored with, so their
    // operand indexes only make sense against the slot layout those bytes came from.
    // Start from that layout (holes and all) and append whatever the collectors added.
    public void adoptSlots(ConstantPoolItem[] param1, CompactMap param2) {
        if (param1 == null) {
            return;
        }
        ConstantPoolItem[] v3 = new ConstantPoolItem[param1.length];
        System.arraycopy(param1, 0, v3, 0, param1.length);
        java.util.IdentityHashMap<ConstantPoolItem, Boolean> v4 = new java.util.IdentityHashMap<ConstantPoolItem, Boolean>();
        for (int v5 = 1; v5 < v3.length; ++v5) {
            if (v3[v5] != null) {
                v4.put(v3[v5], Boolean.TRUE);
            }
        }
        this.entries = v3;
        this.size = v3.length;
        this.entriesByIndex.clear();
        for (int v6 = 1; v6 < v3.length; ++v6) {
            if (v3[v6] != null) {
                v3[v6].setIndex(v6);
                this.addEntry(v3[v6]);
            }
        }
        Object[] v7 = param2 == null ? null : param2.toArray();
        for (int v8 = 0; v7 != null && v8 < v7.length; ++v8) {
            ConstantPoolItem v9 = (ConstantPoolItem)v7[v8];
            if (v9 == null || v4.containsKey(v9)) {
                continue;
            }
            int v10 = this.indexOf(v9);
            if (v10 > 0) {
                v4.put(v9, Boolean.TRUE);
                continue;
            }
            this.appendAtEnd(v9);
            v4.put(v9, Boolean.TRUE);
        }
    }

    // NOTE(deobf): restoreOriginalPool
    // Adopted template methods keep the code bytes they were authored with, so their
    // operand indexes only make sense against the pool those bytes came from.  Calling
    // clear() renumbers every entry and silently invalidates them.  Keep the original
    // slot layout and only append the constants that were collected afterwards.
    public void restoreOriginalPool() {
        ConstantPoolItem[] v1 = this.__originalPool;
        if (v1 == null) {
            v1 = this.__preClearEntries;
        }
        if (v1 == null) {
            return;
        }
        java.util.IdentityHashMap<ConstantPoolItem, Boolean> v2 = new java.util.IdentityHashMap<ConstantPoolItem, Boolean>();
        for (int v3 = 1; v3 < v1.length; ++v3) {
            if (v1[v3] != null) {
                v2.put(v1[v3], Boolean.TRUE);
            }
        }
        ConstantPoolItem[] v4 = this.entries;
        for (int v5 = 1; v4 != null && v5 < v4.length; ++v5) {
            ConstantPoolItem v6 = v4[v5];
            if (v6 == null || v2.containsKey(v6)) {
                continue;
            }
            this.appendAtEnd(v6);
        }
        ConstantPoolItem[] v8 = new ConstantPoolItem[v1.length];
        System.arraycopy(v1, 0, v8, 0, v1.length);
        this.entries = v8;
        this.size = v8.length;
        for (int v7 = 1; v7 < this.entries.length; ++v7) {
            if (this.entries[v7] != null) {
                this.entries[v7].setIndex(v7);
            }
        }
    }

    private int appendAtEnd(ConstantPoolItem param1) {
        ConstantPoolItem[] v2 = this.entries;
        if (v2 == null) {
            v2 = new ConstantPoolItem[]{null};
        }
        int v3 = v2.length;
        ConstantPoolItem[] v4 = new ConstantPoolItem[v3 + ((param1 instanceof LongConstant || param1 instanceof DoubleConstant2) ? 2 : 1)];
        System.arraycopy(v2, 0, v4, 0, v3);
        v4[v3] = param1;
        param1.setIndex(v3);
        this.entries = v4;
        this.size = v4.length;
        this.addEntry(param1);
        return v3;
    }

    // NOTE(deobf): the pool that is currently being serialised
    public static ConstantPool CURRENT;
    // NOTE(deobf): true while the pool streams its own entries
    public static boolean SERIALIZING;

    public static int appendConstant(ConstantPool param0, ConstantPoolItem param1) {
        if (param0 == null || param1 == null) {
            return -1;
        }
        ConstantPoolItem[] v2 = param0.entries;
        if (v2 == null) {
            v2 = new ConstantPoolItem[]{null};
        }
        int v3 = v2.length;
        ConstantPoolItem[] v4 = new ConstantPoolItem[v3 + ((param1 instanceof LongConstant || param1 instanceof DoubleConstant2) ? 2 : 1)];
        System.arraycopy(v2, 0, v4, 0, v3);
        v4[v3] = param1;
        param1.setIndex(v3);
        param0.entries = v4;
        param0.size = v4.length;
        param0.addEntry(param1);
        return v3;
    }

    // NOTE(deobf): indexOf - the authoritative slot of a constant inside *this* pool.
    // ConstantPoolItem instances are shared through the canonical cache, so getIndex()
    // may hold a slot stamped by a different class pool; scanning the slot array is exact.
    public int indexOf(ConstantPoolItem param1) {
        if (param1 == null || this.entries == null) {
            return -1;
        }
        for (int v2 = 1; v2 < this.entries.length; ++v2) {
            if (this.entries[v2] == param1) {
                return v2;
            }
        }
        for (int v2 = 1; v2 < this.entries.length; ++v2) {
            ConstantPoolItem v3 = this.entries[v2];
            if (v3 != null && v3 != param1 && v3.equals(param1)) {
                return v2;
            }
        }
        return -1;
    }

    public ConstantPoolItem[] toArray() {
        return this.entries;
    }

    private static class EntryComparator
    implements Comparator<ConstantPoolItem> {
        private EntryComparator() {
        }

        @Override
        public int compare(ConstantPoolItem param1, ConstantPoolItem param2) {
            return EntryComparator.hashEntry(param1) - EntryComparator.hashEntry(param2);
        }

        private static int hashEntry(ConstantPoolItem param0) {
            int v1 = param0.getTag();
            if (v1 == 12) {
                v1 = 8;
            }
            return v1;
        }

    }

    private static class SingleValueComparator
    implements Comparator<Object> {
        private SingleValueComparator() {
        }

        @Override
        public int compare(Object param1, Object param2) {
            return SingleValueComparator.compareValue(param1) - SingleValueComparator.compareValue(param2);
        }

        private static int compareValue(Object param0) {
            if (!(param0 instanceof ConstantPoolItem)) return 8;
            switch (((ConstantPoolItem)param0).getTag()) {
                case 8: {
                    return 0;
                }
                case 10:
                case 11: {
                    return 5;
                }
                case 12: {
                    return 4;
                }
                case 1: {
                    return 7;
                }
                case 9: {
                    return 6;
                }
                case 5:
                case 6: {
                    return 2;
                }
                case 3:
                case 4: {
                    return 1;
                }
                default: {
                    return 8;
                }
                case 7:
            }
            return 3;
        }

    }
}
