package com.preemptive.dasho.engine.rename;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;


public final class RenameModeOption {
   private final String label;
   private final boolean renamingEnabled;
   private final boolean simpleNames;
   public static RenameModeOption OFF = new RenameModeOption(false, false, ResourceBundleHelper.getString("RenameMode.Off"));
   public static RenameModeOption OVERLOAD = new RenameModeOption(true, false, ResourceBundleHelper.getString("RenameMode.Overload"));
   public static RenameModeOption SIMPLE = new RenameModeOption(true, true, ResourceBundleHelper.getString("RenameMode.Simple"));

   private RenameModeOption(boolean param1, boolean param2, String param3) {
      this.renamingEnabled = param1;
      this.simpleNames = param2;
      this.label = param3;
   }

   @Override
   public String toString() {
      return this.label;
   }

   public static boolean isRenamingEnabled(RenameModeOption param0) {
      return param0.renamingEnabled;
   }

   public static boolean isSimpleNames(RenameModeOption param0) {
      return param0.simpleNames;
   }
}
