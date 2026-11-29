package com.preemptive.dasho.app.licensing;
import com.preemptive.dasho.project.rules.ProjectProperties;
import com.preemptive.dasho.support.collections.InnerValue;
import com.preemptive.dasho.support.json.JsonElement;
import com.preemptive.dasho.support.json.JsonObject;
import com.preemptive.dasho.support.json.JsonSerializer;


import java.lang.reflect.Type;

public class LicenseSerializer implements JsonSerializer<License> {
   public JsonElement serialize(License param1, Type param2, InnerValue param3) {
      var v4 = new JsonObject();
      ProjectProperties.setIntProperty(v4, "version", param1.maxActivations);
      ProjectProperties.setStringProperty(v4, "type", param1.licenseKind);
      ProjectProperties.setStringProperty(v4, "flavor", param1.licenseUsage);
      ProjectProperties.setStringProperty(v4, "token", param1.licensee);
      ProjectProperties.setStringProperty(v4, "maskedKey", param1.licenseKey);
      ProjectProperties.setStringProperty(v4, "email", param1.licenseId2);
      ProjectProperties.setDateProperty(v4, "expiration", param1.expirationDate);
      ProjectProperties.setDateProperty(v4, "warning", param1.supportExpirationDate);
      ProjectProperties.setStringProperty(v4, "instanceID", param1.licenseId);
      ProjectProperties.setIntProperty(v4, "code", param1.licenseVersion);
      ProjectProperties.setStringProperty(v4, "message", param1.customMessage);
      ProjectProperties.setBooleanProperty(v4, "eval", param1.evaluation);
      ProjectProperties.setBooleanProperty(v4, "overLimit", param1.expired);
      ProjectProperties.setStringProperty(v4, "statusMessage", param1.productName);
      return v4;
   }
}
