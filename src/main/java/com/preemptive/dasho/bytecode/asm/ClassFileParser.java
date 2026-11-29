package com.preemptive.dasho.bytecode.asm;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;

public class ClassFileParser {
    public void beginEntries(String param1) {
    }

    public void setSourceLabel(String param1) {
    }

    public void parse(InputStream param1, ClassVisitor param2, int param3, String param4) throws IOException {
        if (param1 == null || param2 == null) {
            throw new IllegalArgumentException();
        }
        try {
            PushbackInputStream v5 = new PushbackInputStream(param1, 4);
            if (ClassFileParser.isClassFile(v5)) {
                v5.unread(202);
                v5.unread(254);
                v5.unread(186);
                v5.unread(190);
                new ClassReader(v5).accept(param2, param3);
            }
            return;
        }
        catch (IllegalArgumentException v5) {
            throw new IOException("Error reading " + param4 + ":  Class Version Error.  Please recompile with a supported JDK or check for an update to DashO which supports the new version.");
        }
        finally {
            param1.close();
        }
    }

    private static boolean isClassFile(InputStream param0) {
        try {
            DataInputStream v1 = new DataInputStream(param0);
            if (v1.readInt() == -889275714) {
                return true;
            }
        }
        catch (IOException iOException) {}
        return false;
    }
}
