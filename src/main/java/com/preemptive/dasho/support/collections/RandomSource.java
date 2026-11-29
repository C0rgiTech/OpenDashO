package com.preemptive.dasho.support.collections;

import java.util.List;
import java.util.Random;

public class RandomSource {
    private final Random random = new Random(System.currentTimeMillis());
    private final Random seededRandom;
    private static final RandomSource INSTANCE = new RandomSource();

    public RandomSource() {
        this(42L);
    }

    public RandomSource(long param1) {
        this.seededRandom = new Random(param1);
    }

    public static RandomSource getInstance() {
        return INSTANCE;
    }

    public boolean isOneIn(int param1) {
        return this.isOneIn(param1, false);
    }

    public boolean isOneIn(int param1, boolean param2) {
        if (this.selectGenerator(param2).nextInt(param1) != param1 - 1) return false;
        return true;
    }

    public int nextInt(int param1) {
        return this.nextInt(param1, false);
    }

    public int nextInt(int param1, boolean param2) {
        return this.selectGenerator(param2).nextInt(param1);
    }

    public <T> T pickElement(List<T> param1) {
        return this.pickElement(param1, false);
    }

    public <T> T pickElement(List<T> param1, boolean param2) {
        return param1.get(this.nextInt(param1.size(), param2));
    }

    private final Random selectGenerator(boolean param1) {
        return param1 ? this.seededRandom : this.random;
    }
}
