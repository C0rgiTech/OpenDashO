package com.preemptive.dasho;

import com.preemptive.dasho.AlphabetNameEncoder;
import com.preemptive.dasho.IdentifierTrie;
import com.preemptive.dasho.NameDecoder;
import com.preemptive.dasho.NameSequenceGenerator;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.RandomNameGenerator;
import com.preemptive.exception.InvalidAlphabetException;

public final class NameDecoderFactory {
    private final ProjectConfig settings;
    private final boolean evalWrapped;

    public NameDecoderFactory(ProjectConfig param1, boolean param2) {
        this.settings = param1;
        this.evalWrapped = param2;
    }

    public final NameDecoder createNameDecoder() {
        NameDecoder nameDecoder;
        NameDecoder v1 = this.createDecoder(this.settings.isV1SigningEnabled(), this.settings.getTargetSdkVersion(), this.settings.getMinSdkVersion());
        if (this.evalWrapped) {
            nameDecoder = new EvalPrefixedNameDecoder(v1);
            return nameDecoder;
        }
        nameDecoder = v1;
        return nameDecoder;
    }

    public final NameDecoder createLiteralDecoder() {
        NameDecoder v1 = this.createDecoder(this.settings.isSdkVersionSet(), this.settings.getBuildVariant(), this.settings.getTargetSdkLevel());
        return this.evalWrapped ? new EvalPrefixedNameDecoder(v1) : v1;
    }

    private final NameDecoder createDecoder(boolean param1, String param2, int param3) {
        AlphabetNameEncoder alphabetNameEncoder;
        IdentifierTrie v4;
        try {
            v4 = IdentifierTrie.childFor(param2);
        }
        catch (InvalidAlphabetException invalidAlphabetException) {
            v4 = IdentifierTrie.parent;
        }
        param3 = Math.min(param3, v4.getDepth() - 1);
        if (!param1) {
            alphabetNameEncoder = new NameSequenceGenerator(v4, param3);
            return alphabetNameEncoder;
        }
        alphabetNameEncoder = new RandomNameGenerator(v4, param3);
        return alphabetNameEncoder;
    }

    public static class EvalPrefixedNameDecoder
    implements NameDecoder {
        private static final String EVAL_PREFIX = "eval_";
        private boolean firstCall = true;
        private final NameDecoder delegate;

        public EvalPrefixedNameDecoder(NameDecoder param1) {
            this.delegate = param1;
        }

        @Override
        public String nextName() {
            String v1 = this.delegate.nextName();
            if (!this.firstCall) {
                return "eval_" + v1;
            }
            this.firstCall = false;
            return v1;
        }

        @Override
        public void reset() {
            this.firstCall = true;
            this.delegate.reset();
        }
    }
}

