package com.preemptive.dasho;

import com.preemptive.dasho.XmlDocument;

public interface ProgressListener {
    public void addProject(XmlDocument var1);

    public void removeProject(XmlDocument var1);

    public void addProjectEntry(XmlDocument var1, String var2);

    public void addProjectDirectory(XmlDocument var1, String var2);

    public void removeProjectEntry(XmlDocument var1, String var2);
}

