package com.preemptive.dasho.support.yaml;

import com.preemptive.dasho.android.AndroidRuntimeDetector;
import com.preemptive.dasho.support.reflect.NoOpMemberHandler;
import com.preemptive.dasho.project.rules.PropertyAccessKind;
import com.preemptive.dasho.support.reflect.ReflectiveFieldInfo;
import com.preemptive.dasho.support.reflect.TypeToken;
import java.beans.FeatureDescriptor;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.yaml.snakeyaml.error.YAMLException;

public class BeanPropertyCache {
    private final Map<Class<?>, Map<String, TypeToken>> propertiesByClass = new HashMap();
    private final Map<Class<?>, Set<TypeToken>> descriptorsByClass = new HashMap();
    private PropertyAccessKind classLoader = PropertyAccessKind.DEFAULT;
    private boolean cacheEnabled = false;
    private boolean initialized = false;
    private AndroidRuntimeDetector introspector;

    public BeanPropertyCache() {
        this(new AndroidRuntimeDetector());
    }

    public BeanPropertyCache(AndroidRuntimeDetector param1) {
        this.introspector = param1;
        if (param1.isAndroidRuntime()) {
            this.classLoader = PropertyAccessKind.FIELD;
        }
    }

   public Map<String, TypeToken> getProperties(Class<?> param1, PropertyAccessKind param2) {
      if (this.propertiesByClass.containsKey(param1)) {
         return this.propertiesByClass.get(param1);
      } else {
         Map<String, TypeToken> v3 = new LinkedHashMap<String, TypeToken>();
         boolean v4 = false;
         switch (param2) {
            case FIELD:
               for (Class<?> var13 = param1; var13 != null; var13 = var13.getSuperclass()) {
                  for (Field var21 : var13.getDeclaredFields()) {
                     int var22 = var21.getModifiers();
                     if (!Modifier.isStatic(var22) && !Modifier.isTransient(var22) && !v3.containsKey(var21.getName())) {
                        v3.put(var21.getName(), new ReflectiveFieldInfo(var21));
                     }
                  }
               }
               break;
            default:
               try {
                  for (PropertyDescriptor v8 : Introspector.getBeanInfo(param1).getPropertyDescriptors()) {
                     Method v9 = v8.getReadMethod();
                     if ((v9 == null || !v9.getName().equals("getClass")) && !this.isTransient(v8)) {
                        v3.put(v8.getName(), new PropertyValueWriter(v8));
                     }
                  }
               } catch (IntrospectionException var11) {
                  throw new YAMLException(var11);
               }

               for (Class<?> var12 = param1; var12 != null; var12 = var12.getSuperclass()) {
                  for (Field var20 : var12.getDeclaredFields()) {
                     int v10 = var20.getModifiers();
                     if (!Modifier.isStatic(v10) && !Modifier.isTransient(v10)) {
                        if (Modifier.isPublic(v10)) {
                           v3.put(var20.getName(), new ReflectiveFieldInfo(var20));
                        } else {
                           v4 = true;
                        }
                     }
                  }
               }
         }

         if (v3.isEmpty() && v4) {
            throw new YAMLException("No JavaBean properties found in " + param1.getName());
         } else {
            this.propertiesByClass.put(param1, v3);
            return v3;
         }
      }
   }

    private final boolean isTransient(FeatureDescriptor param1) {
        return Boolean.TRUE.equals(param1.getValue("transient"));
    }

    public TypeToken findProperty(Class<? extends Object> param1, String param2) {
        return this.getProperty(param1, param2, this.classLoader);
    }

    public TypeToken getProperty(Class<? extends Object> param1, String param2, PropertyAccessKind param3) {
        Map<String, TypeToken> v4 = this.getProperties(param1, param3);
        TypeToken v5 = v4.get(param2);
        if (v5 == null && this.initialized) {
            v5 = new NoOpMemberHandler(param2);
        }
        if (v5 == null) {
            throw new YAMLException("Unable to find property '" + param2 + "' on class: " + param1.getName());
        }
        return v5;
    }

    public void setCacheEnabled(boolean param1) {
        if (this.cacheEnabled != param1) {
            this.cacheEnabled = param1;
            this.descriptorsByClass.clear();
        }
    }
}
