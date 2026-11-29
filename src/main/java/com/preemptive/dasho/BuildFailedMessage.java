package com.preemptive.dasho;

public class BuildFailedMessage extends PropertiesMessage {
   public BuildFailedMessage(TaskProgressReporter.TaskPhase param1) {
      super("Build Failed", CheckFrequency.EACH_TIME);
      this.properties.put("Stage", TaskProgressReporter.TaskPhase.accessDisplayName(param1));
   }
}
