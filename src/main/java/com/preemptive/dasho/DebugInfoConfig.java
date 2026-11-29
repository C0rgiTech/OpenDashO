package com.preemptive.dasho;

import com.preemptive.dasho.AttributeSelection;
import java.util.Arrays;
import java.util.List;

public final class DebugInfoConfig
extends AttributeSelection {
    private static final List<String> DEBUG_ATTRIBUTE_NAMES = Arrays.asList("SourceFile", "SourceDir", "SourceDebugExtension", "LineNumberTable", "LocalVariableTable", "LocalVariableTypeTable");

    public static DebugInfoConfig toDebugConfig() {
        DebugInfoConfig v0 = new DebugInfoConfig(null);
        v0.selectAll();
        return v0;
    }

    public DebugInfoConfig(String param1) {
        super(DEBUG_ATTRIBUTE_NAMES, param1);
    }

    @Override
    public String getAttributeName() {
        return "debug";
    }

    public boolean isLocalVariablesIncluded() {
        return this.contains("LocalVariableTable");
    }

    public boolean isLocalVariableTypesIncluded() {
        return this.contains("LocalVariableTypeTable");
    }
}

