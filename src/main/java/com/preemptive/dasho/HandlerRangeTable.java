package com.preemptive.dasho;

import com.preemptive.dasho.AbstractConstraint;
import com.preemptive.dasho.Lists;
import com.preemptive.dasho.MemberContainer;
import com.preemptive.dasho.MemberReferenceEntry;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.NonNull;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import javax.annotation.Nullable;

public class HandlerRangeTable<EH extends MemberReferenceEntry> {
    private final HandlerRange<EH> head = new HandlerRange(0, 0);
    private final HandlerRange<EH> tail = new HandlerRange(0, 0);

    public HandlerRangeTable() {
        this.head.next = this.tail;
        this.tail.previous = this.head;
    }

    public static <EH extends MemberReferenceEntry> List<MemberContainer<EH>> mergeRanges(List<? extends MemberContainer<? extends EH>> param0) {
        HandlerRangeTable<MemberReferenceEntry> v1 = new HandlerRangeTable<MemberReferenceEntry>();
        for (MemberContainer<? extends EH> v3 : param0) {
            int v4 = v3.getStartAddress();
            int v5 = v4 + v3.getInstructionCount();
            for (MemberReferenceEntry v7 : v3.getHandlers()) {
                v1.addHandler(v4, v5, v7);
            }
        }
        return (List<MemberContainer<EH>>)(List)v1.getRanges();
    }

    private final RangeSplit<EH> splitRange(int param1, int param2) {
        HandlerRange<EH> v3 = null;
        HandlerRange<EH> v4;
        for (v4 = this.head.next; v4 != this.tail; v4 = v4.next) {
            int v5 = v4.start;
            int v6 = v4.end;
            if (param1 == v5) {
                v3 = v4;
                break;
            }
            if (param1 > v5 && param1 < v6) {
                v3 = v4.splitAt(param1);
                break;
            }
            if (param1 < v5) {
                if (param2 <= v5) {
                    v3 = new HandlerRange<EH>(param1, param2);
                    v4.insertBefore(v3);
                    return new RangeSplit<EH>(v3, v3);
                }
                v3 = new HandlerRange<EH>(param1, v5);
                v4.insertBefore(v3);
                break;
            }
        }
        if (v3 == null) {
            v3 = new HandlerRange<EH>(param1, param2);
            this.tail.insertBefore(v3);
            return new RangeSplit<EH>(v3, v3);
        }
        for (HandlerRange<EH> v10 = v3; v10 != this.tail; v10 = v10.next) {
            int v11 = v10.start;
            int v13 = v10.end;
            if (param2 == v13) {
                return new RangeSplit<EH>(v3, v10);
            }
            if (param2 > v11 && param2 < v13) {
                v10.splitAt(param2);
                return new RangeSplit<EH>(v3, v10);
            }
            if (param2 <= v11) {
                HandlerRange<EH> v7 = new HandlerRange<EH>(v10.previous.end, param2);
                v10.insertBefore(v7);
                return new RangeSplit<EH>(v3, v7);
            }
        }
        HandlerRange<EH> v12 = new HandlerRange<EH>(this.tail.previous.end, param2);
        this.tail.insertBefore(v12);
        return new RangeSplit<EH>(v3, v12);
    }

   public void addHandler(int param1, int param2, EH param3) {
      var v4 = this.splitRange(param1, param2);
      var v5 = v4.before;
      var v6 = v4.after;
      int v7 = param1;
      var v8 = v5;

      do {
         if (v8.start > v7) {
            var v9 = new HandlerRangeTable.HandlerRange(v7, v8.start);
            v8.insertBefore(v9);
            v8 = v9;
         }

         v8.addHandler(param3);
         v7 = v8.end;
         v8 = v8.next;
      } while (v8.previous != v6);
   }

    public List<MemberContainer<EH>> getRanges() {
        return Lists.newArrayListFromIterator(new Iterator<MemberContainer<EH>>(){
            @Nullable
            private HandlerRange<EH> current;
            {
                this.current = HandlerRangeTable.this.head;
                this.current = this.nextRange();
            }

            @Nullable
            public HandlerRange<EH> nextRange() {
                HandlerRange v1 = this.current.next;
                if (v1 == HandlerRangeTable.this.tail) {
                    return null;
                }
                while (v1.next != HandlerRangeTable.this.tail && v1.end == v1.next.start && v1.getHandlers().equals(v1.next.getHandlers())) {
                    v1.mergeNext();
                }
                return v1;
            }

            @Override
            public boolean hasNext() {
                if (this.current == null) return false;
                return true;
            }

            @Override
            @NonNull
            public MemberContainer<EH> next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                HandlerRange v1 = this.current;
                this.current = this.nextRange();
                return v1;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        });
    }

    private static class HandlerRange<EH extends MemberReferenceEntry>
    extends AbstractConstraint<EH> {
        public HandlerRange<EH> previous = null;
        public HandlerRange<EH> next = null;
        public int start;
        public int end;
        @NonNull
        public List<EH> handlers = Lists.newArrayList();

        public HandlerRange(int param1, int param2) {
            this.start = param1;
            this.end = param2;
        }

        public HandlerRange(int param1, int param2, @NonNull List<EH> param3) {
            this.start = param1;
            this.end = param2;
            this.handlers = Lists.newArrayListFromIterable(param3);
        }

        @Override
        public int getStartAddress() {
            return this.start;
        }

        @Override
        public int getInstructionCount() {
            return this.end - this.start;
        }

        @Override
        @NonNull
        public List<EH> getHandlers() {
            return this.handlers;
        }

        @NonNull
        public HandlerRange<EH> splitAt(int param1) {
            HandlerRange<EH> v2 = new HandlerRange<EH>(param1, this.end, this.handlers);
            this.end = param1;
            this.insertAfter(v2);
            return v2;
        }

        public void remove() {
            this.next.previous = this.previous;
            this.previous.next = this.next;
        }

        public void mergeNext() {
            this.end = this.next.end;
            this.next.remove();
        }

        public void insertAfter(@NonNull HandlerRange<EH> param1) {
            this.next.previous = param1;
            param1.next = this.next;
            param1.previous = this;
            this.next = param1;
        }

        public void insertBefore(@NonNull HandlerRange<EH> param1) {
            this.previous.next = param1;
            param1.previous = this.previous;
            param1.next = this;
            this.previous = param1;
        }

        public void addHandler(@NonNull EH param1) {
            for (EH v3 : this.handlers) {
                String v4 = v3.getName();
                String v5 = param1.getName();
                if (v4 != null) {
                    if (v4.equals(v5)) {
                        return;
                    }
                    continue;
                }
                if (v5 != null) {
                    continue;
                }
                if (v3.getPosition() == param1.getPosition()) {
                    return;
                }
                throw new HandlerRangeException("Multiple overlapping catch all handlers with different handlers", new Object[0]);
            }
            this.handlers.add(param1);
        }
    }

    public static class HandlerRangeException
    extends MessageException {
        public HandlerRangeException(String param1, Object ... param2) {
            super(param1, param2);
        }
    }

    private static class RangeSplit<EH extends MemberReferenceEntry> {
        @NonNull
        public final HandlerRange<EH> before;
        @NonNull
        public final HandlerRange<EH> after;

        public RangeSplit(@NonNull HandlerRange<EH> param1, @NonNull HandlerRange<EH> param2) {
            this.before = param1;
            this.after = param2;
        }
    }

    public static HandlerRangeTable.HandlerRange accessHead(HandlerRangeTable inst) {
        return inst.head;
    }

    public static HandlerRangeTable.HandlerRange accessTail(HandlerRangeTable inst) {
        return inst.tail;
    }
}
