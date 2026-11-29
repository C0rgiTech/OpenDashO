package com.preemptive.dasho.gui.controls;
import com.preemptive.dasho.gui.wizard.WizardContainer;
import com.preemptive.dasho.project.rules.HyperlinkMatcher;


import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkEvent.EventType;

public class LinkActionListener extends HyperlinkActionListener {
   private final WizardContainer outer;

   public LinkActionListener(WizardContainer param1) {
      super(new HyperlinkMatcher[0]);
      this.outer = param1;
   }

   @Override
   public void hyperlinkUpdate(HyperlinkEvent param1) {
      if (param1.getEventType() == EventType.ACTIVATED) {
         var v2 = param1.getDescription();
         switch (v2) {
            case "activate":
            case "relaunch_jetty":
            case "browser":
               WizardContainer.getAssistant(this.outer).checkForUpdates();
               WizardContainer.setInitialState(this.outer);
               WizardContainer.showActivationMessage(this.outer);
               break;
            case "manual":
               WizardContainer.getAssistant(this.outer).checkForUpdates();
               WizardContainer.setActivatedFlag(this.outer, WizardContainer.isFinishAllowed());
               break;
            case "manual_non_standard":
               WizardContainer.setActivatedFlag(this.outer, false);
               break;
            case "manual_browser":
               WizardContainer.resetState(this.outer);
               break;
            case "copy_manual":
               WizardContainer.setTokenField(this.outer, WizardContainer.getActivationUrl(this.outer).toString());
               break;
            case "launch_manual":
               WizardContainer.setUrl(this.outer, WizardContainer.getActivationUrl(this.outer));
               break;
            case "copy_support":
               WizardContainer.setTokenField(this.outer, "https://www.preemptive.com/support/dasho-support");
         }
      }
   }
}
