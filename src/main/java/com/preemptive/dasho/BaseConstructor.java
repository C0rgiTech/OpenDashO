package com.preemptive.dasho;

import com.preemptive.dasho.AnchorNode;
import com.preemptive.dasho.BeanPropertyCache;
import com.preemptive.dasho.GraphVisitor;
import com.preemptive.dasho.YamlDumperOptions;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.yaml.snakeyaml.nodes.Node;

public abstract class BaseConstructor {
    public final Map<Class<?>, GraphVisitor> constructors = new HashMap();
    public GraphVisitor currentConstructor;
    public final Map<Class<?>, GraphVisitor> recursiveConstructors = new LinkedHashMap();
    public YamlDumperOptions.ScalarStyle loaderOptions = null;
    public YamlDumperOptions.FlowStyle duplicateKeyBehaviour = YamlDumperOptions.FlowStyle.tag;
    public final Map<Object, Node> constructedObjects = new IdentityHashMap<Object, Node>(){
        private static final long serialVersionUID = -5576159264232131854L;

        public Node put(Object param1, Node param2) {
            return super.put(param1, new AnchorNode(param2));
        }
    };
    private BeanPropertyCache typeDefinitions;
    private boolean allowRecursiveKeys = false;

    public void setLoaderOptions(YamlDumperOptions.ScalarStyle param1) {
        this.loaderOptions = param1;
    }

    public void setDuplicateKeyBehaviour(YamlDumperOptions.FlowStyle param1) {
        this.duplicateKeyBehaviour = param1;
    }

    public void setTypeDefinitions(BeanPropertyCache param1) {
        this.typeDefinitions = param1;
        this.allowRecursiveKeys = true;
    }

    public final BeanPropertyCache getTypeDefinitions() {
        if (this.typeDefinitions == null) {
            this.typeDefinitions = new BeanPropertyCache();
        }
        return this.typeDefinitions;
    }

    public final boolean isAllowRecursiveKeys() {
        return this.allowRecursiveKeys;
    }
}

