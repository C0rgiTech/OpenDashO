package com.preemptive.dasho;

import com.preemptive.dasho.TypeToken;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class XmlSetter
extends TypeToken {
    public XmlSetter() {
        super("", Object.class);
        this.name = "";
    }

    private static final Logger LOG = Logger.getLogger(XmlSetter.class.getPackage().getName());
    public Class<?> targetClass;
    private final String name;
    private transient Method setterMethod;
    private Field setterField;
    public Class<?>[] paramTypes;
    private TypeToken delegate;
    private boolean collectionCapable;

    @Override
    public Class<?>[] getParameterTypes() {
        if (this.paramTypes == null && this.delegate != null) {
            return this.delegate.getParameterTypes();
        }
        return this.paramTypes;
    }

    @Override
    public void setValue(Object param1, Object param2) throws Exception {
        if (this.setterMethod != null) {
            if (!this.collectionCapable) {
                this.setterMethod.invoke(param1, param2);
                return;
            }
            if (param2 == null) return;
            if (param2 instanceof Collection) {
                Collection v3 = (Collection)param2;
                Iterator v4 = v3.iterator();
                while (v4.hasNext()) {
                    var v5 = v4.next();
                    this.setterMethod.invoke(param1, v5);
                }
                return;
            }
        } else {
            if (this.setterField != null) {
                this.setterField.set(param1, param2);
                return;
            }
            if (this.delegate == null) {
                LOG.warning("No setter/delegate for '" + this.getTypeName() + "' on object " + param1);
                return;
            }
            this.delegate.setValue(param1, param2);
            return;
        }
        if (param2 instanceof Map) {
            Map v3 = (Map)param2;
            Iterator v4 = v3.entrySet().iterator();
            while (v4.hasNext()) {
                Map.Entry v5 = (Map.Entry)v4.next();
                this.setterMethod.invoke(param1, v5.getKey(), v5.getValue());
            }
            return;
        }
        if (!param2.getClass().isArray()) return;
        int v3 = Array.getLength(param2);
        int v4 = 0;
        while (v4 < v3) {
            this.setterMethod.invoke(param1, Array.get(param2, v4));
            ++v4;
        }
    }

   private final Method findMethod(Class<?> param1, String param2, Class<?>... param3) {
      for (Class<?> v4 = param1; v4 != null; v4 = v4.getSuperclass()) {
         for (Method v8 : v4.getDeclaredMethods()) {
            if (param2.equals(v8.getName())) {
               Class<?>[] v9 = v8.getParameterTypes();
               if (v9.length == param3.length) {
                  boolean v10 = true;

                  for (int v11 = 0; v11 < v9.length; v11++) {
                     if (!v9[v11].isAssignableFrom(param3[v11])) {
                        v10 = false;
                     }
                  }

                  if (v10) {
                     v8.setAccessible(true);
                     return v8;
                  }
               }
            }
         }
      }

      if (LOG.isLoggable(Level.FINE)) {
         LOG.fine(String.format("Failed to find [%s(%d args)] for %s.%s", param2, param3.length, this.targetClass.getName(), this.getTypeName()));
      }

      return null;
   }

    @Override
    public String getTypeName() {
        String v1 = super.getTypeName();
        if (v1 != null) {
            return v1;
        }
        if (this.delegate == null) return null;
        String string = this.delegate.getTypeName();
        return string;
    }

    @Override
    public Class<?> getTargetClass() {
        Class<?> v1 = super.getTargetClass();
        if (v1 != null) {
            return v1;
        }
        if (this.delegate == null) return null;
        Class<?> clazz = this.delegate.getTargetClass();
        return clazz;
    }

    @Override
    public boolean isCollectionCapable() {
        if (this.setterMethod != null) return true;
        if (this.setterField != null) return true;
        if (this.delegate == null) return false;
        if (!this.delegate.isCollectionCapable()) return false;
        return true;
    }

    public void setDelegate(TypeToken param1) {
        this.delegate = param1;
        if (this.name != null && this.setterMethod == null && !this.collectionCapable) {
            this.collectionCapable = true;
            this.setterMethod = this.findMethod(this.targetClass, this.name, this.getParameterTypes());
        }
    }

}
