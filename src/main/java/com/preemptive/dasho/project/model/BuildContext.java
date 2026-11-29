package com.preemptive.dasho.project.model;

import com.preemptive.dasho.project.rules.MatchPlacement;
import com.preemptive.dasho.engine.protection.TamperResponse;
import java.util.List;
import java.util.Properties;

public interface BuildContext {
    public String getDisplayName();

    public Properties getProperties();

    public String getProperty(String var1);

    public void setProperty(String var1, String var2);

    public TamperResponse getResponse();

    public void setResponse(TamperResponse var1);

    public MatchPlacement getScope();

    public void setScope(MatchPlacement var1);

    public void setSourceFiles(List<CheckLocationTypeAdapter> var1);

    public List<CheckLocationTypeAdapter> getSourceFiles();

    public boolean isSendMessage();

    public void setSendMessage(boolean var1);

    public String getEncoding();

    public void setEncoding(String var1);
}
