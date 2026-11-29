package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.support.logging.DashORuntimeException2;
import com.preemptive.dasho.android.dex.InnerKey;
import com.preemptive.dasho.support.json.JsonDeserializer;
import com.preemptive.dasho.support.json.JsonElement;
import com.preemptive.dasho.support.json.JsonObject;
import com.preemptive.dasho.project.rules.ProjectProperties;
import com.preemptive.dasho.support.collections.UnitValue;
import java.lang.reflect.Type;

public class LicenseResponse {
    public transient int httpStatus;
    public final ResultInfo result = new ResultInfo();
    public LicenseInfo license;

    public static class Deserializer
    implements JsonDeserializer<LicenseResponse> {
        @Override
        public LicenseResponse deserialize(JsonElement param1, Type param2, InnerKey param3) throws DashORuntimeException2 {
            LicenseResponse v4 = new LicenseResponse();
            JsonObject v5 = param1.getAsJsonObject();
            JsonElement v6 = v5.getAsJsonObject("result");
            ResultInfo v7 = v4.result;
            v7.code = ProjectProperties.getIntProperty((JsonObject)v6, "code", -1);
            v7.message = ProjectProperties.getStringProperty((JsonObject)v6, "message");
            v6 = v5.get("license");
            if (v6 != null && !(v6 instanceof UnitValue)) {
                Object v10;
                LicenseInfo v8;
                JsonObject v12 = v6.getAsJsonObject();
                v4.license = v8 = new LicenseInfo();
                v8.version = ProjectProperties.getIntProperty(v12, "version", -1);
                v8.type = ProjectProperties.getStringProperty(v12, "type");
                v8.flavor = ProjectProperties.getStringProperty(v12, "flavor");
                v8.token = ProjectProperties.getStringProperty(v12, "token");
                v8.maskedKey = ProjectProperties.getStringProperty(v12, "masked_key");
                v8.registrationEmail = ProjectProperties.getStringProperty(v12, "registration_email");
                v8.expiration = ProjectProperties.getStringProperty(v12, "expiration");
                v8.warning = ProjectProperties.getStringProperty(v12, "warning");
                JsonElement v9 = v12.get("user");
                if (!(v9 instanceof UnitValue)) {
                    v10 = v9.getAsJsonObject();
                    LicenseInfo.UserInfo v11 = v8.user;
                    v11.email = ProjectProperties.getStringProperty((JsonObject)v10, "email");
                }
                v8.instanceId = ProjectProperties.getStringProperty(v12, "instance_id");
                v9 = v12.getAsJsonObject("status");
                v10 = v8.status;
                ((LicenseInfo.StatusInfo)v10).overLimit = ProjectProperties.getBooleanProperty((JsonObject)v9, "over_limit", true);
                ((LicenseInfo.StatusInfo)v10).message = ProjectProperties.getStringProperty((JsonObject)v9, "message");
                v8.isEval = ProjectProperties.getBooleanProperty(v12, "is_eval", true);
            }
            return v4;
        }
    }

    public static class LicenseInfo {
        public int version;
        public String type;
        public String flavor;
        public String token;
        public String maskedKey;
        public String registrationEmail;
        public String expiration;
        public String warning;
        public boolean isEval;
        public final UserInfo user = new UserInfo();
        public String instanceId;
        public final StatusInfo status = new StatusInfo();

        public static class StatusInfo {
            public boolean overLimit;
            public String message;
        }

        public static class UserInfo {
            public String email;
        }
    }

    public static class ResultInfo {
        public int code;
        public String message;
    }
}
