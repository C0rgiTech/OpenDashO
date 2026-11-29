package com.preemptive.dasho.support.io;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.lang.reflect.Proxy;

public class ContextClassLoaderObjectInputStream
extends ObjectInputStream {
    private ThreadLocal<ClassLoader> contextClassLoader = new LoaderHolder();

    public ContextClassLoaderObjectInputStream() throws IOException {
    }

    public Object readWithClassLoader(ClassLoader param1) throws IOException, ClassNotFoundException {
        Object v2;
        try {
            this.contextClassLoader.set(param1);
            v2 = this.readObject();
        }
        finally {
            this.contextClassLoader.set(LoaderHolder.FALLBACK_CLASS_LOADER);
        }
        return v2;
    }

    @Override
    public Class<?> resolveClass(ObjectStreamClass param1) throws IOException, ClassNotFoundException {
        try {
            ClassLoader v2 = this.contextClassLoader.get();
            if (LoaderHolder.FALLBACK_CLASS_LOADER == v2) {
                v2 = Thread.currentThread().getContextClassLoader();
            }
            return Class.forName(param1.getName(), false, v2);
        }
        catch (ClassNotFoundException classNotFoundException) {
            return super.resolveClass(param1);
        }
    }

    @Override
   public Class<?> resolveProxyClass(String[] param1) throws IOException, ClassNotFoundException {
      var v2 = Thread.currentThread().getContextClassLoader();
      ClassLoader v3 = null;
      boolean v4 = false;
      var v5 = new Class[param1.length];

      for (int v6 = 0; v6 < param1.length; v6++) {
         var v7 = Class.forName(param1[v6], false, v2);
         if ((v7.getModifiers() & 1) == 0) {
            if (v4) {
               if (v3 != v7.getClassLoader()) {
                  throw new IllegalAccessError("conflicting non-public interface class loaders");
               }
            } else {
               v3 = v7.getClassLoader();
               v4 = true;
            }
         }

         v5[v6] = v7;
      }

      try {
         return Proxy.getProxyClass(v4 ? v3 : v2, v5);
      } catch (IllegalArgumentException var8) {
         throw new ClassNotFoundException(null, var8);
      }
   }

    protected static class LoaderHolder
    extends ThreadLocal<ClassLoader> {
        public static final ClassLoader FALLBACK_CLASS_LOADER = new ClassLoader(){};

        @Override
        public ClassLoader initialValue() {
            return FALLBACK_CLASS_LOADER;
        }
    }
}
