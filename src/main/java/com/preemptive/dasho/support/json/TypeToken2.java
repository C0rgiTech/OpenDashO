package com.preemptive.dasho.support.json;

import com.preemptive.dasho.support.validation.Preconditions6;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Properties;

public final class TypeToken2 {
    public static final Type[] EMPTY_TYPE_ARRAY = new Type[0];

    public static ParameterizedType createParameterizedType(Type param0, Type param1, Type ... param2) {
        return new ParameterizedTypeImpl(param0, param1, param2);
    }

    public static GenericArrayType arrayOf(Type param0) {
        return new GenericArrayTypeImpl(param0);
    }

    public static WildcardType supertypeOf(Type param0) {
        Type[] v1;
        if (param0 instanceof WildcardType) {
            v1 = ((WildcardType)param0).getUpperBounds();
            return new WildcardTypeImpl(v1, EMPTY_TYPE_ARRAY);
        }
        v1 = new Type[]{param0};
        return new WildcardTypeImpl(v1, EMPTY_TYPE_ARRAY);
    }

    public static WildcardType subtypeOf(Type param0) {
        Type[] v1;
        if (param0 instanceof WildcardType) {
            v1 = ((WildcardType)param0).getLowerBounds();
            return new WildcardTypeImpl(new Type[]{Object.class}, v1);
        }
        v1 = new Type[]{param0};
        return new WildcardTypeImpl(new Type[]{Object.class}, v1);
    }

    public static Type wrap(Type param0) {
        if (!(param0 instanceof Class)) {
            if (param0 instanceof ParameterizedType) {
                ParameterizedType v1 = (ParameterizedType)param0;
                return new ParameterizedTypeImpl(v1.getOwnerType(), v1.getRawType(), v1.getActualTypeArguments());
            }
        } else {
            Type type;
            Class v1 = (Class)param0;
            if (v1.isArray()) {
                type = new GenericArrayTypeImpl(TypeToken2.wrap(v1.getComponentType()));
                return type;
            }
            type = v1;
            return type;
        }
        if (!(param0 instanceof GenericArrayType)) {
            if (!(param0 instanceof WildcardType)) return param0;
            WildcardType v1 = (WildcardType)param0;
            return new WildcardTypeImpl(v1.getUpperBounds(), v1.getLowerBounds());
        }
        GenericArrayType v1 = (GenericArrayType)param0;
        return new GenericArrayTypeImpl(v1.getGenericComponentType());
    }

    public static Class<?> getRawType(Type param0) {
        if (param0 instanceof Class) {
            return (Class)param0;
        }
        if (param0 instanceof ParameterizedType) {
            ParameterizedType v1 = (ParameterizedType)param0;
            Type v2 = v1.getRawType();
            Preconditions6.checkArgument(v2 instanceof Class);
            return (Class)v2;
        }
        if (param0 instanceof GenericArrayType) {
            Type v1 = ((GenericArrayType)param0).getGenericComponentType();
            return Array.newInstance(TypeToken2.getRawType(v1), 0).getClass();
        }
        if (param0 instanceof TypeVariable) {
            return Object.class;
        }
        if (param0 instanceof WildcardType) {
            return TypeToken2.getRawType(((WildcardType)param0).getUpperBounds()[0]);
        }
        String v1 = param0 == null ? "null" : param0.getClass().getName();
        throw new IllegalArgumentException("Expected a Class, ParameterizedType, or GenericArrayType, but <" + param0 + "> is of type " + v1);
    }

    public static boolean equals(Object param0, Object param1) {
        if (param0 == param1) return true;
        if (param0 == null) return false;
        if (!param0.equals(param1)) return false;
        return true;
    }

    public static boolean isAssignable(Type param0, Type param1) {
        if (param0 == param1) {
            return true;
        }
        if (param0 instanceof Class) {
            return param0.equals(param1);
        }
        if (param0 instanceof ParameterizedType) {
            if (!(param1 instanceof ParameterizedType)) {
                return false;
            }
            ParameterizedType v2 = (ParameterizedType)param0;
            ParameterizedType v3 = (ParameterizedType)param1;
            if (!TypeToken2.equals(v2.getOwnerType(), v3.getOwnerType())) return false;
            if (!v2.getRawType().equals(v3.getRawType())) return false;
            if (Arrays.equals(v2.getActualTypeArguments(), v3.getActualTypeArguments())) return true;
            return false;
        }
        if (param0 instanceof GenericArrayType) {
            if (!(param1 instanceof GenericArrayType)) return false;
            GenericArrayType v2 = (GenericArrayType)param0;
            GenericArrayType v3 = (GenericArrayType)param1;
            return TypeToken2.isAssignable(v2.getGenericComponentType(), v3.getGenericComponentType());
        }
        if (param0 instanceof WildcardType) {
            if (!(param1 instanceof WildcardType)) {
                return false;
            }
        } else {
            if (!(param0 instanceof TypeVariable)) return false;
            if (!(param1 instanceof TypeVariable)) {
                return false;
            }
            TypeVariable v2 = (TypeVariable)param0;
            TypeVariable v3 = (TypeVariable)param1;
            if (v2.getGenericDeclaration() != v3.getGenericDeclaration()) return false;
            if (v2.getName().equals(v3.getName())) return true;
            return false;
        }
        WildcardType v2 = (WildcardType)param0;
        WildcardType v3 = (WildcardType)param1;
        if (!Arrays.equals(v2.getUpperBounds(), v3.getUpperBounds())) return false;
        if (!Arrays.equals(v2.getLowerBounds(), v3.getLowerBounds())) return false;
        return true;
    }

    public static int hashCode(Object param0) {
        if (param0 == null) return 0;
        int n = param0.hashCode();
        return n;
    }

    public static String typeToString(Type param0) {
        return param0 instanceof Class ? ((Class)param0).getName() : param0.toString();
    }

    public static Type getSupertype(Type param0, Class<?> param1, Class<?> param2) {
        if (param2 == param1) {
            return param0;
        }
        if (param2.isInterface()) {
            Class<?>[] v4 = ((Class)param1).getInterfaces();
            for (int v5 = 0; v5 < v4.length; ++v5) {
                if (v4[v5] == param2) {
                    return ((Class)param1).getGenericInterfaces()[v5];
                }
                if (!param2.isAssignableFrom(v4[v5])) continue;
                return TypeToken2.getSupertype(((Class)param1).getGenericInterfaces()[v5], v4[v5], param2);
            }
            return param2;
        }
        Class<?> v3 = param1.getSuperclass();
        if (v3 == param2) {
            return param1.getGenericSuperclass();
        }
        if (param2.isAssignableFrom(v3)) {
            return TypeToken2.getSupertype(param1.getGenericSuperclass(), v3, param2);
        }
        return param2;
    }

    public static Type resolveSupertype(Type param0, Class<?> param1, Class<?> param2) {
        if (param0 instanceof WildcardType) {
            param0 = ((WildcardType)param0).getUpperBounds()[0];
        }
        Preconditions6.checkArgument(param2.isAssignableFrom(param1));
        return TypeToken2.resolveType(param0, param1, TypeToken2.getSupertype(param0, param1, param2));
    }

    public static Type canonicalize(Type param0) {
        Class<?> clazz;
        if (param0 instanceof GenericArrayType) {
            clazz = (Class<?>)((GenericArrayType)param0).getGenericComponentType();
            return clazz;
        }
        clazz = ((Class)param0).getComponentType();
        return clazz;
    }

    public static Type getComponentType(Type param0, Class<?> param1) {
        Type v2 = TypeToken2.resolveSupertype(param0, param1, Collection.class);
        if (v2 instanceof WildcardType) {
            v2 = ((WildcardType)v2).getUpperBounds()[0];
        }
        if (!(v2 instanceof ParameterizedType)) {
            return Object.class;
        }
        return ((ParameterizedType)v2).getActualTypeArguments()[0];
    }

    public static Type[] getGenericInterfaces(Type param0, Class<?> param1) {
        if (param0 == Properties.class) {
            return new Type[]{String.class, String.class};
        }
        Type v2 = TypeToken2.resolveSupertype(param0, param1, Map.class);
        if (!(v2 instanceof ParameterizedType)) {
            return new Type[]{Object.class, Object.class};
        }
        ParameterizedType v3 = (ParameterizedType)v2;
        return v3.getActualTypeArguments();
    }

    public static Type resolveType(Type param0, Class<?> param1, Type param2) {
        return TypeToken2.resolveTypeArgs(param0, param1, param2, new HashMap());
    }

   private static Type resolveTypeArgs(Type param0, Class<?> param1, Type param2, Map<TypeVariable<?>, Type> param3) {
      Object v4 = null;

      while (true) {
         if (param2 instanceof TypeVariable) {
            var v5 = (TypeVariable)param2;
            var v6 = (Type)param3.get(v5);
            if (v6 != null) {
               return v6 == void.class ? param2 : v6;
            }

            param3.put(v5, void.class);
            if (v4 == null) {
               v4 = v5;
            }

            param2 = resolveTypeVariable(param0, param1, v5);
            if (param2 != v5) {
               continue;
            }
         } else if (param2 instanceof Class && ((Class)param2).isArray()) {
            var var16 = (Class)param2;
            var var20 = var16.getComponentType();
            var var23 = resolveTypeArgs(param0, param1, var20, param3);
            param2 = (Type)(equals(var20, var23) ? var16 : arrayOf(var23));
         } else if (param2 instanceof GenericArrayType) {
            var var13 = (GenericArrayType)param2;
            var var17 = var13.getGenericComponentType();
            var v7 = resolveTypeArgs(param0, param1, var17, param3);
            param2 = equals(var17, v7) ? var13 : arrayOf(v7);
         } else if (param2 instanceof ParameterizedType) {
            var var14 = (ParameterizedType)param2;
            var var18 = var14.getOwnerType();
            var var21 = resolveTypeArgs(param0, param1, var18, param3);
            boolean v8 = !equals(var21, var18);
            var v9 = var14.getActualTypeArguments();
            int v10 = 0;

            for (int v11 = v9.length; v10 < v11; v10++) {
               var v12 = resolveTypeArgs(param0, param1, v9[v10], param3);
               if (!equals(v12, v9[v10])) {
                  if (!v8) {
                     v9 = (Type[])v9.clone();
                     v8 = true;
                  }

                  v9[v10] = v12;
               }
            }

            param2 = v8 ? createParameterizedType(var21, var14.getRawType(), v9) : var14;
         } else {
            label82:
            if (param2 instanceof WildcardType) {
               var var15 = (WildcardType)param2;
               var var19 = var15.getLowerBounds();
               var var22 = var15.getUpperBounds();
               if (var19.length == 1) {
                java.lang.reflect.Type var24 = resolveTypeArgs(param0, param1, var19[0], param3);
                  if (var24 != var19[0]) {
                     param2 = subtypeOf(var24);
                     break label82;
                  }
               } else if (var22.length == 1) {
                java.lang.reflect.Type var25 = resolveTypeArgs(param0, param1, var22[0], param3);
                  if (var25 != var22[0]) {
                     param2 = supertypeOf(var25);
                     break label82;
                  }
               }

               param2 = var15;
            }
         }

         if (v4 != null) {
            param3.put((java.lang.reflect.TypeVariable<?>)v4, param2);
         }

         return param2;
      }
   }

    public static Type resolveTypeVariable(Type param0, Class<?> param1, TypeVariable<?> param2) {
        Class<?> v3 = TypeToken2.getRawTypeOfVariable(param2);
        if (v3 == null) {
            return param2;
        }
        Type v4 = TypeToken2.getSupertype(param0, param1, v3);
        if (v4 instanceof ParameterizedType) {
            int v5 = TypeToken2.indexOf(v3.getTypeParameters(), param2);
            return ((ParameterizedType)v4).getActualTypeArguments()[v5];
        }
        return param2;
    }

    private static int indexOf(Object[] param0, Object param1) {
        int v2 = 0;
        int v3 = param0.length;
        while (true) {
            if (v2 >= v3) {
                throw new NoSuchElementException();
            }
            if (param1.equals(param0[v2])) {
                return v2;
            }
            ++v2;
        }
    }

    private static Class<?> getRawTypeOfVariable(TypeVariable<?> param0) {
        var v1 = param0.getGenericDeclaration();
        if (!(v1 instanceof Class)) return null;
        Class clazz = (Class)v1;
        return clazz;
    }

    public static void checkNotPrimitive(Type param0) {
        Preconditions6.checkArgument(!(param0 instanceof Class) || !((Class)param0).isPrimitive());
    }

    private static final class WildcardTypeImpl
    implements WildcardType,
    Serializable {
        private final Type lowerBounds;
        private final Type upperBounds;
        private static final long serialVersionUID = 0L;

        public WildcardTypeImpl(Type[] param1, Type[] param2) {
            Preconditions6.checkArgument(param2.length <= 1);
            Preconditions6.checkArgument(param1.length == 1);
            if (param2.length != 1) {
                Preconditions6.checkNotNull(param1[0]);
                TypeToken2.checkNotPrimitive(param1[0]);
                this.upperBounds = null;
                this.lowerBounds = TypeToken2.wrap(param1[0]);
                return;
            }
            Preconditions6.checkNotNull(param2[0]);
            TypeToken2.checkNotPrimitive(param2[0]);
            Preconditions6.checkArgument(param1[0] == Object.class);
            this.upperBounds = TypeToken2.wrap(param2[0]);
            this.lowerBounds = Object.class;
        }

        @Override
        public Type[] getUpperBounds() {
            return new Type[]{this.lowerBounds};
        }

        @Override
        public Type[] getLowerBounds() {
            Type[] typeArray;
            if (this.upperBounds != null) {
                Type[] typeArray2 = new Type[1];
                typeArray = typeArray2;
                typeArray2[0] = this.upperBounds;
                return typeArray;
            }
            typeArray = EMPTY_TYPE_ARRAY;
            return typeArray;
        }

        public boolean equals(Object param1) {
            if (!(param1 instanceof WildcardType)) return false;
            if (!TypeToken2.isAssignable(this, (WildcardType)param1)) return false;
            return true;
        }

        public int hashCode() {
            int n;
            if (this.upperBounds != null) {
                n = 31 + this.upperBounds.hashCode();
                return n ^ 31 + this.lowerBounds.hashCode();
            }
            n = 1;
            return n ^ 31 + this.lowerBounds.hashCode();
        }

        public String toString() {
            if (this.upperBounds != null) {
                return "? super " + TypeToken2.typeToString(this.upperBounds);
            }
            if (this.lowerBounds != Object.class) {
                return "? extends " + TypeToken2.typeToString(this.lowerBounds);
            }
            return "?";
        }
    }

    private static final class GenericArrayTypeImpl
    implements GenericArrayType,
    Serializable {
        private final Type componentType;
        private static final long serialVersionUID = 0L;

        public GenericArrayTypeImpl(Type param1) {
            this.componentType = TypeToken2.wrap(param1);
        }

        @Override
        public Type getGenericComponentType() {
            return this.componentType;
        }

        public boolean equals(Object param1) {
            if (!(param1 instanceof GenericArrayType)) return false;
            if (!TypeToken2.isAssignable(this, (GenericArrayType)param1)) return false;
            return true;
        }

        public int hashCode() {
            return this.componentType.hashCode();
        }

        public String toString() {
            return TypeToken2.typeToString(this.componentType) + "[]";
        }
    }

    private static final class ParameterizedTypeImpl
    implements ParameterizedType,
    Serializable {
        private final Type rawType;
        private final Type ownerType;
        private final Type[] typeArguments;
        private static final long serialVersionUID = 0L;

        public ParameterizedTypeImpl(Type param1, Type param2, Type ... param3) {
            int v5;
            if (param2 instanceof Class) {
                Class v4 = (Class)param2;
                v5 = !Modifier.isStatic(v4.getModifiers()) && v4.getEnclosingClass() != null ? 0 : 1;
                Preconditions6.checkArgument(param1 != null || v5 != 0);
            }
            this.rawType = param1 == null ? null : TypeToken2.wrap(param1);
            this.ownerType = TypeToken2.wrap(param2);
            this.typeArguments = (Type[])param3.clone();
            int v4 = 0;
            v5 = this.typeArguments.length;
            while (v4 < v5) {
                Preconditions6.checkNotNull(this.typeArguments[v4]);
                TypeToken2.checkNotPrimitive(this.typeArguments[v4]);
                this.typeArguments[v4] = TypeToken2.wrap(this.typeArguments[v4]);
                ++v4;
            }
            return;
        }

        @Override
        public Type[] getActualTypeArguments() {
            return (Type[])this.typeArguments.clone();
        }

        @Override
        public Type getRawType() {
            return this.ownerType;
        }

        @Override
        public Type getOwnerType() {
            return this.rawType;
        }

        public boolean equals(Object param1) {
            if (!(param1 instanceof ParameterizedType)) return false;
            if (!TypeToken2.isAssignable(this, (ParameterizedType)param1)) return false;
            return true;
        }

        public int hashCode() {
            return Arrays.hashCode(this.typeArguments) ^ this.ownerType.hashCode() ^ TypeToken2.hashCode(this.rawType);
        }

        public String toString() {
            int v1 = this.typeArguments.length;
            if (v1 == 0) {
                return TypeToken2.typeToString(this.ownerType);
            }
            StringBuilder v2 = new StringBuilder(30 * (v1 + 1));
            v2.append(TypeToken2.typeToString(this.ownerType)).append("<").append(TypeToken2.typeToString(this.typeArguments[0]));
            int v3 = 1;
            while (v3 < v1) {
                v2.append(", ").append(TypeToken2.typeToString(this.typeArguments[v3]));
                ++v3;
            }
            return v2.append(">").toString();
        }
    }
}
