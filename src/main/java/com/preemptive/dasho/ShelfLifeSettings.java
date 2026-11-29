package com.preemptive.dasho;

import com.preemptive.dasho.InjectionSettings;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.dox.model.InjectionType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.PropertyType;
import com.preemptive.dasho.dox.model.ShelfLifeType;
import java.text.DateFormat;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Properties;

public final class ShelfLifeSettings {
    private final ObjectFactory objectFactory;
    private final Project project;
    private final InjectionSettings injectionSettings;

    public ShelfLifeSettings(Project param1, ObjectFactory param2) {
        this.project = param1;
        this.objectFactory = param2;
        this.injectionSettings = param1.getInjectionSettings();
    }

    public void setKey(String param1) {
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 == null) {
            v2 = this.createShelfLife();
        }
        v2.setKey(StringUtils.isNumeric(param1) ? null : param1);
        this.removeIfEmpty(v2);
    }

    public String getKey() {
        String v1 = null;
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 != null) {
            v1 = v2.getKey();
        }
        return !StringUtils.isNumeric(v1) ? v1 : null;
    }

    public void setDate(String param1) {
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 == null) {
            v2 = this.createShelfLife();
        }
        v2.setDate(StringUtils.isNumeric(param1) ? null : param1);
        v2.setPeriod(null);
        this.removeIfEmpty(v2);
    }

    public String getDate() {
        String v1 = null;
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 != null) {
            v1 = v2.getDate();
        }
        return StringUtils.isNumeric(v1) ? null : v1;
    }

    public void setWarningDate(String param1) {
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 == null) {
            v2 = this.createShelfLife();
        }
        v2.setWarningDate(StringUtils.isNumeric(param1) ? null : param1);
        v2.setWarningPeriod(null);
        this.removeIfEmpty(v2);
    }

    public String getWarningDate() {
        String v1;
        block0: {
            v1 = null;
            ShelfLifeType v2 = this.findShelfLife();
            if (v2 == null) break block0;
            v1 = v2.getWarningDate();
        }
        return StringUtils.isNumeric(v1) ? null : v1;
    }

    public void setPeriod(String param1) {
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 == null) {
            v2 = this.createShelfLife();
        }
        v2.setPeriod(StringUtils.isNumeric(param1) ? null : param1);
        v2.setDate(null);
        this.removeIfEmpty(v2);
    }

    public String getPeriod() {
        String v1 = null;
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 != null) {
            v1 = v2.getPeriod();
        }
        return StringUtils.isNumeric(v1) ? null : v1;
    }

    public void setWarningPeriod(String param1) {
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 == null) {
            v2 = this.createShelfLife();
        }
        v2.setWarningPeriod(StringUtils.isNumeric(param1) ? null : param1);
        v2.setWarningDate(null);
        this.removeIfEmpty(v2);
    }

    public String getWarningPeriod() {
        String v1 = null;
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 != null) {
            v1 = v2.getWarningPeriod();
        }
        return StringUtils.isNumeric(v1) ? null : v1;
    }

    public Properties getProperties() {
        List<PropertyType> v3;
        Properties v1 = new Properties();
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 != null && (v3 = v2.getProperty()) != null) {
            for (PropertyType v5 : v3) {
                v1.setProperty(v5.getName(), v5.getValue());
            }
        }
        return v1;
    }

    public void setProperties(Properties param1) {
        ShelfLifeType v2 = this.findShelfLife();
        if (v2 == null) {
            v2 = this.createShelfLife();
        }
        List v3 = v2.getProperty();
        v3.clear();
        if (param1 != null && !param1.isEmpty()) {
            for (Object v5 : param1.keySet()) {
                PropertyType v6 = this.objectFactory.createPropertyType();
                String v7 = (String)v5;
                v6.setName(v7);
                v6.setValue(param1.getProperty(v7));
                v3.add(v6);
            }
        }
        this.removeIfEmpty(v2);
    }

    public static boolean isValidDate(String param0) {
        return StringUtils.isNumeric(param0) || ShelfLifeSettings.parseDate(param0) != null;
    }

    public static Date parseDate(String param0) {
        Date v1 = null;
        if (!StringUtils.isNumeric(param0)) {
            ParsePosition v2 = new ParsePosition(0);
            v1 = ShelfLifeSettings.getDateFormat().parse(param0, v2);
            if (v1 != null && v2.getIndex() != param0.length()) {
                v1 = null;
            }
        }
        return v1;
    }

    public static boolean isValidPeriod(String param0) {
        boolean bl;
        try {
            bl = StringUtils.isNumeric(param0) || Integer.parseInt(param0) >= 0;
        }
        catch (NumberFormatException numberFormatException) {
            return false;
        }
        return bl;
    }

    public static int parsePeriod(String param0) {
        int n;
        try {
            n = StringUtils.isNumeric(param0) ? -1 : Integer.parseInt(param0);
        }
        catch (NumberFormatException numberFormatException) {
            return -1;
        }
        return n;
    }

    private final ShelfLifeType findShelfLife() {
        InjectionType v1 = this.injectionSettings.getInjection();
        if (v1 == null) {
            return null;
        }
        ShelfLifeType shelfLifeType = v1.getShelflife();
        return shelfLifeType;
    }

    private final ShelfLifeType createShelfLife() {
        InjectionType v1 = this.injectionSettings.getInjection();
        if (v1 == null) {
            v1 = this.injectionSettings.createInjection();
            v1.setOption("off");
        }
        ShelfLifeType v2 = this.project.getObjectFactory().createShelfLifeType();
        v1.setShelflife(v2);
        return v2;
    }

    private static DateFormat getDateFormat() {
        return new SimpleDateFormat("MM/dd/yyyy");
    }

    public final void removeIfEmpty(ShelfLifeType param1) {
        InjectionType v3;
        List v2;
        if (param1 != null && param1.getPeriod() == null && param1.getWarningPeriod() == null && StringUtils.isNumeric(param1.getDate()) && StringUtils.isNumeric(param1.getWarningDate()) && StringUtils.isNumeric(param1.getKey()) && ((v2 = param1.getProperty()) == null || v2.isEmpty()) && (v3 = this.injectionSettings.getInjection()) != null) {
            v3.setShelflife(null);
            this.injectionSettings.cleanupIfEmpty();
        }
    }
}

