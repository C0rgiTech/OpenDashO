package com.preemptive.dasho;

import com.preemptive.dasho.AlphabetNameEncoder;
import com.preemptive.dasho.IdentifierTrie;

public final class NameSequenceGenerator
extends AlphabetNameEncoder {
    private int currentIndex;

    public NameSequenceGenerator() {
        this(IdentifierTrie.parent, 1);
    }

    public NameSequenceGenerator(IdentifierTrie param1, int param2) {
        super(param1, param2);
        this.reset();
    }

    @Override
    public void reset() {
        this.position = this.length;
        this.currentIndex = this.position > 0 ? this.alphabet.firstChildAt(this.position - 1) : 0;
    }

    @Override
    public String nextName() {
        if (this.currentIndex >= this.alphabet.firstChildAt(this.position)) {
            ++this.position;
            if (this.position >= this.alphabet.getDepth()) {
                throw new RuntimeException("Alphabet range exceeded. Use more characters.");
            }
        } else {
            return this.encode(this.position, this.currentIndex++);
        }
        this.currentIndex = this.alphabet.firstChildAt(this.position - 1);
        return this.encode(this.position, this.currentIndex++);
    }
}

