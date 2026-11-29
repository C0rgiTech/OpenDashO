package com.preemptive.dasho.support.text;

import com.preemptive.dasho.annotations.NonNull;

public class TextAndEscape {
    private String sourceText;
    private String escapedText;

    public TextAndEscape(String param1, String param2) {
        this.sourceText = param1;
        this.escapedText = param2;
    }

    @NonNull
    public String escapeSource() {
        return StringUtils.uncapitalize(this.sourceText);
    }

    public String getEscapedText() {
        return this.escapedText;
    }
}
