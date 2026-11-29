package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.app.Platform;

public class ClassNamePropertyEditor
extends PropertyResolver {
    public ClassNamePropertyEditor(PropertyResolver param1, final ClassName param2, final ClassName param3, Platform param4) {
        super(param1, param4);
        this.setCustomProperty("ORIGINAL_CLASS_NAME", new PropertyTextProvider(){

            @Override
            public String getText() {
                return param2.getDottedName();
            }
        });
        this.setCustomProperty("ORIGINAL_CLASS_SIMPLENAME", new PropertyTextProvider(){

            @Override
            public String getText() {
                return param2.getSimpleName();
            }
        });
        this.setCustomProperty("ORIGINAL_CLASS_PACKAGE", new PropertyTextProvider(){

            @Override
            public String getText() {
                return param2.getPackageName();
            }
        });
        this.setCustomProperty("CLASS_NAME", new PropertyTextProvider(){

            @Override
            public String getText() {
                return param3.getDottedName();
            }
        });
        this.setCustomProperty("CLASS_SIMPLENAME", new PropertyTextProvider(){

            @Override
            public String getText() {
                return param3.getSimpleName();
            }
        });
        this.setCustomProperty("CLASS_PACKAGE", new PropertyTextProvider(){

            @Override
            public String getText() {
                return param3.getPackageName();
            }
        });
    }
}
