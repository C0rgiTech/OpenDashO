package com.preemptive.dasho;

public class IncludeJdkVersionMessage extends PropertiesMessage {
   public IncludeJdkVersionMessage(String param1, String param2, String param3, String param4) {
      super("Include JDK Version", CheckFrequency.ONCE_PER_BUILD);
      this.properties.put("variety", param1);
      this.properties.put("version", param2);
      this.properties.put("varietyAndVersion", param1 + " " + param2);
      this.properties.put("rawVersion", param3);
      this.properties.put("wholeString", param4);
   }
}
