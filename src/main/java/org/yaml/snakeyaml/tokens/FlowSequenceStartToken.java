package org.yaml.snakeyaml.tokens;

import com.preemptive.dasho.support.logging.ParseErrorLocation;

public final class FlowSequenceStartToken
extends Token {
    public FlowSequenceStartToken(ParseErrorLocation param1, ParseErrorLocation param2) {
        super(param1, param2);
    }

    @Override
    public Token.ID getTokenId() {
        return Token.ID.FLOW_SEQUENCE_START;
    }
}

