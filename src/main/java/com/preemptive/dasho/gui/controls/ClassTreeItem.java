package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.bytecode.model.ClassInfo;

import java.util.Iterator;
import java.util.TreeSet;

public class ClassTreeItem implements Comparable<ClassTreeItem>, Iterable<ClassInfo> {
   private final String className;
   private final TreeSet<ClassInfo> classNode = new TreeSet<>();

   public ClassTreeItem(String param1) {
      this.className = param1;
   }

   @Override
   public Iterator<ClassInfo> iterator() {
      return this.classNode.iterator();
   }

   public int compareTo(ClassTreeItem param1) {
      return this.getDisplayName().compareTo(param1.getDisplayName());
   }

   public final void setClassNode(ClassInfo param1) {
      this.classNode.add(param1);
   }

   public final String getDisplayName() {
      return this.className;
   }
}
