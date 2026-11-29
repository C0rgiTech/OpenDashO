package com.preemptive.dasho.support.text;

import com.preemptive.dasho.android.dex.ArtifactDescriptor;
import com.preemptive.dasho.android.dex.DiagnosticMessage2;
import com.preemptive.dasho.project.rules.ExclusionRule;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.Predicate;
import java.util.Collection;
import javax.annotation.Nullable;

public final class ColumnNameFormatter {
    private static int MODIFIER_MASK = ExclusionRule.INCLUDE.getValue() | ExclusionRule.ENTRY_POINT_IMPLEMENTED.getValue() | ExclusionRule.DISABLED.getValue();
    public static Predicate<ArtifactDescriptor> VISIBLE_FILTER = new Predicate<ArtifactDescriptor>(){

        @Override
        public boolean test(@Nullable ArtifactDescriptor param1) {
            return param1 != null && ColumnNameFormatter.isVisible(param1);
        }
    };
    public static Predicate<ArtifactDescriptor> HIDDEN_FILTER = new Predicate<ArtifactDescriptor>(){

        @Override
        public boolean test(@Nullable ArtifactDescriptor param1) {
            return param1 != null && !ColumnNameFormatter.isVisible(param1);
        }
    };

    public static boolean isVisible(@NonNull ArtifactDescriptor param0) {
        if ((param0.getAccessFlags() & MODIFIER_MASK) == 0) return false;
        return true;
    }

    public static int measureMemberRef(@NonNull DiagnosticMessage2 param0, boolean param1) {
        return ColumnNameFormatter.measureAll(param0.getParameterTypes(), param1);
    }

   public static int measureAll(@NonNull Collection<? extends CharSequence> param0, boolean param1) {
      int v2 = 0;

      for (CharSequence v4 : param0) {
         char v5 = v4.charAt(0);
         if (v5 != 'J' && v5 != 'D') {
            v2++;
         } else {
            v2 += 2;
         }
      }

      if (!param1) {
         v2++;
      }

      return v2;
   }

    private static char firstChar(CharSequence param0) {
        if (param0.length() > 1) {
            return 'L';
        }
        return param0.charAt(0);
    }

    public static String formatColumns(Collection<? extends CharSequence> param0, String param1) {
        StringBuilder v2 = new StringBuilder(param0.size() + 1);
        v2.append(ColumnNameFormatter.firstChar(param1));
        for (CharSequence charSequence : param0) {
            v2.append(ColumnNameFormatter.firstChar(charSequence));
        }
        return v2.toString();
    }
}
