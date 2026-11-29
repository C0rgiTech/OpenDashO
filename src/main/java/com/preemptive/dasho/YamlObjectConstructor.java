package com.preemptive.dasho;

import com.preemptive.dasho.DuplicateKeyException;
import com.preemptive.dasho.NodeTuple;
import com.preemptive.dasho.NodeValueHolder;
import com.preemptive.dasho.TypeToken;
import com.preemptive.dasho.YamlConstructorOptions;
import com.preemptive.dasho.YamlNodeKind;
import com.preemptive.dasho.YamlScalarNodeView;
import com.preemptive.dasho.YamlSequenceNodeView;
import com.preemptive.dasho.YamlTypeDescription;
import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.yaml.snakeyaml.constructor.AbstractConstruct;
import org.yaml.snakeyaml.constructor.Construct;
import org.yaml.snakeyaml.constructor.ConstructYamlFloat;
import org.yaml.snakeyaml.constructor.ConstructYamlTimestamp;
import org.yaml.snakeyaml.constructor.ConstructorException;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.Tags;

public class YamlObjectConstructor
extends SafeConstructor {
    public YamlObjectConstructor() {
        this(Object.class);
    }

    public YamlObjectConstructor(Class<? extends Object> param1) {
        this(new YamlTypeDescription(YamlObjectConstructor.requireRootClass(param1)));
    }

    private static Class<? extends Object> requireRootClass(Class<? extends Object> param0) {
        if (param0 == null) {
            throw new NullPointerException("Root class must be provided.");
        }
        return param0;
    }

    public YamlObjectConstructor(YamlTypeDescription param1) {
        this(param1, null, new YamlConstructorOptions());
    }

    public YamlObjectConstructor(YamlTypeDescription param1, Collection<YamlTypeDescription> param2, YamlConstructorOptions param3) {
        super(param3);
        if (param1 == null) {
            throw new NullPointerException("Root type must be provided.");
        }
        this.constructorsByTag.put(null, new ConstructObject());
        if (!Object.class.equals(param1.getType())) {
            this.defaultTag = new Tags(param1.getType());
        }
        this.constructorsByNodeId.put(YamlNodeKind.scalar, new ConstructScalar());
        this.constructorsByNodeId.put(YamlNodeKind.mapping, new ConstructMapping());
        this.constructorsByNodeId.put(YamlNodeKind.sequence, new ConstructSequence());
        this.addTypeDescription(param1);
        if (param2 != null) {
            for (YamlTypeDescription v5 : param2) {
                this.addTypeDescription(v5);
            }
        }
    }

    public Class<?> getClassForNode(Node param1) {
        Class<?> v4;
        Class v2 = (Class)this.classesByTag.get(param1.getTag());
        if (v2 != null) {
            return v2;
        }
        String v3 = param1.getTag().getClassName();
        try {
            v4 = this.loadClass(v3);
        }
        catch (ClassNotFoundException classNotFoundException) {
            throw new YAMLException("Class not found: " + v3);
        }
        this.classesByTag.put(param1.getTag(), v4);
        return v4;
    }

    public Class<?> loadClass(String param1) throws ClassNotFoundException {
        Class<?> clazz;
        try {
            clazz = Class.forName(param1, true, Thread.currentThread().getContextClassLoader());
        }
        catch (ClassNotFoundException classNotFoundException) {
            return Class.forName(param1);
        }
        return clazz;
    }

    protected class ConstructSequence
    implements Construct {

        public ConstructSequence() {
        }
        @Override
      public Object construct(Node param1) {
         var v2 = (NodeValueHolder)param1;
         if (Map.class.isAssignableFrom(param1.getType())) {
            return param1.isTwoStepsResolving() ? YamlObjectConstructor.this.createMap(v2) : YamlObjectConstructor.this.constructMapping(v2);
         } else if (Collection.class.isAssignableFrom(param1.getType())) {
            return param1.isTwoStepsResolving() ? YamlObjectConstructor.this.createSet(v2) : YamlObjectConstructor.this.constructSetFromMap(v2);
         } else {
            var v3 = YamlObjectConstructor.this.constructUntypedObject(v2);
            return param1.isTwoStepsResolving() ? v3 : new ConstructMapping().fillMap(v2, v3);
         }
      }

        private final Class<? extends Object> boxedType(Class<?> param1) {
            if (!param1.isPrimitive()) {
                return param1;
            }
            if (param1 == Integer.TYPE) {
                return Integer.class;
            }
            if (param1 == Float.TYPE) {
                return Float.class;
            }
            if (param1 == Double.TYPE) {
                return Double.class;
            }
            if (param1 == Boolean.TYPE) {
                return Boolean.class;
            }
            if (param1 == Long.TYPE) {
                return Long.class;
            }
            if (param1 == Character.TYPE) {
                return Character.class;
            }
            if (param1 == Short.TYPE) {
                return Short.class;
            }
            if (param1 == Byte.TYPE) {
                return Byte.class;
            }
            throw new YAMLException("Unexpected primitive " + param1);
        }

        @Override
        public void constructSecondStep(Node param1, Object param2) {
            YamlSequenceNodeView v3 = (YamlSequenceNodeView)param1;
            if (List.class.isAssignableFrom(param1.getType())) {
                List v4 = (List)param2;
                YamlObjectConstructor.this.fillCollection(v3, v4);
                return;
            }
            if (!param1.getType().isArray()) throw new YAMLException("Immutable objects cannot be recursive.");
            YamlObjectConstructor.this.fillArray(v3, param2);
        }
    }

    protected class ConstructScalar
    extends AbstractConstruct {

        public ConstructScalar() {
        }
        /*
         * Exception decompiling
         */
        @Override
        public Object construct(Node param1) {
            YamlScalarNodeView v2 = (YamlScalarNodeView)param1;
            Class v3 = param1.getType();
            try {
                return YamlObjectConstructor.this.createInstance(v3, v2, false);
            }
            catch (InstantiationException v17) {
                Object v4;
                if (!v3.isPrimitive() && v3 != String.class && !Number.class.isAssignableFrom(v3) && v3 != Boolean.class && !Date.class.isAssignableFrom(v3) && v3 != Character.class && v3 != BigInteger.class && v3 != BigDecimal.class && !Enum.class.isAssignableFrom(v3) && !Tags.BINARY.equals(param1.getTag()) && !Calendar.class.isAssignableFrom(v3) && v3 != UUID.class) {
                    Constructor[] v5 = v3.getDeclaredConstructors();
                    int v6 = 0;
                    Constructor v7 = null;
                    for (Constructor v11 : v5) {
                        if (v11.getParameterTypes().length != 1) continue;
                        ++v6;
                        v7 = v11;
                    }
                    if (v7 == null) {
                        try {
                            return YamlObjectConstructor.this.createInstance(v3, v2, false);
                        }
                        catch (InstantiationException v14) {
                            throw new YAMLException("No single argument constructor found for " + v3 + " : " + v14.getMessage());
                        }
                    }
                    Object v18;
                    if (v6 == 1) {
                        v18 = this.constructStandard(v7.getParameterTypes()[0], v2);
                    }
                    else {
                        v18 = YamlObjectConstructor.this.getScalarValue(v2);
                        try {
                            v7 = v3.getDeclaredConstructor(String.class);
                        }
                        catch (Exception v16) {
                            throw new YAMLException("Can't construct a java object for scalar " + param1.getTag() + "; No String constructor found. Exception=" + v16.getMessage(), v16);
                        }
                    }
                    try {
                        v7.setAccessible(true);
                        v4 = v7.newInstance(v18);
                    }
                    catch (Exception v15) {
                        throw new ConstructorException(null, null, "Can't construct a java object for scalar " + param1.getTag() + "; exception=" + v15.getMessage(), param1.getStartMark(), v15);
                    }
                }
                else {
                    v4 = this.constructStandard(v3, v2);
                }
                return v4;
            }
        }

        private final Object constructStandard(Class param1, YamlScalarNodeView param2) {
            block19: {
                block17: {
                    Object v4;
                    block18: {
                        if (param1 == String.class) {
                            Construct v3 = (Construct)YamlObjectConstructor.this.constructorsByTag.get(Tags.STR);
                            return v3.construct(param2);
                        }
                        if (param1 == Boolean.class || param1 == Boolean.TYPE) {
                            Construct v3 = (Construct)YamlObjectConstructor.this.constructorsByTag.get(Tags.BOOL);
                            return v3.construct(param2);
                        }
                        if (param1 == Character.class || param1 == Character.TYPE) break block17;
                        if (Date.class.isAssignableFrom(param1)) {
                            Construct v3 = (Construct)YamlObjectConstructor.this.constructorsByTag.get(Tags.TIMESTAMP);
                            Date v5 = (Date)v3.construct(param2);
                            if (param1 == Date.class) {
                                return v5;
                            }
                            try {
                                Constructor v6 = param1.getConstructor(Long.TYPE);
                                return v6.newInstance(v5.getTime());
                            }
                            catch (Exception exception) {
                                throw new YAMLException("Cannot construct: '" + param1 + "'");
                            }
                        }
                        if (param1 == Float.class || param1 == Double.class || param1 == Float.TYPE || param1 == Double.TYPE || param1 == BigDecimal.class) break block18;
                        if (param1 == Byte.class || param1 == Short.class || param1 == Integer.class || param1 == Long.class || param1 == BigInteger.class || param1 == Byte.TYPE || param1 == Short.TYPE || param1 == Integer.TYPE || param1 == Long.TYPE) {
                            Construct v3 = (Construct)YamlObjectConstructor.this.constructorsByTag.get(Tags.INT);
                            v4 = v3.construct(param2);
                            if (param1 == Byte.class) return Byte.valueOf(v4.toString());
                            if (param1 == Byte.TYPE) {
                                return Byte.valueOf(v4.toString());
                            }
                            if (param1 == Short.class) return Short.valueOf(v4.toString());
                            if (param1 == Short.TYPE) {
                                return Short.valueOf(v4.toString());
                            }
                            if (param1 == Integer.class) return Integer.parseInt(v4.toString());
                            if (param1 != Integer.TYPE) {
                                if (param1 == Long.class) return Long.valueOf(v4.toString());
                                if (param1 == Long.TYPE) return Long.valueOf(v4.toString());
                                return new BigInteger(v4.toString());
                            }
                            return Integer.parseInt(v4.toString());
                        }
                        if (!Enum.class.isAssignableFrom(param1)) break block19;
                        String v3 = param2.getValue();
                        try {
                            return Enum.valueOf(param1, v3);
                        }
                        catch (RuntimeException v6) {
                            throw v6;
                        }
                        catch (Exception exception) {
                            throw new YAMLException("Unable to find enum value '" + v3 + "' for enum class: " + param1.getName());
                        }
                    }
                    if (param1 == BigDecimal.class) {
                        return new BigDecimal(param2.getValue());
                    }
                    Construct v3 = (Construct)YamlObjectConstructor.this.constructorsByTag.get(Tags.FLOAT);
                    v4 = v3.construct(param2);
                    if (param1 == Float.class) return Float.valueOf(((Double)v4).floatValue());
                    if (param1 != Float.TYPE) return v4;
                    return Float.valueOf(((Double)v4).floatValue());
                }
                Construct v3 = (Construct)YamlObjectConstructor.this.constructorsByTag.get(Tags.STR);
                String v5 = (String)v3.construct(param2);
                if (v5.length() == 0) {
                    return null;
                }
                if (v5.length() != 1) throw new YAMLException("Invalid node Character: '" + v5 + "'; length: " + v5.length());
                return Character.valueOf(v5.charAt(0));
            }
            if (Calendar.class.isAssignableFrom(param1)) {
                ConstructYamlTimestamp v3 = new ConstructYamlTimestamp();
                v3.construct(param2);
                return v3.getCalendar();
            }
            if (Number.class.isAssignableFrom(param1)) {
                ConstructYamlFloat v3 = new ConstructYamlFloat(YamlObjectConstructor.this);
                return v3.construct(param2);
            }
            if (UUID.class == param1) return UUID.fromString(param2.getValue());
            if (!YamlObjectConstructor.this.constructorsByTag.containsKey(param2.getTag())) throw new YAMLException("Unsupported class: " + param1);
            return ((Construct)YamlObjectConstructor.this.constructorsByTag.get(param2.getTag())).construct(param2);
        }
    }

    protected class ConstructObject
    implements Construct {

        public ConstructObject() {
        }
        private final Construct getConstructor(Node param1) {
            Class<?> v2 = YamlObjectConstructor.this.getClassForNode(param1);
            param1.setType(v2);
            Construct v3 = (Construct)YamlObjectConstructor.this.constructorsByNodeId.get((Object)param1.getNodeKind());
            return v3;
        }

        @Override
        public Object construct(Node param1) {
            Object object;
            try {
                object = this.getConstructor(param1).construct(param1);
            }
            catch (ConstructorException v2) {
                throw v2;
            }
            catch (Exception v2) {
                throw new ConstructorException(null, null, "Can't construct a java object for " + param1.getTag() + "; exception=" + v2.getMessage(), param1.getStartMark(), v2);
            }
            return object;
        }

        @Override
        public void constructSecondStep(Node param1, Object param2) {
            try {
                this.getConstructor(param1).constructSecondStep(param1, param2);
            }
            catch (Exception v3) {
                throw new ConstructorException(null, null, "Can't construct a second step for a java object for " + param1.getTag() + "; exception=" + v3.getMessage(), param1.getStartMark(), v3);
            }
        }
    }

    protected class ConstructMapping
    implements Construct {

        public ConstructMapping() {
        }
        @Override
        public Object construct(Node param1) {
            NodeValueHolder v2 = (NodeValueHolder)param1;
            if (Map.class.isAssignableFrom(param1.getType())) {
                if (param1.isTwoStepsResolving()) {
                    return YamlObjectConstructor.this.createMap(v2);
                }
                return YamlObjectConstructor.this.constructMapping(v2);
            }
            if (Collection.class.isAssignableFrom(param1.getType())) {
                if (!param1.isTwoStepsResolving()) {
                    return YamlObjectConstructor.this.constructSetFromMap(v2);
                }
                return YamlObjectConstructor.this.createSet(v2);
            }
            var v3 = YamlObjectConstructor.this.constructUntypedObject(v2);
            if (!param1.isTwoStepsResolving()) {
                return this.fillMap(v2, v3);
            }
            return v3;
        }

        @Override
        public void constructSecondStep(Node param1, Object param2) {
            if (Map.class.isAssignableFrom(param1.getType())) {
                YamlObjectConstructor.this.fillMap((NodeValueHolder)param1, (Map)param2);
                return;
            }
            if (Set.class.isAssignableFrom(param1.getType())) {
                YamlObjectConstructor.this.fillSet((NodeValueHolder)param1, (Set)param2);
                return;
            }
            this.fillMap((NodeValueHolder)param1, param2);
        }

      public Object fillMap(NodeValueHolder param1, Object param2) {
         YamlObjectConstructor.this.construct(param1);
         var v3 = param1.getType();

         for (NodeTuple v6 : param1.getChildren()) {
            if (!(v6.getKeyNode() instanceof YamlScalarNodeView)) {
               throw new YAMLException("Keys must be scalars but found: " + v6.getKeyNode());
            }

            var v7 = (YamlScalarNodeView)v6.getKeyNode();
            var v8 = v6.getValueNode();
            v7.setType(String.class);
            var v9 = (String)YamlObjectConstructor.this.getScalarValue(v7);

            try {
               var v10 = (YamlTypeDescription)YamlObjectConstructor.this.typeDescriptions.get(v3);
               var v11 = v10 == null ? this.findWritableProperty(v3, v9) : v10.getPropertyWithTag(v9);
               if (!v11.isCollectionCapable()) {
                  throw new YAMLException("No writable property '" + v9 + "' on class: " + v3.getName());
               }

               v8.setType((Class<? extends Object>)v11.getTargetClass());
               boolean v12 = v10 != null ? v10.checkTag(v9, v8) : false;
               if (!v12 && v8.getNodeKind() != YamlNodeKind.scalar) {
                  var v13 = v11.getParameterTypes();
                  if (v13 != null && v13.length > 0) {
                     if (v8.getNodeKind() == YamlNodeKind.sequence) {
                        var v14 = v13[0];
                        var v15 = (YamlSequenceNodeView)v8;
                        v15.verifyItemClass(v14);
                     } else if (Set.class.isAssignableFrom(v8.getType())) {
                        var var20 = v13[0];
                        var var22 = (NodeValueHolder)v8;
                        var22.requireValueType(var20);
                        var22.setValueRequired(true);
                     } else if (Map.class.isAssignableFrom(v8.getType())) {
                        var var21 = v13[0];
                        var var23 = v13[1];
                        var v16 = (NodeValueHolder)v8;
                        v16.requireChildType(var21, var23);
                        v16.setValueRequired(true);
                     }
                  }
               }

               var var19 = v10 != null ? this.newInstance(v10, v9, v8) : YamlObjectConstructor.this.constructObject(v8);
               if ((v11.getTargetClass() == float.class || v11.getTargetClass() == Float.class) && var19 instanceof Double) {
                  var19 = ((Double)var19).floatValue();
               }

               if (v11.getTargetClass() == String.class && Tags.BINARY.equals(v8.getTag()) && var19 instanceof byte[]) {
                  var19 = new String((byte[])var19);
               }

               if (v10 == null || !v10.put(param2, v9, var19)) {
                  v11.setValue(param2, var19);
               }
            } catch (DuplicateKeyException var17) {
               throw var17;
            } catch (Exception var18) {
               throw new ConstructorException(
                  "Cannot create property=" + v9 + " for JavaBean=" + param2, param1.getStartMark(), var18.getMessage(), v8.getStartMark(), var18
               );
            }
         }

         return param2;
      }

        private final Object newInstance(YamlTypeDescription param1, String param2, Node param3) {
            var v4 = param1.setProperty(param2, param3);
            if (v4 != null) {
                YamlObjectConstructor.this.constructedObjects.put(param3, v4);
                return YamlObjectConstructor.this.getConstructedObject(param3);
            }
            return YamlObjectConstructor.this.constructObject(param3);
        }

        public TypeToken findWritableProperty(Class<? extends Object> param1, String param2) {
            return YamlObjectConstructor.this.getLoaderOptions().findProperty(param1, param2);
        }
    }
}

