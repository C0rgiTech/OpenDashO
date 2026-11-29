package com.preemptive.dasho;

import com.preemptive.dasho.ClassIconRegistry;
import java.net.URL;
import java.util.HashMap;
import javax.swing.ImageIcon;

public class IconLoader {
    private static final HashMap<String, ImageIcon> iconCache = new HashMap();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static ImageIcon loadIcon(String param0) {
        if (param0.indexOf(47) < 0) {
            param0 = "/com/preemptive/dasho/gui/icons/" + param0;
        }
        HashMap<String, ImageIcon> v1 = iconCache;
        synchronized (v1) {
            ImageIcon v2;
            block5: {
                URL v3;
                block4: {
                    v2 = iconCache.get(param0);
                    if (v2 != null) return v2;
                    v3 = ClassIconRegistry.class.getResource(param0);
                    if (v3 != null) break block4;
                    System.err.println("Error loading icon: " + param0);
                    break block5;
                }
                v2 = new ImageIcon(v3);
                iconCache.put(param0, v2);
            }
            return v2;
        }
    }
}

