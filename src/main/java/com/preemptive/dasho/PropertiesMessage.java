package com.preemptive.dasho;

import java.util.Properties;

public abstract class PropertiesMessage extends Messages {
   public final Properties properties = new Properties();

   public void putIfNotEmpty(String param1, String param2) {
      if (!StringUtils.isNumeric(param2)) {
         this.properties.put(param1, param2);
      }
   }

   public PropertiesMessage(@NonNull String param1, @NonNull CheckFrequency param2) {
      super(param1, param2);
   }

   public PropertiesMessage(@NonNull String param1, @NonNull CheckFrequency param2, @NonNull MessageVerbosity param3) {
      super(param1, param2, param3);
   }

   public PropertiesMessage(@NonNull String param1, @NonNull CheckFrequency param2, @NonNull Properties param3) {
      this(param1, param2);
      this.properties.putAll(param3);
   }

   @Override
   public Properties getProperties() {
      return this.properties;
   }
}
