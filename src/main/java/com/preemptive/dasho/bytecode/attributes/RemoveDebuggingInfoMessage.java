package com.preemptive.dasho.bytecode.attributes;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


public class RemoveDebuggingInfoMessage extends PropertiesMessage {
   public RemoveDebuggingInfoMessage(DebugInfoConfig param1) {
      super("Remove Debugging Info", CheckFrequency.EACH_TIME);
      this.properties.put("types", param1.toString());
   }
}
