package org.eclipse.jetty.util.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(value=RetentionPolicy.RUNTIME)
@Documented
@Target(value={ElementType.METHOD})
public @interface ManagedAttribute {
    public String value() default "Not Specified";

    public String name() default "";

    public boolean proxied() default false;

    public boolean readonly() default false;

    public String description() default "";
}

