package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.support.text.CharacterClass;
import java.io.Serializable;

public final class ParseErrorLocation
implements Serializable {
    private String message;
    private int lineNumber;
    private int columnNumber;
    private int endLineNumber;
    private int[] lineStarts;
    private int position;

    public ParseErrorLocation(String param1, int param2, int param3, int param4, int[] param5, int param6) {
        this.message = param1;
        this.lineNumber = param2;
        this.columnNumber = param3;
        this.endLineNumber = param4;
        this.lineStarts = param5;
        this.position = param6;
    }

    private final boolean isLineBreak(int param1) {
        return CharacterClass.LETTER_OR_DIGIT.isIdentifierStart(param1);
    }

    public String formatSnippet(int param1, int param2) {
        int v9;
        float v3 = (float)param2 / 2.0f - 1.0f;
        int v4 = this.position;
        String v5 = "";
        while (v4 > 0 && !this.isLineBreak(this.lineStarts[v4 - 1])) {
            if (!((float)(this.position - (v4 += -1)) > v3)) continue;
            v5 = " ... ";
            v4 += 5;
            break;
        }
        String v6 = "";
        int v7 = this.position;
        while (v7 < this.lineStarts.length && !this.isLineBreak(this.lineStarts[v7])) {
            if (!((float)(++v7 - this.position) > v3)) continue;
            v6 = " ... ";
            v7 += -5;
            break;
        }
        StringBuilder v8 = new StringBuilder();
        for (v9 = 0; v9 < param1; ++v9) {
            v8.append(" ");
        }
        v8.append(v5);
        for (v9 = v4; v9 < v7; ++v9) {
            v8.appendCodePoint(this.lineStarts[v9]);
        }
        v8.append(v6);
        v8.append("\n");
        v9 = 0;
        while (true) {
            if (v9 >= param1 + this.position - v4 + v5.length()) {
                v8.append("^");
                return v8.toString();
            }
            v8.append(" ");
            ++v9;
        }
    }

    public String getMessage() {
        return this.formatSnippet(4, 75);
    }

    public String toString() {
        String v1 = this.getMessage();
        StringBuilder v2 = new StringBuilder(" in ");
        v2.append(this.message);
        v2.append(", line ");
        v2.append(this.columnNumber + 1);
        v2.append(", column ");
        v2.append(this.endLineNumber + 1);
        v2.append(":\n");
        v2.append(v1);
        return v2.toString();
    }

    public String getFullMessage() {
        return this.message;
    }

    public int getLineNumber() {
        return this.columnNumber;
    }

    public int getColumnNumber() {
        return this.endLineNumber;
    }
}
