package com.preemptive.dasho.support.validation;

import com.preemptive.dasho.annotations.NonNull;
import java.text.ParseException;
import java.util.Locale;

public class BooleanParser {
    public static boolean parse(String param0, @NonNull String param1) throws ParseException {
        if (param0 != null) {
            String v2 = param0.toLowerCase(Locale.ROOT);
            int v3 = -1;
            switch (v2.hashCode()) {
                case 97196323: {
                    if (v2.equals("false")) {
                        v3 = 1;
                    }
                }
                default: {
                    break;
                }
                case 3569038: {
                    if (!v2.equals("true")) break;
                    v3 = 0;
                }
            }
            switch (v3) {
                case 0: {
                    return true;
                }
                case 1: {
                    return false;
                }
            }
        }
        throw new ParseException(String.format("%s was set to \"%s\". It must be \"true\" or \"false\".", param1, param0), 0);
    }
}
