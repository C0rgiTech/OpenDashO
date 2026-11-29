package com.preemptive.dasho;

import com.preemptive.dasho.BeanPropertyCache;
import com.preemptive.dasho.GraphVisitor;
import com.preemptive.dasho.YamlRepresenter;
import com.preemptive.dasho.YamlTypeDescription;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

public class YamlConstructor
extends YamlRepresenter {
    public Map<Class<? extends Object>, YamlTypeDescription> typeDefinitions = Collections.emptyMap();

    public YamlConstructor() {
        this.constructors.put(null, new NullTagConstruct());
    }

    @Override
    public void setTypeDefinitions(BeanPropertyCache param1) {
        super.setTypeDefinitions(param1);
        Collection<YamlTypeDescription> v2 = this.typeDefinitions.values();
        for (YamlTypeDescription v4 : v2) {
            v4.setTagType(param1);
        }
    }

    protected class NullTagConstruct
    implements GraphVisitor {
    }
}

