package com.preemptive.dasho.app;

import com.preemptive.dasho.project.rules.AbstractInjectableRule;
import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.project.rules.MatchPlacement;
import com.preemptive.dasho.engine.protection.TamperResponse;
import java.util.List;
import java.util.Properties;

public class ProgramExecutionTask
extends AbstractInjectableRule {
    private String command;
    private String arguments;
    private String workingDirectory;
    private String output;

    public ProgramExecutionTask() {
        super(AbstractInjectableRule.InjectableKind.TAMPER_CHECK);
    }

    public ProgramExecutionTask(TamperResponse param1, MatchPlacement param2, boolean param3, String param4, String param5, List<CheckLocationTypeAdapter> param6) {
        super(AbstractInjectableRule.InjectableKind.TAMPER_CHECK, param1, param2, param3, param4, param5, param6);
    }

    public String getCommand() {
        return this.command;
    }

    public void setCommand(String param1) {
        this.command = param1;
    }

    public String getArguments() {
        return this.arguments;
    }

    public void setArguments(String param1) {
        this.arguments = param1;
    }

    public String getWorkingDirectory() {
        return this.workingDirectory;
    }

    public void setWorkingDirectory(String param1) {
        this.workingDirectory = param1;
    }

    public String getOutput() {
        return this.output;
    }

    public void setOutput(String param1) {
        this.output = param1;
    }

    @Override
    public Properties getProperties() {
        Properties v1 = super.getProperties();
        if (this.command != null) {
            v1.setProperty("alias", this.command);
        }
        if (this.arguments != null) {
            v1.setProperty("storepass", this.arguments);
        }
        if (this.workingDirectory != null) {
            v1.setProperty("keystore", this.workingDirectory);
        }
        if (this.output == null) return v1;
        v1.setProperty("storetype", this.output);
        return v1;
    }

    @Override
   public void setProperty(String param1, String param2) {
      switch (param1) {
         case "alias":
            this.setCommand(param2);
            break;
         case "storepass":
            this.setArguments(param2);
            break;
         case "keystore":
            this.setWorkingDirectory(param2);
            break;
         case "storetype":
            this.setOutput(param2);
            break;
         default:
            super.setProperty(param1, param2);
      }
   }
}
