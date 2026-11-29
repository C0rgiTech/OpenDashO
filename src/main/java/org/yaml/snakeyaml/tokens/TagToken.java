package org.yaml.snakeyaml.tokens;

import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.SuffixedNamePair;
import org.yaml.snakeyaml.tokens.Token;

public final class TagToken
extends Token {
    private final SuffixedNamePair tag;

    public TagToken(SuffixedNamePair param1, ParseErrorLocation param2, ParseErrorLocation param3) {
        super(param2, param3);
        this.tag = param1;
    }

    public SuffixedNamePair getTag() {
        return this.tag;
    }

    @Override
    public Token.ID getTokenId() {
        return Token.ID.TAG;
    }
}

