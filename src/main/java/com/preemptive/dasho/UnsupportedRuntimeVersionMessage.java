package com.preemptive.dasho;

import java.util.Properties;

public class UnsupportedRuntimeVersionMessage extends PropertiesMessage {
   public UnsupportedRuntimeVersionMessage(Properties param1) {
      super("Unsupported Runtime Version", CheckFrequency.EACH_TIME);
      this.properties.putAll(param1);
   }
}
