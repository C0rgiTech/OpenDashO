package com.preemptive.dasho.android;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


import java.util.regex.Pattern;

public class AndroidBuildVariantsMessage extends PropertiesMessage {
   public Pattern VARIANT_PATTERN = Pattern.compile("(\\d+)_(\\d+)_(\\d+)_(\\d+)");
   private boolean parsed = false;

   public AndroidBuildVariantsMessage(String param1) {
      super("AndroidBuildVariants", CheckFrequency.ONCE_PER_BUILD);
      if (param1 != null) {
         var v2 = this.VARIANT_PATTERN.matcher(param1.trim());
         if (v2.matches()) {
            this.properties.put("BuildTypes", v2.group(1));
            this.properties.put("FlavorDimensions", v2.group(2));
            this.properties.put("ProductFlavors", v2.group(3));
            this.properties.put("TotalVariants", v2.group(4));
            this.parsed = true;
         }
      }
   }

   public boolean isParsed() {
      return this.parsed;
   }
}
