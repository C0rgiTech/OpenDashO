package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.support.collections.CacheLineSizer;
import java.util.AbstractList;
import java.util.Collection;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class BlockingQueueAdapter<E>
extends AbstractList<E>
implements BlockingQueue<E> {
    private static final int MAX_CAPACITY = CacheLineSizer.detectCacheLineSize() - 1;
    private static final int DEFAULT_CAPACITY = MAX_CAPACITY + CacheLineSizer.detectCacheLineSize();
    private final int head;
    private final int tail;
    private final int[] count = new int[DEFAULT_CAPACITY + 1];
    private final Lock capacity = new ReentrantLock();
    private final AtomicInteger lock = new AtomicInteger();
    private final Lock notEmpty = new ReentrantLock();
    private final Condition notFull = this.notEmpty.newCondition();
    private Object[] serialVersionUID;

    public BlockingQueueAdapter() {
        this.serialVersionUID = new Object[128];
        this.tail = 64;
        this.head = Integer.MAX_VALUE;
    }

    public BlockingQueueAdapter(int param1, int param2) {
        this.serialVersionUID = new Object[param1];
        this.tail = param2;
        this.head = Integer.MAX_VALUE;
    }

    @Override
    public void clear() {
        this.capacity.lock();
        try {
            this.notEmpty.lock();
            try {
                this.count[BlockingQueueAdapter.MAX_CAPACITY] = 0;
                this.count[BlockingQueueAdapter.DEFAULT_CAPACITY] = 0;
                this.lock.set(0);
                return;
            }
            finally {
                this.notEmpty.unlock();
            }
        }
        finally {
            this.capacity.unlock();
            return;
        }
    }

    @Override
    public int size() {
        return this.lock.get();
    }

    @Override
    public Iterator<E> iterator() {
        return this.listIterator();
    }

    @Override
    public E poll() {
        if (this.lock.get() == 0) {
            return null;
        }
        Object v1 = null;
        this.notEmpty.lock();
        try {
            if (this.lock.get() <= 0) return (E)v1;
            int v2 = this.count[MAX_CAPACITY];
            v1 = this.serialVersionUID[v2];
            this.serialVersionUID[v2] = null;
            this.count[BlockingQueueAdapter.MAX_CAPACITY] = (v2 + 1) % this.serialVersionUID.length;
            if (this.lock.decrementAndGet() <= 0) return (E)v1;
            this.notFull.signal();
            return (E)v1;
        }
        finally {
            this.notEmpty.unlock();
        }
    }

    @Override
    public E peek() {
        if (this.lock.get() == 0) {
            return null;
        }
        Object v1 = null;
        this.notEmpty.lock();
        try {
            if (this.lock.get() <= 0) return (E)v1;
            v1 = this.serialVersionUID[this.count[MAX_CAPACITY]];
            return (E)v1;
        }
        finally {
            this.notEmpty.unlock();
        }
    }

    @Override
    public E remove() {
        E v1 = this.poll();
        if (v1 == null) {
            throw new NoSuchElementException();
        }
        return v1;
    }

    @Override
    public E element() {
        E v1 = this.peek();
        if (v1 == null) {
            throw new NoSuchElementException();
        }
        return v1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public boolean offer(E param1) {
      Objects.requireNonNull(param1);
      this.capacity.lock();

      boolean v2;
      try {
         int v3 = this.lock.get();
         if (v3 >= this.head) {
            boolean var21 = false;
            return false;
         }

         if (v3 == this.serialVersionUID.length) {
            this.notEmpty.lock();

            try {
               if (!this.isEmpty()) {
                  boolean var20 = false;
                  return false;
               }
            } finally {
               this.notEmpty.unlock();
            }
         }

         int v4 = this.count[DEFAULT_CAPACITY];
         this.serialVersionUID[v4] = param1;
         this.count[DEFAULT_CAPACITY] = (v4 + 1) % this.serialVersionUID.length;
         v2 = this.lock.getAndIncrement() == 0;
      } finally {
         this.capacity.unlock();
      }

      if (v2) {
         this.notEmpty.lock();

         try {
            this.notFull.signal();
         } finally {
            this.notEmpty.unlock();
         }
      }

      return true;
   }

    @Override
    public void put(E param1) throws InterruptedException {
        throw new UnsupportedOperationException();
    }

    public boolean offer(E param1, long param2, TimeUnit param4) throws InterruptedException {
        throw new UnsupportedOperationException();
    }

    @Override
    public E take() throws InterruptedException {
        this.notEmpty.lockInterruptibly();
        try {
            try {
                while (this.lock.get() == 0) {
                    this.notFull.await();
                }
            }
            catch (InterruptedException v2) {
                this.notFull.signal();
                throw v2;
            }
            int v2 = this.count[MAX_CAPACITY];
            var v1 = this.serialVersionUID[v2];
            this.serialVersionUID[v2] = null;
            this.count[BlockingQueueAdapter.MAX_CAPACITY] = (v2 + 1) % this.serialVersionUID.length;
            if (this.lock.decrementAndGet() <= 0) return (E)v1;
            this.notFull.signal();
            return (E)v1;
        }
        finally {
            this.notEmpty.unlock();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public E poll(long param1, TimeUnit param3) throws InterruptedException {
        long v4 = param3.toNanos(param1);
        this.notEmpty.lockInterruptibly();
        try {
            while (this.lock.get() == 0) {
                if (v4 <= 0L) {
                    return null;
                }
                try {
                    v4 = this.notFull.awaitNanos(v4);
                }
                catch (InterruptedException v7) {
                    this.notFull.signal();
                    throw v7;
                }
            }
            int v7 = this.count[MAX_CAPACITY];
            E v6 = (E)this.serialVersionUID[v7];
            this.serialVersionUID[v7] = null;
            this.count[BlockingQueueAdapter.MAX_CAPACITY] = (v7 + 1) % this.serialVersionUID.length;
            if (this.lock.decrementAndGet() > 0) {
                this.notFull.signal();
            }
            return v6;
        }
        finally {
            this.notEmpty.unlock();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
    @Override
   public boolean remove(Object param1) {
      this.capacity.lock();

      try {
         this.notEmpty.lock();

         try {
            if (!this.isEmpty()) {
               int var14 = this.count[MAX_CAPACITY];
               int v3 = this.count[DEFAULT_CAPACITY];
               int v4 = this.serialVersionUID.length;
               int v5 = var14;

               while (!Objects.equals(this.serialVersionUID[v5], param1)) {
                  if (++v5 == v4) {
                     v5 = 0;
                  }

                  if (v5 == v3) {
                     return false;
                  }
               }

               this.remove(v5 >= var14 ? v5 - var14 : v4 - var14 + v5);
               return true;
            }

            boolean v2 = false;
         } finally {
            this.notEmpty.unlock();
         }
      } finally {
         this.capacity.unlock();
      }

      return false;
   }

    /*
     * Exception decompiling
     */
    @Override
    public int remainingCapacity() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [0[TRYBLOCK]], but top level block is 6[UNCONDITIONALDOLOOP]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        this.capacity.lock();
        try {
            this.notEmpty.lock();
            try {
                return this.size2() - this.size();
            }
            finally {
                this.notEmpty.unlock();
            }
        }
        finally {
            this.capacity.unlock();
        }
    }

    @Override
    public int drainTo(Collection<? super E> param1) {
        return this.drainTo(param1, Integer.MAX_VALUE);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public int drainTo(Collection<? super E> param1, int param2) {
      int v3 = 0;
      this.capacity.lock();

      try {
         this.notEmpty.lock();

         try {
            int v4 = this.count[MAX_CAPACITY];
            int v5 = this.count[DEFAULT_CAPACITY];
            int v6 = this.serialVersionUID.length;
            int v7 = v4;

            while (v7 != v5 && v3 < param2) {
               v3++;
               param1.add((E)this.serialVersionUID[v7]);
               if (++v7 == v6) {
                  v7 = 0;
               }
            }

            if (v7 == v5) {
               this.count[MAX_CAPACITY] = 0;
               this.count[DEFAULT_CAPACITY] = 0;
               this.lock.set(0);
            } else {
               this.count[MAX_CAPACITY] = v7;
               this.lock.addAndGet(-v3);
            }
         } finally {
            this.notEmpty.unlock();
         }
      } finally {
         this.capacity.unlock();
      }

      return v3;
   }



   public E get(int param1) {
      this.capacity.lock();

      Object v4;
      try {
         this.notEmpty.lock();

         try {
            if (param1 < 0 || param1 >= this.lock.get()) {
               throw new IndexOutOfBoundsException("!(0<" + param1 + "<=" + this.lock + ")");
            }

            int v2 = this.count[MAX_CAPACITY] + param1;
            int v3 = this.serialVersionUID.length;
            if (v2 >= v3) {
               v2 -= v3;
            }

            v4 = this.serialVersionUID[v2];
         } finally {
            this.notEmpty.unlock();
         }
      } finally {
         this.capacity.unlock();
      }

      return (E)v4;
   }

   public void add(int param1, E param2) {
      if (param2 == null) {
         throw new NullPointerException();
      } else {
         this.capacity.lock();

         try {
            this.notEmpty.lock();

            try {
               int v3 = this.lock.get();
               if (param1 < 0 || param1 > v3) {
                  throw new IndexOutOfBoundsException("!(0<" + param1 + "<=" + this.lock + ")");
               }

               if (param1 == v3) {
                  this.add((E)param2);
               } else {
                  if (this.count[DEFAULT_CAPACITY] == this.count[MAX_CAPACITY] && !this.isEmpty()) {
                     throw new IllegalStateException("full");
                  }

                  int v4 = this.count[MAX_CAPACITY] + param1;
                  int v5 = this.serialVersionUID.length;
                  if (v4 >= v5) {
                     v4 -= v5;
                  }

                  this.lock.incrementAndGet();
                  int v6 = this.count[DEFAULT_CAPACITY];
                  int var15;
                  this.count[DEFAULT_CAPACITY] = var15 = (v6 + 1) % v5;
                  if (v4 < var15) {
                     System.arraycopy(this.serialVersionUID, v4, this.serialVersionUID, v4 + 1, var15 - v4);
                     this.serialVersionUID[v4] = param2;
                  } else {
                     if (var15 > 0) {
                        System.arraycopy(this.serialVersionUID, 0, this.serialVersionUID, 1, var15);
                        this.serialVersionUID[0] = this.serialVersionUID[v5 - 1];
                     }

                     System.arraycopy(this.serialVersionUID, v4, this.serialVersionUID, v4 + 1, v5 - v4 - 1);
                     this.serialVersionUID[v4] = param2;
                  }
               }
            } finally {
               this.notEmpty.unlock();
            }
         } finally {
            this.capacity.unlock();
         }
      }
   }

   public E set(int param1, E param2) {
      Objects.requireNonNull(param2);
      this.capacity.lock();

      Object v5;
      try {
         this.notEmpty.lock();

         try {
            if (param1 < 0 || param1 >= this.lock.get()) {
               throw new IndexOutOfBoundsException("!(0<" + param1 + "<=" + this.lock + ")");
            }

            int v3 = this.count[MAX_CAPACITY] + param1;
            int v4 = this.serialVersionUID.length;
            if (v3 >= v4) {
               v3 -= v4;
            }

            v5 = this.serialVersionUID[v3];
            this.serialVersionUID[v3] = param2;
         } finally {
            this.notEmpty.unlock();
         }
      } finally {
         this.capacity.unlock();
      }

      return (E)v5;
   }

   public E remove(int param1) {
      this.capacity.lock();

      Object v6;
      try {
         this.notEmpty.lock();

         try {
            if (param1 < 0 || param1 >= this.lock.get()) {
               throw new IndexOutOfBoundsException("!(0<" + param1 + "<=" + this.lock + ")");
            }

            int v2 = this.count[MAX_CAPACITY] + param1;
            int v3 = this.serialVersionUID.length;
            if (v2 >= v3) {
               v2 -= v3;
            }

            var v4 = this.serialVersionUID[v2];
            int v5 = this.count[DEFAULT_CAPACITY];
            if (v2 < v5) {
               System.arraycopy(this.serialVersionUID, v2 + 1, this.serialVersionUID, v2, v5 - v2);
               this.count[DEFAULT_CAPACITY]--;
            } else {
               System.arraycopy(this.serialVersionUID, v2 + 1, this.serialVersionUID, v2, v3 - v2 - 1);
               this.serialVersionUID[v3 - 1] = this.serialVersionUID[0];
               if (v5 > 0) {
                  System.arraycopy(this.serialVersionUID, 1, this.serialVersionUID, 0, v5);
                  this.count[DEFAULT_CAPACITY]--;
               } else {
                  this.count[DEFAULT_CAPACITY] = v3 - 1;
               }

               this.serialVersionUID[this.count[DEFAULT_CAPACITY]] = null;
            }

            this.lock.decrementAndGet();
            v6 = v4;
         } finally {
            this.notEmpty.unlock();
         }
      } finally {
         this.capacity.unlock();
      }

      return (E)v6;
   }

   public ListIterator<E> listIterator(int param1) {
      this.capacity.lock();

      BlockingQueueAdapter.ListIteratorImpl var14;
      try {
         this.notEmpty.lock();

         try {
            Object[] v2 = new Object[this.size()];
            if (this.size() > 0) {
               int v3 = this.count[MAX_CAPACITY];
               int v4 = this.count[DEFAULT_CAPACITY];
               if (v3 < v4) {
                  System.arraycopy(this.serialVersionUID, v3, v2, 0, v4 - v3);
               } else {
                  int v5 = this.serialVersionUID.length - v3;
                  System.arraycopy(this.serialVersionUID, v3, v2, 0, v5);
                  System.arraycopy(this.serialVersionUID, 0, v2, v5, v4);
               }
            }

            var14 = new BlockingQueueAdapter.ListIteratorImpl(v2, param1);
         } finally {
            this.notEmpty.unlock();
         }
      } finally {
         this.capacity.unlock();
      }

      return var14;
   }

   public int size2() {
      this.capacity.lock();

      int v1;
      try {
         v1 = this.serialVersionUID.length;
      } finally {
         this.capacity.unlock();
      }

      return v1;
   }

   public final boolean isEmpty() {
      if (this.tail <= 0) {
         return false;
      } else {
         this.capacity.lock();

         try {
            this.notEmpty.lock();

            try {
               int v1 = this.count[MAX_CAPACITY];
               int v2 = this.count[DEFAULT_CAPACITY];
               int v3 = this.serialVersionUID.length;
               Object[] v4 = new Object[v3 + this.tail];
               int v5;
               if (v1 < v2) {
                  v5 = v2 - v1;
                  System.arraycopy(this.serialVersionUID, v1, v4, 0, v5);
               } else if (v1 <= v2 && this.lock.get() <= 0) {
                  v5 = 0;
               } else {
                  v5 = v3 + v2 - v1;
                  int v6 = v3 - v1;
                  System.arraycopy(this.serialVersionUID, v1, v4, 0, v6);
                  System.arraycopy(this.serialVersionUID, 0, v4, v6, v2);
               }

               this.serialVersionUID = v4;
               this.count[MAX_CAPACITY] = 0;
               this.count[DEFAULT_CAPACITY] = v5;
               boolean var15 = true;
            } finally {
               this.notEmpty.unlock();
            }
         } finally {
            this.capacity.unlock();
         }

         return true;
      }
   }

   private class ListIteratorImpl implements ListIterator<E> {
      private final Object[] elements;

      private int cursor;

      public ListIteratorImpl(Object[] param2, int param3) {
         this.elements = param2;
         this.cursor = param3;
      }

      public boolean hasNext() {
         return this.cursor < this.elements.length;
      }

      public E next() {
         return (E)this.elements[this.cursor++];
      }

      public boolean hasPrevious() {
         return this.cursor > 0;
      }

      public E previous() {
         return (E)this.elements[--this.cursor];
      }

      public int nextIndex() {
         return this.cursor + 1;
      }

      public int previousIndex() {
         return this.cursor - 1;
      }

      public void set(E param1) {
         throw new UnsupportedOperationException();
      }

      public void add(E param1) {
         throw new UnsupportedOperationException();
      }

      public void remove() {
         throw new UnsupportedOperationException();
      }
   }
}
