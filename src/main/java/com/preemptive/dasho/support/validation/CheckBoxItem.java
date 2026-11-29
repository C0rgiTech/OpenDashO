package com.preemptive.dasho.support.validation;

import javax.annotation.Nullable;

public class CheckBoxItem {
   private final String text = null;
   private final String value = null;

   public String getText() {
      return this.text;
   }

   @Nullable
   public String getToolTipText() {
      return this.value;
   }
}
