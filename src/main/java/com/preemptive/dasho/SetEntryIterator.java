package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.BaseTypeReference;
import com.preemptive.dasho.ClassDefinition2;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.NonNull;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;

public class SetEntryIterator
implements Iterator<ClassDefinition2> {
    private final Iterator<? extends CharSequence> objectIterator;
    private final Iterator<? extends Set<? extends AnnotatedMember>> arrayIterator;
    private final Iterator<String> primitiveIterator;

    public SetEntryIterator(@NonNull List<? extends CharSequence> param1, @NonNull List<? extends Set<? extends AnnotatedMember>> param2, @NonNull Iterator<String> param3) {
        this.objectIterator = param1.iterator();
        this.arrayIterator = param2.iterator();
        this.primitiveIterator = param3;
    }

    @Override
    public boolean hasNext() {
        return this.objectIterator.hasNext();
    }

    @Override
   public ClassDefinition2 next() {
      final String v1 = this.objectIterator.next().toString();
      final Object v2;
      if (this.arrayIterator.hasNext()) {
         v2 = this.arrayIterator.next();
      } else {
         v2 = ImmutableHashSet.emptySet();
      }

      final String v3;
      if (this.primitiveIterator.hasNext()) {
         v3 = this.primitiveIterator.next();
      } else {
         v3 = null;
      }

      return new BaseTypeReference() {
         @NonNull
         @Override
         public Set<? extends AnnotatedMember> getMembers() {
            return (Set<? extends AnnotatedMember>)v2;
         }

         @Nullable
         @Override
         public String getOwner() {
            return v3;
         }

         @NonNull
         @Override
         public String getName() {
            return v1;
         }
      };
   }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
}

