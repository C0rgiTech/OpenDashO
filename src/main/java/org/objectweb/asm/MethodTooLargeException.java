package org.objectweb.asm;

public final class MethodTooLargeException
extends IndexOutOfBoundsException {
    private static final long serialVersionUID = 6807380416709738314L;
    private final String className;
    private final String methodName;
    private final String descriptor;
    private final int codeSize;

    public MethodTooLargeException(String param1, String param2, String param3, int param4) {
        super(MethodTooLargeException.stringConcat$0(param1, param2, param3));
        this.className = param1;
        this.methodName = param2;
        this.descriptor = param3;
        this.codeSize = param4;
    }

    private static /* synthetic */ String stringConcat$0(String param0, String param1, String param2) {
        return "Method too large: " + param0 + "." + param1 + " " + param2;
    }

    public String getClassName() {
        return this.className;
    }

    public String getMethodName() {
        return this.methodName;
    }

    public String getDescriptor() {
        return this.descriptor;
    }
}

