package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelType;
import com.preemptive.dasho.ClassModelInfo;
import com.preemptive.dasho.NonNull;
import java.awt.datatransfer.DataFlavor;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

public class GroupNodeRef
extends AbstractModelType
implements Iterable<ClassModelInfo>,
Comparable<GroupNodeRef> {
    public static final DataFlavor GROUP_HEADER = new DataFlavor(GroupNodeRef.class, "InfoPackage");
    private static final long serialVersionUID = 42L;
    private final transient TreeSet<ClassModelInfo> childRefs = new TreeSet();

    public GroupNodeRef() {
        super(GROUP_HEADER);
    }

    public GroupNodeRef(String param1) {
        super(GROUP_HEADER, (short)0, param1);
    }

    public boolean equals(Object param1) {
        return param1 instanceof GroupNodeRef && this.compareTo((GroupNodeRef)param1) == 0;
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public int compareTo(GroupNodeRef param1) {
        return this.name.compareTo(param1.name);
    }

    @Override
    public int getSize() {
        return this.childRefs.size();
    }

    @Override
    public Iterator<ClassModelInfo> iterator() {
        return this.childRefs.iterator();
    }

    public final ClassModelInfo buildGroupNode(@NonNull Set<String> param1, short param2, String param3, String param4) {
        ClassModelInfo v5 = new ClassModelInfo(param1, param2, param3, param4);
        this.childRefs.add(v5);
        return v5;
    }
}

