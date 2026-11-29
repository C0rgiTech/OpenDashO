package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNameRule;
import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PackageName;
import javax.annotation.Nullable;

public abstract class NamedLabelEntry
extends AbstractNameRule {
    @NonNull
    public final LabelInstruction label;

    private NamedLabelEntry(@NonNull LabelInstruction param1) {
        this.label = param1;
    }

    public static NamedLabelEntry withType(final @Nullable PackageName param0, @NonNull LabelInstruction param1) {
        if (param0 == null) {
            return NamedLabelEntry.withoutType(param1);
        }
        return new NamedLabelEntry(param1){

            @Override
            @Nullable
            public String getName() {
                return param0.getName();
            }

            @Override
            public int getPosition() {
                return this.label.getOffset();
            }

            @Override
            @Nullable
            public PackageName getNameProvider() {
                return param0;
            }
        };
    }

    public static NamedLabelEntry withoutType(@NonNull LabelInstruction param0) {
        return new NamedLabelEntry(param0){

            @Override
            @Nullable
            public String getName() {
                return null;
            }

            @Override
            public int getPosition() {
                return this.label.getOffset();
            }
        };
    }

}

