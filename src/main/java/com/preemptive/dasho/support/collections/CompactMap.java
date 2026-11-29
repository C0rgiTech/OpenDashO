package com.preemptive.dasho.support.collections;

import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class CompactMap
extends AbstractCollection {
    private static int threshold = 2000;
    private int size = 1;
    private final List<Object> values = new ArrayList<Object>();
    private int entryCount;
    private CompactEntry firstEntry;
    private boolean hasNullKey;
    private static Object[] entries = new Object[1000];
    private static int[] entryIndexes = new int[1000];

    public CompactMap(boolean param1) {
        this.hasNullKey = param1;
    }

    @Override
    public Object[] toArray() {
        return this.values.toArray();
    }

    public Object get(Object param1) {
        return this.getAt(param1, param1.hashCode());
    }

    // NOTE(deobf): official a.wb.add(Object) - CFR dropped it because the body is just a call plus
    // an exception handler. ConstantPoolItem.accept() feeds the constant pool through this method;
    // without the override AbstractCollection.add() throws UnsupportedOperationException.
    @Override
    public boolean add(Object param1) {
        try {
            this.getAt(param1, param1.hashCode());
            return true;
        }
        catch (RuntimeException v2) {
            return false;
        }
    }

   public Object getAt(Object param1, int param2) {
      int v3 = 1;
      if (this.firstEntry == null) {
         this.firstEntry = new CompactMap.CompactEntry(param2, param1, this.size);
         this.values.add(param1);
         this.entryCount = 1;
         return param1;
      } else if (this.firstEntry.keyIndex != this.size) {
         this.firstEntry.keyHash = param2;
         this.firstEntry.keyIndex = this.size;
         this.firstEntry.key = param1;
         this.values.add(param1);
         this.entryCount = 1;
         return param1;
      } else {
         var v4 = this.firstEntry;

         while (v4.keyHash != param2 || v4.keyIndex != this.size || !v4.key.equals(param1)) {
            if (v4.keyHash < param2) {
               if (v4.nextEntry == null) {
                  this.values.add(param1);
                  v4.nextEntry = new CompactMap.CompactEntry(param2, param1, this.size);
                  if (this.entryCount < v3) {
                     this.entryCount = v3;
                  }

                  if ((this.values.size() + 1) % threshold == 0 && this.hasNullKey) {
                     this.compact();
                  }

                  return param1;
               }

               v4 = v4.nextEntry;
               v3++;
               if (v4.keyIndex != this.size) {
                  v4.keyHash = param2;
                  v4.keyIndex = this.size;
                  this.values.add(param1);
                  v4.key = param1;
                  if (this.entryCount < v3) {
                     this.entryCount = v3;
                  }

                  return param1;
               }
            } else {
               if (v4.previousEntry == null) {
                  this.values.add(param1);
                  v4.previousEntry = new CompactMap.CompactEntry(param2, param1, this.size);
                  if (v3 > this.entryCount) {
                     this.entryCount = v3;
                  }

                  if ((this.values.size() + 1) % threshold == 0 && this.hasNullKey) {
                     this.compact();
                  }

                  return param1;
               }

               v4 = v4.previousEntry;
               v3++;
               if (v4.keyIndex != this.size) {
                  v4.keyHash = param2;
                  v4.keyIndex = this.size;
                  this.values.add(param1);
                  v4.key = param1;
                  if (this.entryCount < v3) {
                     this.entryCount = v3;
                  }

                  return param1;
               }
            }
         }

         return v4.key;
      }
   }

    private final void compact() {
        if (!this.hasNullKey) {
            return;
        }
        if (!(Math.log(this.values.size()) / 0.6931471805599453 + 90.0 < (double)this.entryCount)) return;
        this.hasNullKey = false;
        this.rehash();
        int n = threshold;
        threshold = n + n;
        this.hasNullKey = true;
    }

   private final List<Object> valuesAt(int param1) {
      var v2 = new ArrayList();
      if (this.firstEntry != null && this.firstEntry.keyIndex == this.size) {
         var v3 = this.firstEntry;

         while (true) {
            if (v3.keyHash == param1 && v3.keyIndex == this.size) {
               v2.add(v3.key);
               v3 = v3.previousEntry;
               if (v3 == null || v3.keyIndex != this.size) {
                  break;
               }
            } else if (v3.keyHash < param1) {
               v3 = v3.nextEntry;
               if (v3 == null || v3.keyIndex != this.size) {
                  break;
               }
            } else if (v3.keyHash > param1) {
               v3 = v3.previousEntry;
               if (v3 == null || v3.keyIndex != this.size) {
                  break;
               }
            }
         }

         return v2;
      } else {
         return v2;
      }
   }

    @Override
    public boolean remove(Object param1) {
        return this.removeEntry(param1) != null;
    }

    public Object removeEntry(Object param1) {
        int v2 = param1.hashCode();
        List<Object> v3 = this.valuesForSlot(v2);
        Object v4 = null;
        boolean v5 = false;
        for (Object v7 : v3) {
            v4 = v7;
            if (!param1.equals(v4)) continue;
            v5 = true;
            break;
        }
        if (!v5) {
            return null;
        }
        return v4;
    }

    public List<Object> valuesForSlot(int param1) {
        return this.valuesAt(param1);
    }

    @Override
    public void clear() {
        ++this.size;
        this.entryCount = 0;
        this.values.clear();
    }

    public List<Object> valuesList() {
        return this.values;
    }

    @Override
    public int size() {
        return this.values.size();
    }

    private final void rehash() {
        int v1 = this.size();
        if (v1 > entries.length) {
            entries = new Object[v1 + 500];
            entryIndexes = new int[v1 + 500];
        }
        this.findEntry(entries, entryIndexes, this.firstEntry, 0);
        this.clear();
        this.resize(0, v1 - 1);
    }

    private final int findEntry(Object[] param1, int[] param2, CompactEntry param3, int param4) {
        int v5 = param4;
        if (param3 != null && param3.keyIndex == this.size) {
            v5 = this.findEntry(param1, param2, param3.previousEntry, v5);
            param1[v5] = param3.key;
            param2[v5] = param3.keyHash;
            ++v5;
            v5 = this.findEntry(param1, param2, param3.nextEntry, v5);
        }
        return v5;
    }

    private final void resize(int param1, int param2) {
        int v3 = param2 - param1;
        if (v3 == 0) {
            this.getAt(entries[param1], entryIndexes[param1]);
            return;
        }
        if (v3 == 1) {
            this.getAt(entries[param1], entryIndexes[param1]);
            this.getAt(entries[param2], entryIndexes[param2]);
            return;
        }
        if (v3 % 2 > 0) {
            ++v3;
        }
        int v4 = v3 / 2 + param1;
        this.getAt(entries[v4], entryIndexes[v4]);
        this.resize(param1, v4 - 1);
        this.resize(v4 + 1, param2);
    }

    @Override
    public Iterator iterator() {
        return new Iterator(){
            private int index = 0;

            @Override
            public boolean hasNext() {
                if (this.index >= CompactMap.this.values.size()) return false;
                return true;
            }

            public Object next() {
                if (this.hasNext()) {
                    return CompactMap.this.values.get(this.index++);
                }
                throw new NoSuchElementException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    private static final class CompactEntry {
        public int keyHash;
        public int keyIndex;
        public Object key;
        public CompactEntry nextEntry;
        public CompactEntry previousEntry;

        public CompactEntry(int param1, Object param2, int param3) {
            this.keyHash = param1;
            this.key = param2;
            this.keyIndex = param3;
        }
    }
}
