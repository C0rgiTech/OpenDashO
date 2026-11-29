package com.preemptive.dasho.bytecode.asm;

import org.objectweb.asm.Attribute;
import org.objectweb.asm.Label;
import org.objectweb.asm.TypePath;

public final class MethodVisitorState {
    public Attribute[] attributes;
    public int maxStack;
    public char[] buffer;
    public int maxLocals;
    public String name;
    public String descriptor;
    public Label[] localVariables;
    public int access;
    public TypePath typePath;
    public Label[] lineNumbers;
    public Label[] labels;
    public int[] intervals;
    public int classVersion;
    public int constantPoolCount;
    public int codeStart;
    public int codeLength;
    public Object[] constantPool;
    public int constantPoolStrings;
    public Object[] bootstrapMethods;
}
