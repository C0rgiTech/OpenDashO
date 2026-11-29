package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.BeanPropertyCache;
import com.preemptive.dasho.CollectionNode;
import com.preemptive.dasho.NodeValueHolder;
import com.preemptive.dasho.YamlConstructorOptions;
import com.preemptive.dasho.YamlNodeKind;
import com.preemptive.dasho.YamlScalarNodeView;
import com.preemptive.dasho.YamlSequenceNodeView;
import com.preemptive.dasho.YamlTypeDescription;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import org.yaml.snakeyaml.composer.Composer;
import org.yaml.snakeyaml.constructor.Construct;
import org.yaml.snakeyaml.constructor.ConstructorException;
import org.yaml.snakeyaml.constructor.Tuple;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.Tags;
import com.preemptive.dasho.NodeTuple;

public abstract class BaseConstructor {
    public final Map<YamlNodeKind, Construct> constructorsByNodeId = new EnumMap<YamlNodeKind, Construct>(YamlNodeKind.class);
    public final Map<Tags, Construct> constructorsByTag = new HashMap<Tags, Construct>();
    public final Map<String, Construct> prefixConstructors = new HashMap<String, Construct>();
    public Composer composer;
    public final Map<Node, Object> constructedObjects = new HashMap<Node, Object>();
    private final Set<Node> recursiveNodes = new HashSet<Node>();
    private final ArrayList<Tuple<Map<Object, Object>, Tuple<Object, Object>>> mapsToFill = new ArrayList();
    private final ArrayList<Tuple<Set<Object>, Object>> setsToFill = new ArrayList();
    public Tags defaultTag = null;
    private BeanPropertyCache loaderOptions;
    private boolean loaderOptionsSet = false;
    private boolean allowDuplicateKeys = true;
    private boolean wrapRuntimeExceptions = false;
    public final Map<Class<? extends Object>, YamlTypeDescription> typeDescriptions = new HashMap<Class<? extends Object>, YamlTypeDescription>();
    public final Map<Tags, Class<? extends Object>> classesByTag = new HashMap<Tags, Class<? extends Object>>();
    public YamlConstructorOptions constructorOptions;

    public BaseConstructor() {
        this(new YamlConstructorOptions());
    }

    public BaseConstructor(YamlConstructorOptions param1) {
        this.typeDescriptions.put(SortedMap.class, new YamlTypeDescription(SortedMap.class, Tags.OMAP, TreeMap.class));
        this.typeDescriptions.put(SortedSet.class, new YamlTypeDescription(SortedSet.class, Tags.SET, TreeSet.class));
        this.constructorOptions = param1;
    }

    public void setComposer(Composer param1) {
        this.composer = param1;
    }

    public Object loadType(Class<?> param1) {
        Node v2 = this.composer.composeSingleDocument();
        if (v2 != null && !Tags.NULL.equals(v2.getTag())) {
            if (Object.class != param1) {
                v2.setTag(new Tags(param1));
            } else if (this.defaultTag != null) {
                v2.setTag(this.defaultTag);
            }
            return this.constructDocument(v2);
        }
        Construct v3 = this.constructorsByTag.get(Tags.NULL);
        return v3.construct(v2);
    }

    public final Object constructDocument(Node param1) {
        Object v1;
        try {
            v1 = this.constructObject(param1);
            this.fillDeferredCollections();
        }
        catch (RuntimeException v22) {
            this.constructedObjects.clear();
            this.recursiveNodes.clear();
            if (!this.wrapRuntimeExceptions) throw v22;
            if (v22 instanceof YAMLException) throw v22;
            throw new YAMLException(v22);
        }
        this.constructedObjects.clear();
        this.recursiveNodes.clear();
        return v1;
    }

    private final void fillDeferredCollections() {
        if (!this.mapsToFill.isEmpty()) {
            for (Tuple<Map<Object, Object>, Tuple<Object, Object>> tuple : this.mapsToFill) {
                Tuple v3 = (Tuple)tuple.getSecond();
                ((Map)tuple.getFirst()).put(v3.getFirst(), v3.getSecond());
            }
            this.mapsToFill.clear();
        }
        if (this.setsToFill.isEmpty()) return;
        Iterator<Tuple<Set<Object>, Object>> v1 = this.setsToFill.iterator();
        while (true) {
            if (!v1.hasNext()) {
                this.setsToFill.clear();
                return;
            }
            Tuple<Set<Object>, Object> tuple = v1.next();
            ((Set)tuple.getFirst()).add(tuple.getSecond());
        }
    }

    public Object getConstructedObject(Node param1) {
        if (this.constructedObjects.containsKey(param1)) {
            return this.constructedObjects.get(param1);
        }
        return this.constructObject(param1);
    }

    public Object constructObject(Node param1) {
        if (this.recursiveNodes.contains(param1)) {
            throw new ConstructorException(null, null, "found unconstructable recursive node", param1.getStartMark());
        }
        this.recursiveNodes.add(param1);
        Construct v2 = this.findConstruct(param1);
        var v3 = this.constructedObjects.containsKey(param1) ? this.constructedObjects.get(param1) : v2.construct(param1);
        this.applyTypeDescription(param1, v3);
        this.constructedObjects.put(param1, v3);
        this.recursiveNodes.remove(param1);
        if (!param1.isTwoStepsResolving()) return v3;
        v2.constructSecondStep(param1, v3);
        return v3;
    }

    public Construct findConstruct(Node param1) {
        String v4;
        if (param1.isResolved()) {
            return this.constructorsByNodeId.get((Object)param1.getNodeKind());
        }
        Construct v2 = this.constructorsByTag.get(param1.getTag());
        if (v2 != null) {
            return v2;
        }
        Iterator<String> v3 = this.prefixConstructors.keySet().iterator();
        do {
            if (!v3.hasNext()) {
                return this.constructorsByTag.get(null);
            }
            v4 = v3.next();
        } while (!param1.getTag().startsWith(v4));
        return this.prefixConstructors.get(v4);
    }

    public String getScalarValue(YamlScalarNodeView param1) {
        return param1.getValue();
    }

    public List<Object> createArrayList(int param1) {
        return new ArrayList<Object>(param1);
    }

    public Set<Object> createLinkedHashSet(int param1) {
        return new LinkedHashSet<Object>(param1);
    }

    public Map<Object, Object> createLinkedHashMap(int param1) {
        return new LinkedHashMap<Object, Object>(param1);
    }

    public Object createArray(Class<?> param1, int param2) {
        return Array.newInstance(param1.getComponentType(), param2);
    }

    public Object applyTypeDescription(Node param1, Object param2) {
        Class<? extends Object> v3 = param1.getType();
        if (this.typeDescriptions.containsKey(v3)) {
            return this.typeDescriptions.get(v3).checkProperty(param2);
        }
        return param2;
    }

    public Object constructUntypedObject(Node param1) {
        Object object;
        try {
            object = this.constructObjectWithType(Object.class, param1);
        }
        catch (InstantiationException v2) {
            throw new YAMLException(v2);
        }
        return object;
    }

    public final Object constructObjectWithType(Class<?> param1, Node param2) throws InstantiationException {
        return this.createInstance(param1, param2, true);
    }

    public Object createInstance(Class<?> param1, Node param2, boolean param3) throws InstantiationException {
        Class<? extends Object> v4 = param2.getType();
        if (this.typeDescriptions.containsKey(v4)) {
            YamlTypeDescription v5 = this.typeDescriptions.get(v4);
            Object v6 = v5.getPropertyValue(param2);
            if (v6 != null) {
                return v6;
            }
        }
        if (!param3) throw new InstantiationException();
        if (!param1.isAssignableFrom(v4)) throw new InstantiationException();
        if (Modifier.isAbstract(v4.getModifiers())) throw new InstantiationException();
        try {
            Constructor<?> v7 = v4.getDeclaredConstructor(new Class[0]);
            v7.setAccessible(true);
            return v7.newInstance(new Object[0]);
        }
        catch (NoSuchMethodException v8) {
            throw new InstantiationException("NoSuchMethodException:" + v8.getLocalizedMessage());
        }
        catch (Exception v9) {
            throw new YAMLException(v9);
        }
    }

    public Set<Object> createSet(CollectionNode<?> param1) {
        Set set;
        try {
            set = (Set)this.constructObjectWithType(Set.class, param1);
        }
        catch (InstantiationException instantiationException) {
            return this.createLinkedHashSet(param1.getChildren().size());
        }
        return set;
    }

    public List<Object> createList(YamlSequenceNodeView param1) {
        List list;
        try {
            list = (List)this.constructObjectWithType(List.class, param1);
        }
        catch (InstantiationException instantiationException) {
            return this.createArrayList(param1.getChildren().size());
        }
        return list;
    }

    public Map<Object, Object> createMap(NodeValueHolder param1) {
        Map map;
        try {
            map = (Map)this.constructObjectWithType(Map.class, param1);
        }
        catch (InstantiationException instantiationException) {
            return this.createLinkedHashMap(param1.getChildren().size());
        }
        return map;
    }

    public List<? extends Object> constructSequence(YamlSequenceNodeView param1) {
        List<Object> v2 = this.createList(param1);
        this.fillCollection(param1, v2);
        return v2;
    }

    public Set<? extends Object> constructSet(YamlSequenceNodeView param1) {
        Set<Object> v2 = this.createSet(param1);
        this.fillCollection(param1, v2);
        return v2;
    }

    public Object constructArray(YamlSequenceNodeView param1) {
        return this.fillArray(param1, this.createArray(param1.getType(), param1.getChildren().size()));
    }

    public void fillCollection(YamlSequenceNodeView param1, Collection<Object> param2) {
        for (Node v4 : param1.getChildren()) {
            param2.add(this.getConstructedObject(v4));
        }
    }

   public Object fillArray(YamlSequenceNodeView param1, Object param2) {
      var v3 = param1.getType().getComponentType();
      int v4 = 0;

      for (Node v6 : param1.getChildren()) {
         if (v6.getType() == Object.class) {
            v6.setType(v3);
         }

         Object v7 = this.getConstructedObject(v6);
         if (v3.isPrimitive()) {
            if (v7 == null) {
               throw new NullPointerException("Unable to construct element value for " + v6);
            }

            if (byte.class.equals(v3)) {
               Array.setByte(param2, v4, ((Number)v7).byteValue());
            } else if (short.class.equals(v3)) {
               Array.setShort(param2, v4, ((Number)v7).shortValue());
            } else if (int.class.equals(v3)) {
               Array.setInt(param2, v4, ((Number)v7).intValue());
            } else if (long.class.equals(v3)) {
               Array.setLong(param2, v4, ((Number)v7).longValue());
            } else if (float.class.equals(v3)) {
               Array.setFloat(param2, v4, ((Number)v7).floatValue());
            } else if (double.class.equals(v3)) {
               Array.setDouble(param2, v4, ((Number)v7).doubleValue());
            } else if (char.class.equals(v3)) {
               Array.setChar(param2, v4, (Character)v7);
            } else {
               if (!boolean.class.equals(v3)) {
                  throw new YAMLException("unexpected primitive type");
               }

               Array.setBoolean(param2, v4, (Boolean)v7);
            }
         } else {
            Array.set(param2, v4, v7);
         }

         v4++;
      }

      return param2;
   }

    public Set<Object> constructSetFromMap(NodeValueHolder param1) {
        Set<Object> v2 = this.createSet(param1);
        this.fillSet(param1, v2);
        return v2;
    }

    public Map<Object, Object> constructMapping(NodeValueHolder param1) {
        Map<Object, Object> v2 = this.createMap(param1);
        this.fillMap(param1, v2);
        return v2;
    }

    /*
     * Exception decompiling
     */
   public void fillMap(NodeValueHolder param1, Map<Object, Object> param2) {
      for (NodeTuple v5 : param1.getChildren()) {
         Node v6 = v5.getKeyNode();
         var v7 = v5.getValueNode();
         var v8 = this.getConstructedObject(v6);
         if (v8 != null) {
            try {
               v8.hashCode();
            } catch (Exception var10) {
               throw new ConstructorException("while constructing a mapping", param1.getStartMark(), "found unacceptable key " + v8, v5.getKeyNode().getStartMark(), var10);
            }
         }

         var v9 = this.getConstructedObject(v7);
         if (v6.isTwoStepsResolving()) {
            if (!this.constructorOptions.allowUnicodeKeys()) {
               throw new YAMLException("Recursive key for mapping is detected but it is not configured to be allowed.");
            }

            this.queueMapEntry(param2, v8, v9);
         } else {
            param2.put(v8, v9);
         }
      }
   }

    public void queueMapEntry(Map<Object, Object> param1, Object param2, Object param3) {
        this.mapsToFill.add(0, new Tuple<Map<Object, Object>, Tuple<Object, Object>>(param1, new Tuple<Object, Object>(param2, param3)));
    }

    /*
     * Exception decompiling
     */
   public void fillSet(NodeValueHolder param1, Set<Object> param2) {
      for (NodeTuple v5 : param1.getChildren()) {
         Node v6 = v5.getKeyNode();
         Object v7 = this.getConstructedObject(v6);
         if (v7 != null) {
            try {
               v7.hashCode();
            } catch (Exception var9) {
               throw new ConstructorException("while constructing a Set", param1.getStartMark(), "found unacceptable key " + v7, v5.getKeyNode().getStartMark(), var9);
            }
         }

         if (v6.isTwoStepsResolving()) {
            this.queueSetEntry(param2, v7);
         } else {
            param2.add(v7);
         }
      }
   }

    public void queueSetEntry(Set<Object> param1, Object param2) {
        this.setsToFill.add(0, new Tuple<Set<Object>, Object>(param1, param2));
    }

    public void setLoaderOptions(BeanPropertyCache param1) {
        this.loaderOptions = param1;
        this.loaderOptionsSet = true;
        Collection<YamlTypeDescription> v2 = this.typeDescriptions.values();
        Iterator<YamlTypeDescription> v3 = v2.iterator();
        while (v3.hasNext()) {
            YamlTypeDescription v4 = v3.next();
            v4.setTagType(param1);
        }
        return;
    }

    public final BeanPropertyCache getLoaderOptions() {
        if (this.loaderOptions == null) {
            this.loaderOptions = new BeanPropertyCache();
        }
        return this.loaderOptions;
    }

    public YamlTypeDescription addTypeDescription(YamlTypeDescription param1) {
        if (param1 == null) {
            throw new NullPointerException("TypeDescription is required.");
        }
        Tags v2 = param1.getTags();
        this.classesByTag.put(v2, param1.getType());
        param1.setTagType(this.getLoaderOptions());
        return this.typeDescriptions.put(param1.getType(), param1);
    }

    public final boolean hasLoaderOptions() {
        return this.loaderOptionsSet;
    }

    public boolean isAllowDuplicateKeys() {
        return this.allowDuplicateKeys;
    }

    public void setAllowDuplicateKeys(boolean param1) {
        this.allowDuplicateKeys = param1;
    }

    public void setWrapExceptions(boolean param1) {
        this.wrapRuntimeExceptions = param1;
    }
}

