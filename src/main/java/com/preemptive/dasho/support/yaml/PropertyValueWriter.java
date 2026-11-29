package com.preemptive.dasho.support.yaml;

import com.preemptive.dasho.support.reflect.GenericTypeResolver;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import org.yaml.snakeyaml.error.YAMLException;

public class PropertyValueWriter
extends GenericTypeResolver {
    private final PropertyDescriptor propertyDescriptor;
    private final boolean readable;
    private final boolean writable;

    private static Type getPropertyType(PropertyDescriptor param0) {
        Type[] v3;
        Method v1 = param0.getReadMethod();
        if (v1 != null) {
            return v1.getGenericReturnType();
        }
        Method v2 = param0.getWriteMethod();
        if (v2 != null && (v3 = v2.getGenericParameterTypes()).length > 0) {
            return v3[0];
        }
        return null;
    }

    public PropertyValueWriter(PropertyDescriptor param1) {
        super(param1.getName(), param1.getPropertyType(), PropertyValueWriter.getPropertyType(param1));
        this.propertyDescriptor = param1;
        this.readable = param1.getReadMethod() != null;
        this.writable = param1.getWriteMethod() != null;
    }

    @Override
    public void setValue(Object param1, Object param2) throws Exception {
        if (!this.writable) {
            throw new YAMLException("No writable property '" + this.getTypeName() + "' on class: " + param1.getClass().getName());
        }
        this.propertyDescriptor.getWriteMethod().invoke(param1, param2);
    }

    @Override
    public boolean isCollectionCapable() {
        return this.writable;
    }
}
