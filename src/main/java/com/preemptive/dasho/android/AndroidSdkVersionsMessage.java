package com.preemptive.dasho.android;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


public class AndroidSdkVersionsMessage extends PropertiesMessage {
   public AndroidSdkVersionsMessage(String param1, String param2) {
      super("Android SDK Versions", CheckFrequency.ONCE_PER_BUILD);
      this.putIfNotEmpty("minSdkVersion", param1);
      this.putIfNotEmpty("targetSdkVersion", param2);
   }

   @Override
   public boolean hasProperties() {
      return !this.properties.isEmpty();
   }
}
