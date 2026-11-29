package com.preemptive.dasho.support.logging;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


public abstract class TimingMessage extends PropertiesMessage {
   public TimingMessage(String param1) {
      super(param1, CheckFrequency.EACH_TIME, MessageVerbosity.EXTENDED);
   }

   public TimingMessage(String param1, long param2, int param4, long param5) {
      this(param1);
      double v7 = param2 / 1000000.0;
      this.properties.put("timeActive", v7);
      this.properties.put("number", param4);
      this.properties.put("size", param5);
   }
}
