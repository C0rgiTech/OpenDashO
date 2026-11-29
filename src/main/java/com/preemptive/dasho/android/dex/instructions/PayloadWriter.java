package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.json.JsonArray;
import com.preemptive.dasho.support.json.JsonObject;
import com.preemptive.dasho.project.rules.ProjectProperties;
import java.util.List;

public abstract class PayloadWriter {
    public static void writeLicense(JsonObject param0, RegistrationPayload param1) {
        JsonObject v2 = new JsonObject();
        ProjectProperties.setStringProperty(v2, "token", param1.token);
        ProjectProperties.setStringProperty(v2, "key", param1.key);
        ProjectProperties.setStringProperty(v2, "email", param1.email);
        param0.add("license", v2);
    }

    public static void writeProduct(JsonObject param0, ProductPayload param1) {
        JsonObject v2 = new JsonObject();
        ProjectProperties.setIntProperty(v2, "code", param1.code);
        ProjectProperties.setStringProperty(v2, "version", param1.version);
        param0.add("product", v2);
    }

    public static void writeLicenseData(JsonObject param0, LicensePayload param1) {
        JsonObject v2 = new JsonObject();
        ProjectProperties.setStringProperty(v2, "id", param1.stringField);
        JsonObject v3 = new JsonObject();
        LicensePayload.FeaturePayload v4 = param1.features;
        boolean v5 = false;
        if (v4.featureList != null && !v4.featureList.isEmpty()) {
            v5 = true;
            JsonArray v6 = new JsonArray();
            for (String v8 : v4.featureList) {
                if (v8 == null) continue;
                v6.addString(v8);
            }
            v3.add("ip", v6);
        }
        if (v4.featureName != null) {
            v5 = true;
            ProjectProperties.setStringProperty(v3, "mac", v4.featureName);
        }
        if (v5) {
            v2.add("network", v3);
        }
        ProjectProperties.setStringProperty(v2, "username", param1.product);
        ProjectProperties.setStringProperty(v2, "locale", param1.edition);
        param0.add("client", v2);
    }

    public static void writeKey(JsonObject param0, KeyPayload param1) {
        JsonObject v2 = new JsonObject();
        ProjectProperties.setStringProperty(v2, "locale", param1.key);
        param0.add("client", v2);
    }

    public static class KeyPayload {
        public String key;
    }

    public static class LicensePayload {
        public String stringField;
        public final FeaturePayload features = new FeaturePayload();
        public String product;
        public String edition;

        public static class FeaturePayload {
            public List<String> featureList;
            public String featureName;
        }
    }

    public static class ProductPayload {
        public int code;
        public String version;
    }

    public static class RegistrationPayload {
        public String token;
        public String key;
        public String email;
    }
}
