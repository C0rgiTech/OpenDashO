package com.preemptive.dasho.gui.wizard;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.support.logging.UserMessageListener;


public interface SupportJarWizardFactory {
   SupportJarWizard createWizard(UserMessageListener var1, ProductInfo var2);
}
