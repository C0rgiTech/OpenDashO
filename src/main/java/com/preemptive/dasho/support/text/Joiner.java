package com.preemptive.dasho.support.text;

import com.preemptive.dasho.support.validation.Preconditions;
import java.io.IOException;
import java.util.Iterator;

public class Joiner {
    private final String separator;

    public static Joiner createg(String param0) {
        return new Joiner(param0);
    }

    private Joiner(String param1) {
        this.separator = Preconditions.checkNotNull(param1);
    }

    public <A extends Appendable> A appendTo(A param1, Iterator<?> param2) throws IOException {
        Preconditions.checkNotNull(param1);
        if (!param2.hasNext()) return param1;
        param1.append(this.stringify(param2.next()));
        while (param2.hasNext()) {
            param1.append(this.separator);
            param1.append(this.stringify(param2.next()));
        }
        return param1;
    }

    public final StringBuilder appendTo(StringBuilder param1, Iterable<?> param2) {
        return this.appendTo(param1, param2.iterator());
    }

    public final StringBuilder appendTo(StringBuilder param1, Iterator<?> param2) {
        try {
            this.appendTo((Appendable)param1, param2);
            return param1;
        }
        catch (IOException v3) {
            throw new AssertionError((Object)v3);
        }
    }

    public final String join(Iterable<?> param1) {
        return this.join(param1.iterator());
    }

    public final String join(Iterator<?> param1) {
        return this.appendTo(new StringBuilder(), param1).toString();
    }

    public final CharSequence stringify(Object param1) {
        CharSequence charSequence;
        Preconditions.checkNotNull(param1);
        if (param1 instanceof CharSequence) {
            charSequence = (CharSequence)param1;
            return charSequence;
        }
        charSequence = param1.toString();
        return charSequence;
    }
}
