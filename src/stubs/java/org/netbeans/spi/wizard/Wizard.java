package org.netbeans.spi.wizard;

/**
 * Minimal stand-in for the NetBeans Wizard class. The real artifact ships in
 * the DashO distribution's lib/ directory, which is not available here; only
 * the members this jar actually references are declared.
 */
public class Wizard {

    public Wizard() {
    }

    public static String createVersion(String id) {
        return null;
    }
}
