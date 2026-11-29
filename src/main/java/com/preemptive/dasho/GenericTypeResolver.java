package com.preemptive.dasho;

import com.preemptive.dasho.TypeToken;
import java.lang.reflect.Array;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public abstract class GenericTypeResolver
extends TypeToken {
    private Type genericType;
    private boolean raw;
    private Class<?>[] parameterTypes;

    public GenericTypeResolver(String param1, Class<?> param2, Type param3) {
        super(param1, param2);
        this.genericType = param3;
        this.raw = param3 == null;
    }

    @Override
   public Class<?>[] getParameterTypes() {
      if (!this.raw) {
         if (this.genericType instanceof ParameterizedType) {
            var var6 = (ParameterizedType)this.genericType;
            var v2 = var6.getActualTypeArguments();
            if (v2.length > 0) {
               this.parameterTypes = new Class[v2.length];

               for (int v3 = 0; v3 < v2.length; v3++) {
                  if (v2[v3] instanceof Class) {
                     this.parameterTypes[v3] = (Class<?>)v2[v3];
                  } else if (v2[v3] instanceof ParameterizedType) {
                     this.parameterTypes[v3] = (Class<?>)((ParameterizedType)v2[v3]).getRawType();
                  } else {
                     if (!(v2[v3] instanceof GenericArrayType)) {
                        this.parameterTypes = null;
                        break;
                     }

                     var v4 = ((GenericArrayType)v2[v3]).getGenericComponentType();
                     if (!(v4 instanceof Class)) {
                        this.parameterTypes = null;
                        break;
                     }

                     this.parameterTypes[v3] = Array.newInstance((Class<?>)v4, 0).getClass();
                  }
               }
            }
         } else if (this.genericType instanceof GenericArrayType) {
            var v1 = ((GenericArrayType)this.genericType).getGenericComponentType();
            if (v1 instanceof Class) {
               this.parameterTypes = new Class[]{(Class)v1};
            }
         } else if (this.genericType instanceof Class) {
            var var5 = (Class)this.genericType;
            if (var5.isArray()) {
               this.parameterTypes = new Class[1];
               this.parameterTypes[0] = this.getTargetClass().getComponentType();
            }
         }

         this.raw = true;
      }

      return this.parameterTypes;
   }
}

