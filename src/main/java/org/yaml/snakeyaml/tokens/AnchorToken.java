package org.yaml.snakeyaml.tokens;

import com.preemptive.dasho.ParseErrorLocation;
import org.yaml.snakeyaml.tokens.Token;

public final class AnchorToken
extends Token {
    private final String value;

    public AnchorToken(String param1, ParseErrorLocation param2, ParseErrorLocation param3) {
        super(param2, param3);
        this.value = param1;
    }

    public String getValue() {
        return this.value;
    }

    @Override
    public Token.ID getTokenId() {
        return Token.ID.ANCHOR;
    }
}

