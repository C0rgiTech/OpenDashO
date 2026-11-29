package com.preemptive.dasho.support.logging;

import java.io.PrintStream;
import java.io.PrintWriter;

public class MessageException
extends RuntimeException {
    private StringBuffer messageBuffer;

    public static MessageException wrap(Throwable param0, String param1, Object ... param2) {
        MessageException v3 = param0 instanceof MessageException ? (MessageException)param0 : new MessageException(param0);
        v3.appendMessage(String.format(param1, param2));
        return v3;
    }

    public MessageException(String param1, Object ... param2) {
        this(null, param1, param2);
    }

    public MessageException(Throwable param1) {
        this(param1, null, new Object[0]);
    }

    public MessageException(Throwable param1, String param2, Object ... param3) {
        super(param2 != null ? MessageException.formatMessage(param2, param3) : (param1 != null ? param1.getMessage() : null), param1);
        if (param1 instanceof MessageException) {
            String v4 = ((MessageException)param1).messageBuffer.toString();
            this.messageBuffer = new StringBuffer(v4.length() + 200);
            this.messageBuffer.append(v4);
            return;
        }
        this.messageBuffer = new StringBuffer(200);
    }

    private static String formatMessage(String param0, Object ... param1) {
        if (param0 == null) {
            return null;
        }
        return String.format(param0, param1);
    }

    @Override
    public void printStackTrace(PrintStream param1) {
        super.printStackTrace(param1);
        param1.println(this.messageBuffer);
    }

    @Override
    public void printStackTrace(PrintWriter param1) {
        super.printStackTrace(param1);
        param1.println(this.messageBuffer);
    }

    public void appendMessage(String param1) {
        if (param1 == null) {
            throw new NullPointerException("str == null");
        }
        this.messageBuffer.append(param1);
        if (param1.endsWith("\n")) return;
        this.messageBuffer.append('\n');
    }
}
