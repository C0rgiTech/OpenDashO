package com.preemptive.dasho.app;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


public abstract class PluginVersionMessage extends PropertiesMessage {
   public PluginVersionMessage(PluginVersion param1, PluginVersion param2, String param3, String param4) {
      super(param3, CheckFrequency.EACH_TIME);
      if (param1 != null) {
         this.properties.put("androidGradlePluginVersion", param1.toString());
      }

      if (param2 != null) {
         this.properties.put(param4, param2.toString());
      }
   }
}
