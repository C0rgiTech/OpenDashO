package com.preemptive.dasho;

import com.preemptive.dasho.AlphabetNameEncoder;
import com.preemptive.dasho.IdentifierTrie;
import com.preemptive.dasho.ModularSequenceGenerator;
import java.util.Random;

public final class RandomNameGenerator
extends AlphabetNameEncoder {
    private static long RETRY_COUNT = 0L;
    private static long SKIP_COUNT = 0L;
    private final Random random = new Random();
    private ModularSequenceGenerator positionIterator;
    private int rangeOffset;

    public RandomNameGenerator() {
        this(IdentifierTrie.parent, 1);
    }

    public RandomNameGenerator(IdentifierTrie param1, int param2) {
        super(param1, param2);
        this.reset();
    }

    @Override
    public String nextName() {
        while (this.position < this.alphabet.getDepth()) {
            int v1 = this.alphabet.nextSiblingAt(this.position);
            while (this.positionIterator.hasNext()) {
                int v2 = this.positionIterator.next() - 1;
                if (v2 >= v1) {
                    ++SKIP_COUNT;
                    continue;
                }
                ++RETRY_COUNT;
                v2 = (int)(((long)v2 + (long)this.rangeOffset) % (long)v1);
                return this.encode(this.position, v2 += this.alphabet.firstChildAt(this.position - 1));
            }
            ++this.position;
            this.newPositionIterator();
        }
        throw new RuntimeException("Alphabet range exceeded. Use more characters.");
    }

    private final void newPositionIterator() {
        int v1 = this.alphabet.nextSiblingAt(this.position);
        this.positionIterator = new ModularSequenceGenerator(v1 + 1, this.random);
        this.rangeOffset = this.random.nextInt(v1);
    }

    @Override
    public void reset() {
        this.position = this.length;
        this.newPositionIterator();
    }
}

