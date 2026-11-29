package com.preemptive.dasho.support.json;

import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public abstract class ObjectInstantiator {
    public abstract <T> T newInstance(Class<T> var1) throws Exception;

   public static ObjectInstantiator createInstantiator() {
      try {
         Class<?> var8 = Class.forName("sun.misc.Unsafe");
         Field var9 = var8.getDeclaredField("theUnsafe");
         var9.setAccessible(true);
         final Object var10 = var9.get(null);
         final Method v3 = var8.getMethod("allocateInstance", Class.class);
         return new ObjectInstantiator() {
            @Override
            public <T> T newInstance(Class<T> param1) throws Exception {
               checkClass(param1);
               return (T)v3.invoke(var10, param1);
            }
         };
      } catch (Exception var6) {
         try {
            Method var7 = ObjectStreamClass.class.getDeclaredMethod("getConstructorId", Class.class);
            var7.setAccessible(true);
            final Integer v1 = (Integer)var7.invoke(null, Object.class);
            final Method v2 = ObjectStreamClass.class.getDeclaredMethod("newInstance", Class.class, int.class);
            v2.setAccessible(true);
            return new ObjectInstantiator() {
               @Override
               public <T> T newInstance(Class<T> param1) throws Exception {
                  checkClass(param1);
                  return (T)v2.invoke(null, param1, v1);
               }
            };
         } catch (Exception var5) {
            try {
               final Method v0 = ObjectInputStream.class.getDeclaredMethod("newInstance", Class.class, Class.class);
               v0.setAccessible(true);
               return new ObjectInstantiator() {
                  @Override
                  public <T> T newInstance(Class<T> param1) throws Exception {
                     checkClass(param1);
                     return (T)v0.invoke(null, param1, Object.class);
                  }
               };
            } catch (Exception var4) {
               return new ObjectInstantiator() {
                  @Override
                  public <T> T newInstance(Class<T> param1) {
                     throw new UnsupportedOperationException("Cannot allocate " + param1);
                  }
               };
            }
         }
      }
   }

    public static void checkClass(Class<?> param0) {
        int v1 = param0.getModifiers();
        if (Modifier.isInterface(v1)) {
            throw new UnsupportedOperationException("Interface can't be instantiated! Interface name: " + param0.getName());
        }
        if (Modifier.isAbstract(v1)) {
            throw new UnsupportedOperationException("Abstract class can't be instantiated! Class name: " + param0.getName());
        }
    }
}
