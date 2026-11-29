package com.preemptive.dasho;

import java.util.Properties;

public class StringEncryptionStatsMessage extends PropertiesMessage {
   public StringEncryptionStatsMessage(Properties param1) {
      super("String Encryption Statistics", CheckFrequency.ONCE_PER_BUILD, param1);
   }
}
