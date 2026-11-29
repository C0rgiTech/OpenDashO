package com.preemptive.dasho.support.text;

public class FlaggedText {
    private final boolean flag;
    private final String text;

    public FlaggedText(boolean param1, String param2) {
        this.flag = param1;
        this.text = param2;
    }

    public final String getText() {
        return this.text;
    }

    public final boolean isFlag() {
        return this.flag;
    }
}
