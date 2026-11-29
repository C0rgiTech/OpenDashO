package com.preemptive.dasho.app.licensing;
import com.preemptive.dasho.android.dex.InnerKey;
import com.preemptive.dasho.project.rules.ProjectProperties;
import com.preemptive.dasho.support.json.JsonDeserializer;
import com.preemptive.dasho.support.json.JsonElement;
import com.preemptive.dasho.support.logging.DashORuntimeException2;


import java.lang.reflect.Type;

public class LicenseDeserializer implements JsonDeserializer<License> {
   public License deserialize(JsonElement param1, Type param2, InnerKey param3) throws DashORuntimeException2 {
      var v4 = new License();
      var v5 = param1.getAsJsonObject();
      v4.maxActivations = ProjectProperties.getIntProperty(v5, "version", -1);
      v4.licenseKind = ProjectProperties.getStringProperty(v5, "type");
      v4.licenseUsage = ProjectProperties.getStringProperty(v5, "flavor");
      v4.licensee = ProjectProperties.getStringProperty(v5, "token");
      v4.licenseKey = ProjectProperties.getStringProperty(v5, "maskedKey");
      v4.licenseId2 = ProjectProperties.getStringProperty(v5, "email");
      v4.expirationDate = ProjectProperties.getDateProperty(v5, "expiration");
      v4.supportExpirationDate = ProjectProperties.getDateProperty(v5, "warning");
      v4.licenseId = ProjectProperties.getStringProperty(v5, "instanceID");
      v4.licenseVersion = ProjectProperties.getIntProperty(v5, "code", -1);
      v4.customMessage = ProjectProperties.getStringProperty(v5, "message");
      v4.evaluation = ProjectProperties.getBooleanProperty(v5, "eval", true);
      v4.expired = ProjectProperties.getBooleanProperty(v5, "overLimit", true);
      v4.productName = ProjectProperties.getStringProperty(v5, "statusMessage");
      v4.dirty = false;
      return v4;
   }
}
