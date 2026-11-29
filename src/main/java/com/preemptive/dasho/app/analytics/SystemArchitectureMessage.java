package com.preemptive.dasho.app.analytics;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.logging.LogFormatterFactory;
import com.preemptive.dasho.support.validation.CheckFrequency;


public class SystemArchitectureMessage extends PropertiesMessage {
   public SystemArchitectureMessage() {
      super("System Architecture", CheckFrequency.ONCE_PER_BUILD);
      var v1 = new LogFormatterFactory(PlatformUtils.getInstance()).createFormatter();
      this.properties.put("osArch", System.getProperty("os.name") + " " + v1.getProcessorArchitecture());
   }
}
