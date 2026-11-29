package com.preemptive.dasho;

import com.preemptive.dasho.HyperlinkMatcher;
import com.preemptive.dasho.UrlLauncher;
import java.net.URL;
import javax.swing.JOptionPane;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;

public class HyperlinkActionListener
implements HyperlinkListener {
    private final HyperlinkMatcher[] handlers;

    public HyperlinkActionListener(HyperlinkMatcher ... param1) {
        this.handlers = param1;
    }

    @Override
    public void hyperlinkUpdate(HyperlinkEvent param1) {
        if (param1.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
            block4: {
                HyperlinkMatcher v6;
                String v2 = param1.getDescription();
                HyperlinkMatcher[] hyperlinkMatcherArray = this.handlers;
                int v4 = hyperlinkMatcherArray.length;
                int v5 = 0;
                boolean bl = true;
                do {
                    if (!bl || (bl = false) || !true) {
                        ++v5;
                    }
                    if (v5 >= v4) break block4;
                } while (!(v6 = hyperlinkMatcherArray[v5]).canHandle(v2));
                return;
            }
            URL uRL = param1.getURL();
            if (!UrlLauncher.isDesktopSupported()) {
                JOptionPane.showMessageDialog(null, "Unable to open to: " + uRL);
                return;
            }
            UrlLauncher.tryOpenUrl(uRL);
        }
    }
}

