package com.preemptive.dasho.android;
import com.preemptive.dasho.app.PluginVersion;
import com.preemptive.dasho.app.PluginVersionMessage;


public class GradleBuildMessage extends PluginVersionMessage {
   public GradleBuildMessage(PluginVersion param1, PluginVersion param2) {
      super(param1, param2, "Build from Gradle", "dashoGradlePluginVersion");
   }
}
