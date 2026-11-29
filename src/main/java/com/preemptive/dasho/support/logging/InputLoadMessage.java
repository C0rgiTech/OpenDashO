package com.preemptive.dasho.support.logging;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


public class InputLoadMessage extends PropertiesMessage {
   public InputLoadMessage() {
      super("Input Load", CheckFrequency.EACH_TIME, MessageVerbosity.EXTENDED);
   }

   public InputLoadMessage(int param1, long param2) {
      this();
      this.properties.put("number", param1);
      this.properties.put("size", param2);
   }
}
