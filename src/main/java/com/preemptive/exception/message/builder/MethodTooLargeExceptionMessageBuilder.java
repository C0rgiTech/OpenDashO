package com.preemptive.exception.message.builder;

import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.exception.DashOException;
import java.util.List;
import org.objectweb.asm.MethodTooLargeException;

public class MethodTooLargeExceptionMessageBuilder {
    private final ClassRepository methodClass;

    public MethodTooLargeExceptionMessageBuilder(ClassRepository param1) {
        this.methodClass = param1;
    }

    public String buildMessage(MethodTooLargeException param1) throws DashOException {
        if (param1 == null) {
            throw new DashOException("Unable to read MethodTooLargeException.");
        }
        ClassInfo v2 = this.methodClass.resolveClass(param1.getClassName());
        StringBuilder v3 = new StringBuilder();
        if (v2 == null) {
            v3.append("    (Unable to find original class name) ");
            v3.append(param1.getClassName());
            v3.append(".");
            v3.append(param1.getMethodName());
            v3.append(param1.getDescriptor());
        } else {
            v3.append("    ");
            v3.append(v2.getMemberDescriptor(param1.getMethodName(), param1.getDescriptor()));
        }
        v3.append(System.lineSeparator());
        return v3.toString();
    }

    public String buildFramesMessage(List<String> param1) throws DashOException {
        StringBuilder v2;
        if (param1 != null && !param1.isEmpty()) {
            v2 = new StringBuilder("Error computing frames: Method(s) too large: ");
            v2.append(System.lineSeparator());
            param1.sort(String.CASE_INSENSITIVE_ORDER);
            for (String v4 : param1) {
                v2.append(v4);
            }
        } else {
            throw new DashOException("No accumulated MethodTooLargeExceptions.");
        }
        v2.append(System.lineSeparator());
        return v2.toString();
    }
}

