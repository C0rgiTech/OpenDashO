package com.preemptive.dasho;

import com.preemptive.dasho.HttpGeneratorStub;
import com.preemptive.dasho.InstanceCreator;
import com.preemptive.dasho.LazySupplier;
import com.preemptive.dasho.LinkedTreeMap;
import com.preemptive.dasho.ObjectInstantiator;
import com.preemptive.dasho.ReflectionAccessor;
import com.preemptive.dasho.TypeToken3;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public final class TypeFactory {
    private final Map<Type, InstanceCreator<?>> providerCache;
    private final ReflectionAccessor annotationStrategy = ReflectionAccessor.getInstance();

    public TypeFactory(Map<Type, InstanceCreator<?>> param1) {
        this.providerCache = param1;
    }

    public <T> LazySupplier<T> createFromAnnotation(TypeToken3<T> param1) {
        final Type v2 = param1.getType();
        Class<T> v3 = (Class<T>)param1.getRawType();
        final InstanceCreator<?> v4 = this.providerCache.get(v2);
        if (v4 != null) {
            return new LazySupplier<T>(){

                public T get() {
                    return (T)v4.createInstance(v2);
                }
            };
        }
        final InstanceCreator<?> v5 = this.providerCache.get(v3);
        if (v5 != null) {
            return new LazySupplier<T>(){

                public T get() {
                    return (T)v5.createInstance(v2);
                }
            };
        }
        LazySupplier<T> v6 = this.createForClass(v3);
        if (v6 != null) {
            return v6;
        }
        LazySupplier<T> v7 = this.createForType(v2, v3);
        if (v7 != null) {
            return v7;
        }
        return this.createProviderForType(v2, v3);
    }

    private final <T> LazySupplier<T> createForClass(Class<? super T> param1) {
        try {
            final Constructor<T> v2 = (Constructor<T>)param1.getDeclaredConstructor(new Class[0]);
            if (!v2.isAccessible()) {
                this.annotationStrategy.makeAccessible(v2);
            }
            return new LazySupplier<T>(){

                public T get() {
                    try {
                        Object v1 = null;
                        var t = v2.newInstance(null);
                        return t;
                    }
                    catch (InstantiationException v1) {
                        throw new RuntimeException("Failed to invoke " + v2 + " with no args", v1);
                    }
                    catch (InvocationTargetException v1) {
                        throw new RuntimeException("Failed to invoke " + v2 + " with no args", v1.getTargetException());
                    }
                    catch (IllegalAccessException v1) {
                        throw new AssertionError((Object)v1);
                    }
                }
            };
        }
        catch (NoSuchMethodException noSuchMethodException) {
            return null;
        }
    }

    private final <T> LazySupplier<T> createForType(final Type param1, Class<? super T> param2) {
        if (Collection.class.isAssignableFrom(param2)) {
            if (SortedSet.class.isAssignableFrom(param2)) {
                return new LazySupplier<T>(){

                    public T get() {
                        return (T)new TreeSet();
                    }
                };
            }
            if (EnumSet.class.isAssignableFrom(param2)) {
                return new LazySupplier<T>(){

                    public T get() {
                        if (param1 instanceof ParameterizedType) {
                            Type v1 = ((ParameterizedType)param1).getActualTypeArguments()[0];
                            if (v1 instanceof Class) {
                                return (T)EnumSet.noneOf((Class)v1);
                            }
                            throw new HttpGeneratorStub("Invalid EnumSet type: " + param1.toString());
                        }
                        throw new HttpGeneratorStub("Invalid EnumSet type: " + param1.toString());
                    }
                };
            }
            if (Set.class.isAssignableFrom(param2)) {
                return new LazySupplier<T>(){

                    public T get() {
                        return (T)new LinkedHashSet();
                    }
                };
            }
            if (Queue.class.isAssignableFrom(param2)) {
                return new LazySupplier<T>(){

                    public T get() {
                        return (T)new ArrayDeque();
                    }
                };
            }
            return new LazySupplier<T>(){

                public T get() {
                    return (T)new ArrayList();
                }
            };
        }
        if (!Map.class.isAssignableFrom(param2)) {
            return null;
        }
        if (ConcurrentNavigableMap.class.isAssignableFrom(param2)) {
            return new LazySupplier<T>(){

                public T get() {
                    return (T)new ConcurrentSkipListMap();
                }
            };
        }
        if (ConcurrentMap.class.isAssignableFrom(param2)) {
            return new LazySupplier<T>(){

                public T get() {
                    return (T)new ConcurrentHashMap();
                }
            };
        }
        if (SortedMap.class.isAssignableFrom(param2)) {
            return new LazySupplier<T>(){

                public T get() {
                    return (T)new TreeMap();
                }
            };
        }
        if (!(param1 instanceof ParameterizedType) || String.class.isAssignableFrom(TypeToken3.createo2(((ParameterizedType)param1).getActualTypeArguments()[0]).getRawType())) {
            return new LazySupplier<T>(){

                public T get() {
                    return (T)new LinkedTreeMap();
                }
            };
        }
        return new LazySupplier<T>(){

            public T get() {
                return (T)new LinkedHashMap();
            }
        };
    }

    private final <T> LazySupplier<T> createProviderForType(final Type param1, final Class<? super T> param2) {
        return new LazySupplier<T>(){
            private final ObjectInstantiator PROVIDER_ARGS = ObjectInstantiator.createInstantiator();

            public T get() {
                T t;
                try {
                    Object v1;
                    t = (T)(v1 = this.PROVIDER_ARGS.newInstance(param2));
                }
                catch (Exception v1) {
                    throw new RuntimeException("Unable to invoke no-args constructor for " + param1 + ". Registering an InstanceCreator with Gson for this type may fix this problem.", v1);
                }
                return t;
            }
        };
    }

    public String toString() {
        return this.providerCache.toString();
    }
}

