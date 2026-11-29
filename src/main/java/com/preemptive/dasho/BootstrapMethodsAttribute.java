package com.preemptive.dasho;

import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantEntry;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class BootstrapMethodsAttribute
extends ClassFileAttribute {
    private final ArrayList<ConstantEntry> entries = new ArrayList();

    public BootstrapMethodsAttribute(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        int v5 = param3.readUnsignedShort();
        for (int v6 = 0; v6 < v5; ++v6) {
            this.entries.add(new ConstantEntry(param3, param4));
        }
        this.entries.trimToSize();
    }

    public List<ConstantEntry> getEntries() {
        return this.entries;
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.entries.size());
        Iterator<ConstantEntry> v3 = this.entries.iterator();
        while (v3.hasNext()) {
            ConstantEntry v4 = v3.next();
            v4.writeTo(param1);
        }
        return;
    }

    @Override
    public void resolve(ClassRepository param1) {
        for (ConstantEntry v3 : this.entries) {
            v3.resolve(param1);
        }
    }

    @Override
   public void accept(ClassRepository param1, CompactMap param2) {
      if (this.isResolved()) {
         var v3 = new ArrayList();

         for (ConstantEntry v5 : this.entries) {
            var v6 = v5.getFirstReference();
            if (v6 instanceof ClassInfo) {
               v3.add(v5);
            } else {
               var v7 = ((ClassConstant2)v6).getClassName();
               if (param1.hasClass(v7)) {
                  if (param1.getClassByName(v7) != null) {
                     v3.add(v5);
                  }
               } else {
                  v3.add(v5);
               }
            }
         }

         var var8 = this.entries.size() - v3.size();
         if (var8 != 0) {
            this.attributeLength -= var8 << 3;
            this.entries.clear();
            this.entries.addAll(v3);
            this.entries.trimToSize();
         }

         super.accept(param1, param2);

         for (ConstantEntry var10 : this.entries) {
            var10.resolveReferences(param1, param2);
         }
      }
   }
}

