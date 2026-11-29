package com.preemptive.dasho.support.collections;

import java.util.List;
import java.util.Random;

public class ItemShuffler<T> {
    private final Random random;
    private final List<T> items;

    public ItemShuffler(List<T> param1, Random param2) {
        if (param1 == null) {
            throw new NullPointerException("items");
        }
        this.items = param1;
        this.random = param2 == null ? new Random() : param2;
    }

    public void shuffleFrom(int param1) {
        int v5;
        int v2 = this.items.size();
        if (param1 < 0) throw new IndexOutOfBoundsException("start: " + param1);
        if (param1 >= v2) {
            throw new IndexOutOfBoundsException("start: " + param1);
        }
        int v3 = v2 - param1;
        switch (v3) {
            default: {
                assert (v3 >= 3);
                break;
            }
            case 2: {
                this.swapEntries(param1, 0, 1);
                return;
            }
            case 1: {
                return;
            }
        }
        int[] v4 = new int[v3];
        for (v5 = 0; v5 < v3; ++v5) {
            v4[v5] = v5;
        }
        v5 = ItemShuffler.expectedDisplacement(v3);
        int v6 = Math.min(v5, (v5 + 1 >> 1) + 1);
        do {
            this.shuffleRange(param1, v4);
        } while (ItemShuffler.computeDisplacement(v4) < v6);
    }

    private final void shuffleRange(int param1, int[] param2) {
        int v3 = param2.length;
        while (v3 > 1) {
            int v4 = v3 - 1;
            int v5 = this.random.nextInt(v3);
            this.swapEntries(param1, v4, v5);
            int v6 = param2[v4];
            param2[v4] = param2[v5];
            param2[v5] = v6;
            v3 += -1;
        }
        return;
    }

    private final void swapEntries(int param1, int param2, int param3) {
        if (param1 > 0) {
            param2 += param1;
            param3 += param1;
        }
        T v4 = this.items.get(param2);
        this.items.set(param2, this.items.get(param3));
        this.items.set(param3, v4);
    }

    private static int computeDisplacement(int[] param0) {
        int v1 = 0;
        int v2 = param0[0];
        for (int v3 = 1; v3 < param0.length; ++v3) {
            int v4 = param0[v3];
            v1 += Math.abs(v4 - v2) - 1;
            v2 = v4;
        }
        return v1;
    }

    private static int expectedDisplacement(int param0) {
        int n;
        if (param0 <= 0) {
            throw new IllegalArgumentException();
        }
        switch (param0) {
            case 3: {
                return 1;
            }
            case 1:
            case 2: {
                return 0;
            }
        }
        int n2 = param0 += -2;
        int n3 = (n2 * n2 << 1) + (param0 << 2);
        if ((param0 & 1) != 1) {
            n = 1;
            return n3 + n >> 2;
        }
        n = -1;
        return n3 + n >> 2;
    }
}
