package org.yaml.snakeyaml.tokens;

import com.preemptive.dasho.ParseErrorLocation;
import org.yaml.snakeyaml.tokens.Token;

public final class DocumentEndToken
extends Token {
    public DocumentEndToken(ParseErrorLocation param1, ParseErrorLocation param2) {
        super(param1, param2);
    }

    @Override
    public Token.ID getTokenId() {
        return Token.ID.DOCUMENT_END;
    }
}

