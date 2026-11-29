package com.preemptive.dasho.support.collections;

public class TokenTable {
    public static final byte[] CLASS_TABLE = new byte[0];
    public static final TokenInfo[] TOKENS = new TokenInfo[0];

    public static class TokenInfo {
        private final TokenType type = null;
        private final byte value = (byte)0;
        private final char charValue = '\u0000';
        private final int index = -1;

        public TokenType getType() {
            return this.type;
        }

        public byte getValue() {
            return this.value;
        }

        public char getChar() {
            return this.charValue;
        }

        public boolean hasIndex() {
            if (this.index < 0) return false;
            return true;
        }

        public int getIndex() {
            return this.index;
        }

        public String toString() {
            switch (this.type.ordinal()) {
                default: {
                    return String.format("%s=0x%x", new Object[]{this.type, this.value});
                }
                case 7: {
                    return "CR=\\r";
                }
                case 8: {
                    return "LF=\\n";
                }
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                case 6:
            }
            return (Object)((Object)this.type) + "='" + this.charValue + "'";
        }
    }

    public static enum TokenType {
        CNTL,
        HTAB,
        bField2,
        bField,
        SPACE,
        COLON,
        DIGIT,
        ALPHA,
        TCHAR,
        VCHAR,
        OTEXT;

    }

    public static enum ContentState {
        UNKNOWN_CONTENT,
        NO_CONTENT,
        EOF_CONTENT,
        CONTENT_LENGTH,
        CHUNKED_CONTENT;

    }
}
