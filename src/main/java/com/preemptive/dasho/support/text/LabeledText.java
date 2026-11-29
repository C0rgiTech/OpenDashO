package com.preemptive.dasho.support.text;

public class LabeledText {
    private String label;
    private String text;

    public LabeledText(String param1, String param2) {
        this.label = param1;
        this.text = param2;
    }

    public String getLabel() {
        return this.label;
    }

    public String getText() {
        return this.text;
    }
}
