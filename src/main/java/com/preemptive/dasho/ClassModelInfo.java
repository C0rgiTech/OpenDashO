package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelType;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.InfoFieldTransferable;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.RuleCheckDescriptor;
import com.preemptive.dasho.SupertypeAware;
import java.awt.datatransfer.DataFlavor;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

public class ClassModelInfo
extends AbstractModelType
implements Iterable<RuleCheckDescriptor>,
Comparable<ClassModelInfo>,
SupertypeAware {
    public static final DataFlavor DATA_FLAVOR = new DataFlavor(ClassModelInfo.class, "InfoClass");
    private static final long serialVersionUID = 42L;
    private String shortName;
    private final transient TreeSet<RuleCheckDescriptor> methods = new TreeSet();
    private final transient TreeSet<InfoFieldTransferable> fields = new TreeSet();
    private boolean processed = false;

    public ClassModelInfo() {
        super(DATA_FLAVOR);
    }

    public ClassModelInfo(@NonNull Set<String> param1, short param2, String param3, String param4) {
        super(DATA_FLAVOR, param1, param2, param3);
        this.shortName = param4;
    }

    public String getShortName() {
        return this.shortName;
    }

    @Override
   public int getSize() {
      return this.getFlags();
   }

   public String getName2() {
        return this.name;
    }

    public ClassName toClassRef() {
        return new ClassName(this.name);
    }

    public boolean equals(Object param1) {
        return param1 instanceof ClassModelInfo && this.compareTo((ClassModelInfo)param1) == 0;
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public int compareTo(ClassModelInfo param1) {
        return this.name.compareTo(param1.name);
    }

    @Override
    public Iterator<RuleCheckDescriptor> iterator() {
        return this.methods.iterator();
    }

    public Iterator<InfoFieldTransferable> getFieldIterator() {
        return this.fields.iterator();
    }

    public boolean isProcessed() {
        return this.processed;
    }

    public final void markProcessed() {
        this.processed = true;
    }

    public final InfoFieldTransferable addField(@NonNull Set<String> param1, short param2, String param3, String param4) {
        InfoFieldTransferable v5 = new InfoFieldTransferable(this, param1, param2, param3, param4);
        this.fields.add(v5);
        return v5;
    }

    public final RuleCheckDescriptor addMethod(@NonNull Set<String> param1, short param2, String param3, String param4) {
        RuleCheckDescriptor v5 = new RuleCheckDescriptor(this, param1, param2, param3, param4);
        this.methods.add(v5);
        return v5;
    }
}

