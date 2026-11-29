package com.preemptive.dasho.support.logging;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


public class OutputStatsMessage extends PropertiesMessage {
   public OutputStatsMessage(int param1, int param2) {
      super("Output", CheckFrequency.EACH_TIME, MessageVerbosity.EXTENDED);
      this.properties.put("analyzed", param1);
      this.properties.put("written", param2);
   }
}
