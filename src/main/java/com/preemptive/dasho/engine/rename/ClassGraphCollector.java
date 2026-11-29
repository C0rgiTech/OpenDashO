package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.bytecode.model.ClassInfo;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ClassGraphCollector {
    private final boolean includeSubtypes;
    private final boolean includeSupertypes;

    public ClassGraphCollector(boolean param1, boolean param2) {
        this.includeSubtypes = param1;
        this.includeSupertypes = param2;
    }

   public final Set<BytecodeMethodModel> collect(BytecodeMethodModel param1, Set<String> param2) {
      var v3 = new HashSet();
      v3.add(param1);
      // Static and private methods do not participate in override groups, but
      // still share a JVM method namespace with their declaring class.
      for (BytecodeMethodModel sibling : param1.ownerClass.getFields()) {
         if (sibling != param1 && param1.isPrefixOf(sibling)) {
            collectInto(sibling, param2);
         }
      }
      if (!param1.isEmpty() && !param1.isStatic()) {
         var v4 = new ArrayList();
         v4.add(param1);

         while (!v4.isEmpty()) {
            var v5 = (BytecodeMethodModel)v4.remove(0);
            var v6 = v5.getReferencedClasses();
            if (v6 != null) {
               var v7 = v5.computeOriginalName();
               var v8 = new HashSet();

               for (ClassInfo v10 : v6) {
                  for (BytecodeMethodModel v12 : v10.getUnusedMembers()) {
                     if (v8.add(v12)) {
                        if (v5.isPrefixOf(v12)) {
                           if (v5.isPrivate() || v12.isPrivate()) {
                              collectInto(v12, param2);
                           } else if (!v7.equals(v12.computeOriginalName())) {
                              collectInto(v12, param2);
                           } else if (!v3.contains(v12)) {
                              boolean v13 = true;
                              if (this.includeSupertypes && (v5.isPackagePrivate() || v12.isPackagePrivate()) && !v5.hasSameSignature(v12)) {
                                 v13 = false;
                              }

                              if (v13) {
                                 v4.add(v12);
                                 v3.add(v12);
                              } else {
                                 collectInto(v12, param2);
                              }
                           }
                        } else if (this.includeSubtypes) {
                           collectInto(v12, param2);
                        }
                     }
                  }
               }
            }
         }

         return v3;
      } else {
         return v3;
      }
   }

    private static void collectInto(BytecodeMethodModel param0, Set<String> param1) {
        param1.add(param0.computeOriginalName());
        String v2 = param0.getRenamedName();
        if (v2 != null) {
            param1.add(v2);
        }
    }
}
