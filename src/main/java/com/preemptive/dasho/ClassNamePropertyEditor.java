package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.Platform;
import com.preemptive.dasho.PropertyResolver;
import com.preemptive.dasho.PropertyTextProvider;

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

