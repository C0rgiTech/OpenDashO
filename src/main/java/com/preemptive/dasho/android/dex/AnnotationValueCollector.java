package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.io.TextSink;
import org.objectweb.asm.AnnotationVisitor;

public class AnnotationValueCollector
extends AnnotationVisitor {
    private final TextSink values;
    public boolean collecting;

    public AnnotationValueCollector(@NonNull TextSink param1) {
        super(589824);
        this.values = param1;
    }

    @Override
    public AnnotationVisitor visitAnnotation(String param1, String param2) {
        if (this.collecting) {
            this.values.write(param2);
        }
        return super.visitAnnotation(param1, param2);
    }

    @Override
    public AnnotationVisitor visitArray(String param1) {
        if (param1.equals("value")) {
            this.collecting = true;
            return this;
        }
        return super.visitArray(param1);
    }
}
