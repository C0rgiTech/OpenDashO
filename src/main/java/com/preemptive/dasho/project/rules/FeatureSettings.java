package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.project.model.AnnotationModel;
import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.engine.TaskStatus;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;

public class FeatureSettings {
    private static final Properties properties = new Properties();
    private final HashMap<String, FeatureEntry> featureMap = new HashMap();
    private Properties defaults = new Properties();
    private final FeatureSettings parent;
    private int featureCount = 0;

    public FeatureSettings(FeatureSettings param1) {
        this.parent = param1;
    }

    public final void setProperty(String param1, String param2) {
        this.setFeatureProperty(param1, param2, null);
    }

    public final void setFeatureProperty(String param1, String param2, TaskStatus param3) {
        if (param1 == null) {
            throw new NullPointerException("key == null");
        }
        param1 = properties.getProperty(param1, param1);
        if (!StringUtils.isNumeric(param2)) {
            this.featureMap.put(param1, new FeatureEntry(param2, param3));
            return;
        }
        this.featureMap.remove(param1);
    }

    private final FeatureEntry getFeature(String param1) {
        if (param1 == null) {
            return null;
        }
        FeatureEntry v2 = this.featureMap.get(param1);
        if (v2 == null || StringUtils.isNumeric(v2.getName())) {
            if (this.parent == null) {
                return null;
            }
            FeatureEntry featureEntry = this.parent.getFeature(param1);
            v2 = featureEntry;
        }
        if (v2 == null) return null;
        if (StringUtils.isNumeric(v2.getName())) return null;
        FeatureEntry featureEntry = v2;
        return featureEntry;
    }

    public boolean isOverridden(String param1) {
        FeatureEntry v2 = this.getFeature(param1);
        if (v2 == null) return false;
        return true;
    }

    public boolean hasFeature(String param1) {
        FeatureEntry v2 = this.getFeature(param1);
        if (v2 == null) {
            return false;
        }
        v2.reset();
        return true;
    }

    public String getProperty(String param1) {
        FeatureEntry v2 = this.getFeature(param1);
        if (v2 == null) {
            return null;
        }
        String string = v2.getWhere();
        return string;
    }

    public final int getFeatureIndex(String param1) {
        return this.getIntProperty(param1, 0, false);
    }

    public final int getIntProperty(String param1, int param2, boolean param3) {
        String v4 = this.getProperty(param1 + ".where");
        int v5 = param2;
        if (v4 != null && v4.length() > 0) {
            if (v4.equals("Beginning")) {
                v5 = 0;
            } else if (v4.equals("End")) {
                v5 = 1;
            } else if (param3 && v4.equals("BeginningAndEnd")) {
                v5 = 2;
            }
        }
        return v5;
    }

    public final Properties getProperties() {
        Properties properties;
        if (this.defaults.isEmpty() && this.parent != null) {
            properties = this.parent.getProperties();
            return properties;
        }
        properties = this.defaults;
        return properties;
    }

    public final void setDefaults(Properties param1) {
        if (param1 == null) {
            this.defaults.clear();
            return;
        }
        this.defaults = param1;
    }

    public final boolean readSettings(ProjectItemProvider param1) {
        boolean v2 = false;
        Iterator<? extends AnnotationModel> v3 = param1.getAnnotations().iterator();
        while (true) {
            String v5;
            AnnotationModel v4;
            if (v3.hasNext()) {
                v4 = v3.next();
                v5 = v4.getName();
                if (v5.startsWith("Feature")) {
                    v5 = v5 + this.featureCount++;
                }
                if (this.featureMap.get(v5) != null) {
                    v2 = true;
                }
            } else {
                return v2;
            }
            this.setFeatureProperty(v5, "true", v4);
            String v6 = v4.getValue();
            if (v6 != null) {
                this.setFeatureProperty(v5 + ".value", v6, v4);
            }
            this.writeFeature(v5, v4.getProperties(), v4);
            TaskProgressReporter.onEncryptionStart();
        }
    }

    public final boolean writeSettings(BuildContext param1, TaskStatus param2) {
        boolean v3 = false;
        String v4 = param1.getDisplayName();
        if (this.featureMap.get(v4) != null) {
            v3 = true;
        }
        this.setProperty(v4, "true");
        this.writeFeature(v4, param1.getProperties(), param2);
        return v3;
    }

    private final void writeFeature(String param1, Properties param2, TaskStatus param3) {
        if (!param2.isEmpty()) {
            Enumeration<Object> v4 = param2.keys();
            while (v4.hasMoreElements()) {
                String v5 = (String)v4.nextElement();
                String v6 = param2.getProperty(v5);
                if (StringUtils.isNumeric(v6)) continue;
                this.setFeatureProperty(param1 + "." + v5, v6, param3);
            }
        }
    }

    static {
        properties.setProperty("ExpiryCheck.value", "ExpiryCheck.action");
        properties.setProperty("ExpiryKeyFile.value", "ExpiryKeyFile");
        properties.setProperty("ExpiryTokenSource.value", "ExpiryTokenSource");
        properties.setProperty("StartDateSource.value", "StartDateSource");
        properties.setProperty("ExpiryDate.value", "ExpiryDate");
        properties.setProperty("ExpiryPeriod.value", "ExpiryPeriod");
        properties.setProperty("WarningDate.value", "WarningDate");
        properties.setProperty("WarningPeriod.value", "WarningPeriod");
    }

    private static class FeatureEntry {
        private final String name;
        private final TaskStatus value;

        public FeatureEntry(String param1, TaskStatus param2) {
            this.name = param1;
            this.value = param2;
        }

        public String getName() {
            return this.name;
        }

        public void reset() {
            if (this.value != null) {
                this.value.markConfigured();
            }
        }

        public String getWhere() {
            this.reset();
            return this.name;
        }

        public String toString() {
            return this.name;
        }
    }
}
