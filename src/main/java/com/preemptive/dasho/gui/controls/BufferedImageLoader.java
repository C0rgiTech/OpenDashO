package com.preemptive.dasho.gui.controls;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import javax.imageio.ImageIO;

public class BufferedImageLoader {
    private static final HashMap<String, BufferedImage> imageCache = new HashMap();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static BufferedImage loadImage(String param0) {
        if (param0.indexOf(47) < 0) {
            param0 = "/com/preemptive/dasho/gui/images/" + param0;
        }
        HashMap<String, BufferedImage> v1 = imageCache;
        synchronized (v1) {
            BufferedImage v2;
            block8: {
                block7: {
                    URL v3;
                    block6: {
                        v2 = imageCache.get(param0);
                        if (v2 != null) return v2;
                        v3 = BufferedImageLoader.class.getResource(param0);
                        if (v3 != null) break block6;
                        break block7;
                    }
                    try {
                        v2 = ImageIO.read(v3);
                        imageCache.put(param0, v2);
                        break block8;
                    }
                    catch (IOException iOException) {}
                    System.err.println("Error loading image: " + param0);
                    break block8;
                }
                System.err.println("Error loading image: " + param0);
            }
            return v2;
        }
    }
}
