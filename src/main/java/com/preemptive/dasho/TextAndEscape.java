package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.StringUtils;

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

