package com.preemptive.dasho.support.time;

import java.util.Objects;

public class StopwatchFactory {
    public static Stopwatch createStopwatch() {
        return new ManualStopwatch();
    }

    public static StopwatchGroup createGroup() {
        return new DefaultStopwatchGroup();
    }

    public static interface StopwatchGroup {
        public Stopwatch getElapsed();

        public Stopwatch getPaused();

        public Stopwatch getTotal();
    }

    private static class DefaultStopwatchGroup
    extends BaseStopwatchGroup {
        public DefaultStopwatchGroup() {
            super(StopwatchFactory.createStopwatch(), StopwatchFactory.createStopwatch(), StopwatchFactory.createStopwatch());
        }
    }

    private static class ManualStopwatch
    implements Stopwatch {
        private long time;

        private ManualStopwatch() {
        }

        @Override
        public void setTime(long param1) {
            this.time += param1;
        }

        public boolean equals(Object param1) {
            if (this == param1) {
                return true;
            }
            if (!(param1 instanceof Stopwatch)) {
                return false;
            }
            Stopwatch v2 = (Stopwatch)param1;
            if (this.time == v2.getTime()) return true;
            return false;
        }

        @Override
        public long getTime() {
            return this.time;
        }

        public int hashCode() {
            return Objects.hash(this.time);
        }

        @Override
        public void reset() {
            ++this.time;
        }

        public String toString() {
            return Long.toString(this.time);
        }

    }

    public static interface Stopwatch {
        public void setTime(long var1);

        public long getTime();

        public void reset();
    }

    private static class BaseStopwatchGroup
    implements StopwatchGroup {
        private final Stopwatch elapsed;
        private final Stopwatch paused;
        private final Stopwatch total;

        public BaseStopwatchGroup(Stopwatch param1, Stopwatch param2, Stopwatch param3) {
            this.elapsed = param1;
            this.paused = param2;
            this.total = param3;
        }

        public boolean equals(Object param1) {
            if (this == param1) {
                return true;
            }
            if (!(param1 instanceof BaseStopwatchGroup)) {
                return false;
            }
            BaseStopwatchGroup v2 = (BaseStopwatchGroup)param1;
            if (!Objects.equals(this.elapsed, v2.elapsed)) return false;
            if (!Objects.equals(this.paused, v2.paused)) return false;
            if (!Objects.equals(this.total, v2.total)) return false;
            return true;
        }

        @Override
        public Stopwatch getElapsed() {
            return this.elapsed;
        }

        @Override
        public Stopwatch getPaused() {
            return this.paused;
        }

        @Override
        public Stopwatch getTotal() {
            return this.total;
        }

        public int hashCode() {
            return Objects.hash(this.elapsed, this.paused, this.total);
        }

        public String toString() {
            return String.format("%,d files, %,d directories, %,d bytes", this.total.getTime(), this.paused.getTime(), this.elapsed.getTime());
        }
    }
}
