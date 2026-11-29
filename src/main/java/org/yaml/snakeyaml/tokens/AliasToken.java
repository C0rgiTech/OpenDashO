package org.yaml.snakeyaml.tokens;

import com.preemptive.dasho.ParseErrorLocation;
import org.yaml.snakeyaml.tokens.Token;

public final class AliasToken
extends Token {
    private final String aliasName;

    public AliasToken(String param1, ParseErrorLocation param2, ParseErrorLocation param3) {
        super(param2, param3);
        this.aliasName = param1;
    }

    public String getAliasName() {
        return this.aliasName;
    }

    @Override
    public Token.ID getTokenId() {
        return Token.ID.ALIAS;
    }
}

