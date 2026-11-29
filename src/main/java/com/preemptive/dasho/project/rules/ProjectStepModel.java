package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.engine.protection.TamperResponse;
import java.util.List;
import java.util.Properties;

public abstract class ProjectStepModel
implements BuildContext {
    public TamperResponse response;
    public MatchPlacement where;
    public boolean sendMessage;
    public String name;
    public String action;
    public List<CheckLocationTypeAdapter> items;

    public void setAction(String param1) {
        this.action = param1;
    }

    @Override
    public String getProperty(String param1) {
        return this.getProperties().getProperty(param1);
    }

    @Override
    public void setProperty(String param1, String param2) {
        int v3 = -1;
        switch (param1.hashCode()) {
            case -1422950858: {
                if (!param1.equals("action")) break;
                v3 = 0;
                break;
            }
            case -896505829: {
                if (!param1.equals("source")) break;
                v3 = 1;
            }
        }
        switch (v3) {
            case 0:
            case 1: {
                this.setAction(param2);
                return;
            }
        }
    }

    @Override
    public Properties getProperties() {
        Properties v1 = new Properties();
        if (this.response != null) {
            v1.setProperty("response", this.response.getOptionName());
        }
        v1.setProperty("sendMessage", Boolean.toString(this.sendMessage));
        if (this.where != null) {
            v1.setProperty("where", this.where.getName());
        }
        return v1;
    }

    @Override
    public TamperResponse getResponse() {
        return this.response;
    }

    @Override
    public void setResponse(TamperResponse param1) {
        this.response = param1;
    }

    @Override
    public MatchPlacement getScope() {
        return this.where;
    }

    @Override
    public void setScope(MatchPlacement param1) {
        this.where = param1;
    }

    @Override
    public boolean isSendMessage() {
        return this.sendMessage;
    }

    @Override
    public void setSendMessage(boolean param1) {
        this.sendMessage = param1;
    }

    @Override
    public String getEncoding() {
        return this.name;
    }

    @Override
    public void setEncoding(String param1) {
        this.name = param1;
    }

    @Override
    public List<CheckLocationTypeAdapter> getSourceFiles() {
        return this.items;
    }

    @Override
    public void setSourceFiles(List<CheckLocationTypeAdapter> param1) {
        this.items = param1;
    }
}
