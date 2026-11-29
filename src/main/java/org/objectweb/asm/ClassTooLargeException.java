package org.objectweb.asm;

public final class ClassTooLargeException
extends IndexOutOfBoundsException {
    private static final long serialVersionUID = 160715609518896765L;
    private final String className;
    private final int constantPoolCount;

    public ClassTooLargeException(String param1, int param2) {
        super(ClassTooLargeException.stringConcat$0(param1));
        this.className = param1;
        this.constantPoolCount = param2;
    }

    private static /* synthetic */ String stringConcat$0(String param0) {
        return "Class too large: " + param0;
    }
}

