package com.preemptive.dasho;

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
