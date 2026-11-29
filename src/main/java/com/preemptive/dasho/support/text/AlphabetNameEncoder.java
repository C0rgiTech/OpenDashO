package com.preemptive.dasho.support.text;

import com.preemptive.dasho.engine.rename.IdentifierTrie;
import com.preemptive.dasho.engine.rename.NameDecoder;

public abstract class AlphabetNameEncoder
implements NameDecoder {
    public final IdentifierTrie alphabet;
    public final int length;
    public int position = 0;

    public AlphabetNameEncoder(IdentifierTrie param1, int param2) {
        this.alphabet = param1;
        this.length = param2;
    }

    public String encode(int param1, int param2) {
        if (param1 == 1) {
            return new String(new char[]{this.alphabet.characterAt(param2)}, 0, 1);
        }
        StringBuilder v3 = new StringBuilder();
        int v4 = param1 - 1;
        while (v4 >= 0) {
            int v5 = param2 - this.alphabet.firstChildAt(v4);
            int v6 = this.alphabet.childIndexAt(v4);
            v3.append(this.alphabet.characterAt(v5 / v6));
            if ((v4 += -1) < 0) continue;
            param2 = v5 % v6 + this.alphabet.firstChildAt(v4);
        }
        return v3.toString();
    }
}
