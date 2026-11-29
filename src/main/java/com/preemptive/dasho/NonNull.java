package com.preemptive.dasho;

import com.preemptive.dasho.MetaAnnotationType;
import com.preemptive.dasho.TriStateOption;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Documented
@MetaAnnotationType
@Retention(value=RetentionPolicy.RUNTIME)
public @interface NonNull {
    public TriStateOption when() default TriStateOption.ALWAYS;
}

