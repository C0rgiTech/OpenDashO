package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelType;
import com.preemptive.dasho.ClassModelInfo;
import com.preemptive.dasho.GroupNodeRef;
import com.preemptive.dasho.NonNull;
import java.awt.datatransfer.DataFlavor;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

public class InfoModule
extends AbstractModelType
implements Iterable<GroupNodeRef>,
Comparable<InfoModule> {
    public static final DataFlavor FLAVOR = new DataFlavor(InfoModule.class, "InfoModule");
    private static final long serialVersionUID = 43L;
    private final transient TreeSet<GroupNodeRef> methods = new TreeSet();
    private final transient TreeSet<ClassModelInfo> fields = new TreeSet();

    public InfoModule(String param1) {
        super(FLAVOR, (short)0, param1);
    }

    public InfoModule() {
        super(FLAVOR);
    }

    public boolean equals(Object param1) {
        return param1 instanceof InfoModule && this.compareTo((InfoModule)param1) == 0;
    }

    @Override
    public int getSize() {
        return this.getFlags();
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public int compareTo(InfoModule param1) {
        return this.name.compareTo(param1.name);
    }

    @Override
    public Iterator<GroupNodeRef> iterator() {
        return this.methods.iterator();
    }

    public TreeSet<ClassModelInfo> getFields() {
        return this.fields;
    }

    public ClassModelInfo createMethod(@NonNull Set<String> param1, short param2, String param3, String param4) {
        ClassModelInfo v5 = new ClassModelInfo(param1, param2, param3, param4);
        this.fields.add(v5);
        return v5;
    }

    public GroupNodeRef findMethod(String param1) {
        for (GroupNodeRef v3 : this.methods) {
            if (!v3.name.equals(param1)) continue;
            return v3;
        }
        GroupNodeRef v2 = new GroupNodeRef(param1);
        this.methods.add(v2);
        return v2;
    }
}

