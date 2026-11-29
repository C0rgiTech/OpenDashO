package com.preemptive.dasho.engine.optimize;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassName;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class OversizedMethodScanner {
    public List<String> findClassNames(Set<ClassInfo> param1) {
        return param1.stream().filter(this::hasOversizedMethod).map(this::getClassName).collect(Collectors.toList());
    }

    private final boolean hasOversizedMethod(ClassInfo param1) {
        List<BytecodeMethodModel> v2 = param1.getFields();
        return v2.stream().anyMatch(this::isOversizedMethod);
    }

    private final boolean isOversizedMethod(BytecodeMethodModel param1) {
        if (param1.getAttributes().getCode().length <= Short.MAX_VALUE) return false;
        return true;
    }

    private final String getClassName(ClassInfo param1) {
        ClassName v2 = param1.getClassRef();
        String v3 = v2.getPackageName() + "." + v2.getSimpleName();
        return v3;
    }
}
