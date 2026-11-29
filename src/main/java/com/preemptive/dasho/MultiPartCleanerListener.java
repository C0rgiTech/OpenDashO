package com.preemptive.dasho;

import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.MultiPartFormData;
import javax.servlet.ServletRequestEvent;
import javax.servlet.ServletRequestListener;

public class MultiPartCleanerListener
implements ServletRequestListener {
    public static final MultiPartCleanerListener INSTANCE = new MultiPartCleanerListener();

    @Override
    public void requestDestroyed(ServletRequestEvent param1) {
        MultiPartFormData v2 = (MultiPartFormData)param1.getServletRequest().getAttribute("org.eclipse.jetty.multiParts");
        if (v2 == null) return;
        ContextHandler.Context v3 = v2.getContext();
        if (v3 != param1.getServletContext()) return;
        try {
            v2.close();
            return;
        }
        catch (Throwable v4) {
            param1.getServletContext().log("Errors deleting multipart tmp files", v4);
            return;
        }
    }

    @Override
    public void requestInitialized(ServletRequestEvent param1) {
    }
}

