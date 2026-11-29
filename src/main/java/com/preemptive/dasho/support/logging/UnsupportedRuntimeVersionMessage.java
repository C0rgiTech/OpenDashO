package com.preemptive.dasho.support.logging;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


import java.util.Properties;

public class UnsupportedRuntimeVersionMessage extends PropertiesMessage {
   public UnsupportedRuntimeVersionMessage(Properties param1) {
      super("Unsupported Runtime Version", CheckFrequency.EACH_TIME);
      this.properties.putAll(param1);
   }
}
