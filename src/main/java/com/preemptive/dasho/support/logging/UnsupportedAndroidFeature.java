package com.preemptive.dasho.support.logging;
import com.preemptive.dasho.project.model.Project;


public abstract class UnsupportedAndroidFeature {
   private final Project outerInstance;
   private final String message;

   public UnsupportedAndroidFeature(Project param1, String param2) {
      this.outerInstance = param1;
      this.message = param2;
   }

   public UnsupportedFormatException createWarning() {
      return new UnsupportedFormatException("Your Android Mode project file contains " + this.message + ". This is ignored in Android Mode.");
   }

   public abstract boolean isEnabled();
}
