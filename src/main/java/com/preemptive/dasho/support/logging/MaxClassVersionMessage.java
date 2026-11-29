package com.preemptive.dasho.support.logging;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


public class MaxClassVersionMessage extends PropertiesMessage {
   public MaxClassVersionMessage(int param1) {
      super("Maximum Java Class Version", CheckFrequency.ONCE_PER_BUILD);
      if (param1 > 0) {
         this.properties.put("version", param1 + ".0");
      }
   }

   @Override
   public boolean hasProperties() {
      return !this.properties.isEmpty();
   }
}
