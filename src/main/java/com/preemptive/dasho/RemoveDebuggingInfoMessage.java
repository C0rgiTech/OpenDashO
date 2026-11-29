package com.preemptive.dasho;

public class RemoveDebuggingInfoMessage extends PropertiesMessage {
   public RemoveDebuggingInfoMessage(DebugInfoConfig param1) {
      super("Remove Debugging Info", CheckFrequency.EACH_TIME);
      this.properties.put("types", param1.toString());
   }
}
