package org.yaml.snakeyaml.tokens;

import com.preemptive.dasho.support.logging.ParseErrorLocation;

public final class BlockSequenceStartToken
extends Token {
    public BlockSequenceStartToken(ParseErrorLocation param1, ParseErrorLocation param2) {
        super(param1, param2);
    }

    @Override
    public Token.ID getTokenId() {
        return Token.ID.BLOCK_SEQUENCE_START;
    }
}

