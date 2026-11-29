package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ClientCookie;
import com.preemptive.dasho.SetCookie;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DateRangeEntry
implements SetCookie,
ClientCookie,
Cloneable,
Serializable {
    private static final long serialVersionUID = -3869795591041535538L;
    private final String label;
    private Map<String, String> description;
    private String name;
    private String type;
    private String enabled;
    private Date startDate;
    private String endDate;
    private boolean optionIds;
    private int optionCount;
    private Date properties;

    public DateRangeEntry(String param1, String param2) {
        ArgumentAssertions.checkNotNull(param1, "Name");
        this.label = param1;
        this.description = new HashMap<String, String>();
        this.name = param2;
    }

    @Override
    public String getLabel() {
        return this.label;
    }

    @Override
    public String getValue() {
        return this.name;
    }

    @Override
    public void setComment(String param1) {
        this.type = param1;
    }

    @Override
    public Date getStartDate() {
        return this.startDate;
    }

    @Override
    public void setExpiryDate(Date param1) {
        this.startDate = param1;
    }

    @Override
    public String getDescription() {
        return this.enabled;
    }

    @Override
    public void setDomain(String param1) {
        if (param1 != null) {
            this.enabled = param1.toLowerCase(Locale.ROOT);
            return;
        }
        this.enabled = null;
    }

    @Override
    public String getPath() {
        return this.endDate;
    }

    @Override
    public void setPath(String param1) {
        this.endDate = param1;
    }

    @Override
    public boolean isEnabled() {
        return this.optionIds;
    }

    @Override
    public void setEnabled(boolean param1) {
        this.optionIds = param1;
    }

    @Override
    public int[] getIdentifierValues() {
        return null;
    }

    @Override
    public int getOptionCount() {
        return this.optionCount;
    }

    @Override
    public void setOptionCount(int param1) {
        this.optionCount = param1;
    }

    @Override
    public boolean isAfterStart(Date param1) {
        ArgumentAssertions.checkNotNull(param1, "Date");
        if (this.startDate == null) return false;
        if (this.startDate.getTime() > param1.getTime()) return false;
        return true;
    }

    public Date getEndDate() {
        return this.properties;
    }

    public void setEndDate(Date param1) {
        this.properties = param1;
    }

    public void setLabelAndDescription(String param1, String param2) {
        this.description.put(param1, param2);
    }

    @Override
    public String getAttribute(String param1) {
        return this.description.get(param1);
    }

    @Override
    public boolean containsAttribute(String param1) {
        return this.description.containsKey(param1);
    }

    public Object clone() throws CloneNotSupportedException {
        DateRangeEntry v1 = (DateRangeEntry)super.clone();
        v1.description = new HashMap<String, String>(this.description);
        return v1;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("[version: ");
        v1.append(Integer.toString(this.optionCount));
        v1.append("]");
        v1.append("[name: ");
        v1.append(this.label);
        v1.append("]");
        v1.append("[value: ");
        v1.append(this.name);
        v1.append("]");
        v1.append("[domain: ");
        v1.append(this.enabled);
        v1.append("]");
        v1.append("[path: ");
        v1.append(this.endDate);
        v1.append("]");
        v1.append("[expiry: ");
        v1.append(this.startDate);
        v1.append("]");
        return v1.toString();
    }
}

