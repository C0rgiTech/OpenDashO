package com.preemptive.dasho.support.text;

public class CharSequenceSupport {
    public static int indexOf(CharSequence param0, CharSequence param1, int param2) {
        if (param0 instanceof String) {
            return ((String)param0).indexOf(param1.toString(), param2);
        }
        if (param0 instanceof StringBuilder) {
            return ((StringBuilder)param0).indexOf(param1.toString(), param2);
        }
        if (param0 instanceof StringBuffer) {
            return ((StringBuffer)param0).indexOf(param1.toString(), param2);
        }
        return param0.toString().indexOf(param1.toString(), param2);
    }
}
