package com.preemptive.dasho;

public class OutputStatsMessage extends PropertiesMessage {
   public OutputStatsMessage(int param1, int param2) {
      super("Output", CheckFrequency.EACH_TIME, MessageVerbosity.EXTENDED);
      this.properties.put("analyzed", param1);
      this.properties.put("written", param2);
   }
}
