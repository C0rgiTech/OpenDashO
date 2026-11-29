package com.preemptive.dasho.app;

import com.preemptive.dasho.support.logging.DashORuntimeException2;
import com.preemptive.dasho.android.dex.InnerKey;
import com.preemptive.dasho.support.json.JsonDeserializer;
import com.preemptive.dasho.support.json.JsonElement;
import com.preemptive.dasho.support.json.JsonObject;
import com.preemptive.dasho.project.rules.ProjectProperties;
import java.lang.reflect.Type;

public class UpdateCheckResult {
    private boolean newAvailable;
    private String message;

    public boolean isNewVersionAvailable() {
        return this.newAvailable;
    }

    public String getMessage() {
        return this.message;
    }

    public static /* synthetic */ boolean compareAvailability(UpdateCheckResult param0, boolean param1) {
        param0.newAvailable = param1;
        return param1;
    }

    public static /* synthetic */ String resolveMessage(UpdateCheckResult param0, String param1) {
        param0.message = param1;
        return param1;
    }

    public static class Deserializer
    implements JsonDeserializer<UpdateCheckResult> {
        @Override
        public UpdateCheckResult deserialize(JsonElement param1, Type param2, InnerKey param3) throws DashORuntimeException2 {
            UpdateCheckResult v4 = new UpdateCheckResult();
            JsonObject v5 = param1.getAsJsonObject();
            UpdateCheckResult.compareAvailability(v4, ProjectProperties.getBooleanProperty(v5, "new_available", false));
            UpdateCheckResult.resolveMessage(v4, ProjectProperties.getStringProperty(v5, "message"));
            return v4;
        }
    }
}
