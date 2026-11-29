package com.preemptive.dasho;

public class InstrumentationAnnotationsMessage extends PropertiesMessage {
   public InstrumentationAnnotationsMessage(boolean param1, boolean param2) {
      super("Instrumentation Annotations", CheckFrequency.EACH_TIME);
      this.properties.put("GUI", param1 ? 1 : 0);
      this.properties.put("code", param2 ? 1 : 0);
   }
}
