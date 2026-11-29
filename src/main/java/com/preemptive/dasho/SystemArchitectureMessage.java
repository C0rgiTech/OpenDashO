package com.preemptive.dasho;

public class SystemArchitectureMessage extends PropertiesMessage {
   public SystemArchitectureMessage() {
      super("System Architecture", CheckFrequency.ONCE_PER_BUILD);
      var v1 = new LogFormatterFactory(PlatformUtils.getInstance()).createFormatter();
      this.properties.put("osArch", System.getProperty("os.name") + " " + v1.getProcessorArchitecture());
   }
}
