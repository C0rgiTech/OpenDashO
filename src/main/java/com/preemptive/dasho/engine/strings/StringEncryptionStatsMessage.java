package com.preemptive.dasho.engine.strings;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


import java.util.Properties;

public class StringEncryptionStatsMessage extends PropertiesMessage {
   public StringEncryptionStatsMessage(Properties param1) {
      super("String Encryption Statistics", CheckFrequency.ONCE_PER_BUILD, param1);
   }
}
