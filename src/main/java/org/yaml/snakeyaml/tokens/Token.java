package org.yaml.snakeyaml.tokens;

import com.preemptive.dasho.support.logging.ParseErrorLocation;
import org.yaml.snakeyaml.error.YAMLException;

public abstract class Token {
    private final ParseErrorLocation startMark;
    private final ParseErrorLocation endMark;

    public Token(ParseErrorLocation param1, ParseErrorLocation param2) {
        if (param1 != null && param2 != null) {
            this.startMark = param1;
            this.endMark = param2;
            return;
        }
        throw new YAMLException("Token requires marks.");
    }

    public ParseErrorLocation getStartMark() {
        return this.startMark;
    }

    public ParseErrorLocation getEndMark() {
        return this.endMark;
    }

    public abstract ID getTokenId();

    public static enum ID {
        ALIAS("<alias>"),
        ANCHOR("<anchor>"),
        BLOCK_END("<block end>"),
        BLOCK_ENTRY("-"),
        BLOCK_MAPPING_START("<block mapping start>"),
        BLOCK_SEQUENCE_START("<block sequence start>"),
        DIRECTIVE("<directive>"),
        DOCUMENT_END("<document end>"),
        DOCUMENT_START("<document start>"),
        FLOW_ENTRY(","),
        FLOW_MAPPING_END("}"),
        FLOW_MAPPING_START("{"),
        FLOW_SEQUENCE_END("]"),
        FLOW_SEQUENCE_START("["),
        KEY("?"),
        SCALAR("<scalar>"),
        STREAM_END("<stream end>"),
        STREAM_START("<stream start>"),
        TAG("<tag>"),
        VALUE(":"),
        WHITESPACE("<whitespace>"),
        COMMENT("#"),
        ERROR("<error>");

        private final String displayValue;

        private ID(String param3) {
            this.displayValue = param3;
        }

        public String toString() {
            return this.displayValue;
        }
    }
}

