package com.preemptive.exception;

import com.preemptive.dasho.HtmlTextUtils;
import com.preemptive.exception.DashOError;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DashOUnsupportedClassVersionError
extends DashOError {
    private static final Pattern VERSION_PATTERN = Pattern.compile("Unsupported major\\.minor version ([1-9][0-9]*\\.[0-9]+)");

    public DashOUnsupportedClassVersionError(String param1, String param2, UnsupportedClassVersionError param3) {
        super("Unable to load class " + param2 + " because of unsupported class file version" + DashOUnsupportedClassVersionError.buildMessage(param3) + ": " + param1 + "." + HtmlTextUtils.LINE_SEPARATOR + "Please run DashO with a version of Java that can load the class, or recompile the class targeting an earlier JVM.", param3);
    }

    private static String buildMessage(UnsupportedClassVersionError param0) {
        Matcher v1 = VERSION_PATTERN.matcher(param0.getMessage());
        if (!v1.find()) return "";
        String string = " (" + v1.group(1) + ")";
        return string;
    }
}

