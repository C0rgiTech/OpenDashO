package com.preemptive.dasho.support.collections;

public final class IntList {
    private static final int[] EMPTY = new int[0];
    private int[] values = EMPTY;
    private int growthStep = 0;
    private int size;

   public final boolean equals(IntList param1) {
      boolean v2 = false;
      if (param1 != null) {
         if (this == param1) {
            v2 = true;
         } else if (this.size == param1.size) {
            v2 = true;

            for (int v3 = 0; v2 && v3 < this.size; v3++) {
               v2 = this.values[v3] == param1.values[v3];
            }
         }
      }

      return v2;
   }

    private final int nextCapacity() {
        switch (this.growthStep++) {
            case 2: {
                return 16;
            }
            case 1: {
                return 8;
            }
            case 3: {
                return 32;
            }
            case 0: {
                return 4;
            }
            default: {
                return this.values.length / 2 + 1;
            }
            case 4:
        }
        return 64;
    }

    public void add(int param1) {
        if (this.size >= this.values.length) {
            int v2 = this.values.length + this.nextCapacity();
            int[] v3 = new int[v2];
            System.arraycopy(this.values, 0, v3, 0, this.values.length);
            this.values = v3;
        }
        this.values[this.size++] = param1;
    }

    public void set(int param1, int param2) {
        if (param1 >= this.size) {
            throw new IndexOutOfBoundsException(param1 + " >= " + this.size);
        }
        this.values[param1] = param2;
    }

    public int get(int param1) {
        if (param1 >= this.size) {
            throw new IndexOutOfBoundsException(param1 + " >= " + this.size);
        }
        return this.values[param1];
    }

    public int size() {
        return this.size;
    }

    public void trim() {
        if (this.size != this.values.length) {
            if (this.size == 0) {
                this.values = EMPTY;
            } else {
                int[] v1 = new int[this.size];
                System.arraycopy(this.values, 0, v1, 0, this.size);
                this.values = v1;
            }
        }
        this.growthStep = 0;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder(super.toString()).append(" [").append(this.size).append("]{ ");
        int v2 = Math.min(this.size, 10);
        int v3 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                v1.append(this.values[v3]);
                ++v3;
            }
            if (v3 >= v2) break;
            if (v3 <= 0) continue;
            v1.append(", ");
        }
        if (this.size > 10) {
            v1.append(", ...");
        }
        return v1.append(" }").toString();
    }
}
