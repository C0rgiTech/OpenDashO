package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.logging.SeverityMessage;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public final class MessageCountModel {
    private final PropertyChangeSupport changeSupport = new PropertyChangeSupport(this);
    private int errorCount;
    private int warningCount;
    private int infoCount;

    public String toString() {
        return MessageCountModel.appendCount(MessageCountModel.appendCount(MessageCountModel.appendCount(new StringBuilder(" "), this.errorCount, "error").append(", "), this.warningCount, "warning").append(", "), this.infoCount, "info").toString();
    }

    public final void addPropertyChangeListener(PropertyChangeListener param1) {
        this.changeSupport.addPropertyChangeListener(param1);
    }

    public boolean hasErrors() {
        return this.errorCount > 0 || this.warningCount > 0;
    }

    public final void record(SeverityMessage param1) {
        this.applyCount(param1, 1);
    }

    private final void applyCount(SeverityMessage param1, int param2) {
        switch (param1.getSeverity()) {
            case 0: {
                this.setErrorCount(this.errorCount + param2);
                break;
            }
            case 1: {
                this.setWarningCount(this.warningCount + param2);
                break;
            }
            case 2: {
                this.setInfoCount(this.infoCount + param2);
                break;
            }
            default: {
                throw new IllegalStateException(param1.getClass().getName());
            }
        }
    }

    private final void applyCountByName(String param1, int param2, int param3) {
        this.changeSupport.firePropertyChange(param1, param2, param3);
    }

    public final void fireChanged() {
        this.setErrorCount(0);
        this.setWarningCount(0);
        this.setInfoCount(0);
    }

    public final void setErrorCount(int param1) {
        if (param1 != this.errorCount) {
            int v2 = this.errorCount;
            this.errorCount = param1;
            this.applyCountByName("errors", v2, param1);
        }
    }

    public final void setWarningCount(int param1) {
        if (param1 != this.warningCount) {
            int v2 = this.warningCount;
            this.warningCount = param1;
            this.applyCountByName("warnings", v2, param1);
        }
    }

    public final void setInfoCount(int param1) {
        if (param1 != this.infoCount) {
            int v2 = this.infoCount;
            this.infoCount = param1;
            this.applyCountByName("infos", v2, param1);
        }
    }

    private static StringBuilder appendCount(StringBuilder param0, int param1, String param2) {
        param0.append(param1).append(' ').append(param2);
        if (param1 != 1) {
            param0.append('s');
        }
        return param0;
    }
}
