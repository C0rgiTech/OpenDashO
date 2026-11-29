package org.eclipse.jetty.util.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(value=RetentionPolicy.RUNTIME)
@Documented
@Target(value={ElementType.METHOD})
public @interface ManagedOperation {
    public String description() default "Not Specified";

    public String category() default "UNKNOWN";

    public boolean impact() default false;
}

