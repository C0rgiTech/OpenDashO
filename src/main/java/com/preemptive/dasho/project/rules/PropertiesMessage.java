package com.preemptive.dasho.project.rules;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.logging.MessageVerbosity;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.support.validation.CheckFrequency;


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
