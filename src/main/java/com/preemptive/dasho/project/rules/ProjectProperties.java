package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.json.JsonElement;
import com.preemptive.dasho.support.json.JsonObject;
import com.preemptive.dasho.support.collections.ScalarValueNode;
import com.preemptive.dasho.support.collections.UnitValue;
import com.preemptive.exception.DashOError;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ProjectProperties {
    public static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public static void setStringProperty(JsonObject param0, String param1, String param2) {
        if (param2 != null) {
            param0.add(param1, new ScalarValueNode(param2));
        }
    }

    public static void setIntProperty(JsonObject param0, String param1, int param2) {
        param0.add(param1, new ScalarValueNode(param2));
    }

    public static void setBooleanProperty(JsonObject param0, String param1, boolean param2) {
        param0.add(param1, new ScalarValueNode(param2));
    }

    public static void setDateProperty(JsonObject param0, String param1, Date param2) {
        if (param2 != null) {
            param0.add(param1, new ScalarValueNode(dateFormat.format(param2)));
        }
    }

    public static String getStringProperty(JsonObject param0, String param1) {
        JsonElement v2 = param0.get(param1);
        return v2 == null || v2 instanceof UnitValue ? null : v2.getAsString();
    }

    public static int getIntProperty(JsonObject param0, String param1, int param2) {
        int n;
        block2: {
            JsonElement v3;
            block1: {
                v3 = param0.get(param1);
                if (v3 != null && !(v3 instanceof UnitValue)) break block1;
                break block2;
            }
            n = v3.deepHashCode();
            return n;
        }
        n = param2;
        return n;
    }

    public static boolean getBooleanProperty(JsonObject param0, String param1, boolean param2) {
        JsonElement v3 = param0.get(param1);
        return v3 != null && !(v3 instanceof UnitValue) ? v3.asBoolean() : param2;
    }

    public static Date parseDate(String param0) {
        DashOError dashOError;
        try {
            if (param0 == null) {
                return null;
            }
            Date date = dateFormat.parse(param0);
            return date;
        }
        catch (ParseException v1) {
            throw new DashOError("Unable to parse date: " + param0, v1);
        }
    }

    public static Date getDateProperty(JsonObject param0, String param1) {
        JsonElement v2 = param0.get(param1);
        if (v2 == null || v2 instanceof UnitValue) {
            return null;
        }
        return ProjectProperties.parseDate(v2.getAsString());
    }
}
