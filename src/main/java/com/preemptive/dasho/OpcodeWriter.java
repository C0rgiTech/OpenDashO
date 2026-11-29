package com.preemptive.dasho;

import org.objectweb.asm.ByteVector;

public class OpcodeWriter {
    public static void writeInstruction(int param0, ByteVector param1) {
        switch (param0 >>> 24) {
            case 71: 
            case 72: 
            case 73: 
            case 74: 
            case 75: {
                param1.putInt(param0);
                return;
            }
            case 16: 
            case 17: 
            case 18: 
            case 23: 
            case 66: 
            case 67: 
            case 68: 
            case 69: 
            case 70: {
                param1.putByteShort(param0 >>> 24, (param0 & 0xFFFF00) >> 8);
                return;
            }
            default: {
                throw new IllegalArgumentException();
            }
            case 0: 
            case 1: 
            case 22: {
                param1.putShort(param0 >>> 16);
                return;
            }
            case 19: 
            case 20: 
            case 21: 
        }
        param1.putByte(param0 >>> 24);
    }
}

