package com.preemptive.dasho.support.logging;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.project.rules.PropertiesMessage;
import com.preemptive.dasho.support.validation.CheckFrequency;


public class BuildFailedMessage extends PropertiesMessage {
   public BuildFailedMessage(TaskProgressReporter.TaskPhase param1) {
      super("Build Failed", CheckFrequency.EACH_TIME);
      this.properties.put("Stage", TaskProgressReporter.TaskPhase.accessDisplayName(param1));
   }
}
