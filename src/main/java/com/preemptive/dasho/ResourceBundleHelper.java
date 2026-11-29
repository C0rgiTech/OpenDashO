package com.preemptive.dasho;

import com.preemptive.dasho.IconLoader;
import com.preemptive.dasho.SwingComponentFactory;
import com.preemptive.dasho.UiMetrics;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Toolkit;
import java.util.Hashtable;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import javax.swing.AbstractButton;
import javax.swing.Action;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import javax.swing.text.JTextComponent;

public final class ResourceBundleHelper {
    private static String productName;
    private static String version;
    private static String buildDate;
    private static String vendor;
    private static ResourceBundle RESOURCE_BUNDLE;

    public static void setProductName(String param0) {
        productName = param0;
    }

    public static String getString(String param0) {
        try {
            String v1 = ResourceBundleHelper.getBundle().getString(param0);
            if (v1.length() <= 2) return v1;
            if (v1.startsWith("@") && v1.endsWith("@")) {
                v1 = UIManager.getString(v1.substring(1, v1.length() - 1));
                return v1;
            } else {
                if (!v1.startsWith("$") || !v1.endsWith("$")) return v1;
                v1 = ResourceBundleHelper.getString(v1.substring(1, v1.length() - 1));
            }
            return v1;
        }
        catch (MissingResourceException missingResourceException) {
            return null;
        }
    }

    public static String getVersion() {
        if (version == null) {
            version = UIManager.getString("OptionPane.okButtonText");
        }
        return version;
    }

    public static String getProductName() {
        if (buildDate == null) {
            buildDate = UIManager.getString("OptionPane.cancelButtonText");
        }
        return buildDate;
    }

    public static String getBuildDate() {
        if (vendor == null && (vendor = UIManager.getString("FormView.browseFileButtonText")).endsWith("...")) {
            vendor = vendor.substring(0, vendor.length() - 3) + "\u2026";
        }
        return vendor;
    }

    public static <T extends Action> T localizeAction(String param0, T param1) {
        String v2 = ResourceBundleHelper.getString(param0 + ".text");
        if (v2 != null) {
            param1.putValue("Name", v2);
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".icon")) != null) {
            param1.putValue("SmallIcon", v2.length() == 0 ? null : IconLoader.loadIcon(v2));
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".mnemonic")) != null) {
            param1.putValue("MnemonicKey", ResourceBundleHelper.getInt(v2));
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".accelerator")) != null) {
            param1.putValue("AcceleratorKey", KeyStroke.getKeyStroke((int)v2.charAt(0), Toolkit.getDefaultToolkit().getMenuShortcutKeyMask()));
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".tooltip")) == null) return param1;
        param1.putValue("ShortDescription", v2);
        return param1;
    }

    public static Component localizeComponent(String param0, Component param1) {
        return ResourceBundleHelper.localizeComponentWithText(param0, param1, null);
    }

    public static Component localizeComponentWithText(String param0, Component param1, String param2) {
        Object v4;
        String v3 = param1.getName();
        if (v3 != null) {
            v4 = param0 + "." + v3;
            if (param2 != null) {
                v4 = (String)v4 + "." + param2;
            }
            ResourceBundleHelper.setComponentText(param1, (String)v4);
            if (param1 instanceof Container && param1 instanceof JComponent) {
                ResourceBundleHelper.setJComponentText((String)v4, (JComponent)param1);
                if (param1 instanceof AbstractButton) {
                    ResourceBundleHelper.setButtonText((String)v4, (AbstractButton)param1);
                    if (param1 instanceof JMenuItem) {
                        ResourceBundleHelper.setMenuItemText((String)v4, (JMenuItem)param1);
                    }
                }
                if (param1 instanceof JLabel) {
                    ResourceBundleHelper.setLabelText((String)v4, (JLabel)param1);
                }
                if (param1 instanceof JFileChooser) {
                    ResourceBundleHelper.localizeFileChooser((String)v4, (JFileChooser)param1);
                }
                if (param1 instanceof JTextComponent) {
                    if (param1 instanceof JTextField) {
                        ResourceBundleHelper.setTextFieldText((String)v4, (JTextField)param1);
                    }
                    if (param1 instanceof JTextArea) {
                        ResourceBundleHelper.setTextAreaText((String)v4, (JTextArea)param1);
                    }
                    if (param1 instanceof JTextPane) {
                        ResourceBundleHelper.setTextPaneText((String)v4, (JTextPane)param1);
                    }
                }
                if (param1 instanceof JComboBox) {
                    ResourceBundleHelper.setComboBoxItems((String)v4, (JComboBox)param1);
                }
                if (param1 instanceof JSpinner) {
                    ResourceBundleHelper.localizeSpinner((String)v4, (JSpinner)param1);
                }
                if (param1 instanceof JSlider) {
                    ResourceBundleHelper.localizeSlider((String)v4, (JSlider)param1);
                }
            }
        }
        if (param1 instanceof JMenu) {
            v4 = (JMenu)param1;
            int v5 = ((JMenu)v4).getMenuComponentCount();
            for (int v6 = 0; v6 < v5; ++v6) {
                Component v7 = ((JMenu)v4).getMenuComponent(v6);
                ResourceBundleHelper.localizeComponent(param0, v7);
            }
            return param1;
        }
        if (!(param1 instanceof Container)) return param1;
        v4 = (Container)param1;
        int v5 = ((Container)v4).getComponentCount();
        for (int v6 = 0; v6 < v5; ++v6) {
            ResourceBundleHelper.localizeComponent(param0, ((Container)v4).getComponent(v6));
        }
        return param1;
    }

    private static void setComponentText(Component param0, String param1) {
        String v2 = ResourceBundleHelper.getString(param1 + ".font");
        if (v2 != null) {
            if (v2.equals("Awesome")) {
                param0.setFont(UiMetrics.getFont());
            } else {
                param0.setFont(Font.decode(v2));
            }
        }
    }

    private static void setJComponentText(String param0, JComponent param1) {
        String v2 = ResourceBundleHelper.getString(param0 + ".tooltip");
        if (v2 != null) {
            param1.setToolTipText(v2);
        }
    }

    private static void setTextPaneText(String param0, JTextPane param1) {
        String v2 = ResourceBundleHelper.getString(param0 + ".text");
        if (v2 != null) {
            param1.setText(v2);
        }
    }

    private static void setMenuItemText(String param0, JMenuItem param1) {
        String v2 = ResourceBundleHelper.getString(param0 + ".accelerator");
        if (v2 != null) {
            param1.setAccelerator(KeyStroke.getKeyStroke((int)v2.charAt(0), Toolkit.getDefaultToolkit().getMenuShortcutKeyMask()));
        }
    }

    private static void setButtonText(String param0, AbstractButton param1) {
        Insets v72;
        int v6;
        int v5;
        int v4;
        block35: {
            String v2;
            block36: {
                v2 = ResourceBundleHelper.getString(param0 + ".text");
                if (v2 != null) {
                    param1.setText(v2);
                }
                ResourceBundleHelper.setComponentText(param1, param0);
                v2 = ResourceBundleHelper.getString(param0 + ".mnemonic");
                if (v2 != null) {
                    param1.setMnemonic(ResourceBundleHelper.getInt(v2));
                }
                if ((v2 = ResourceBundleHelper.getString(param0 + ".displayedMnemonicIndex")) == null) break block36;
                try {
                    param1.setDisplayedMnemonicIndex(Integer.parseInt(v2));
                }
                catch (NumberFormatException v731) {
                    v731.printStackTrace(System.err);
                }
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".icon")) != null) {
                param1.setIcon(v2.length() == 0 ? null : IconLoader.loadIcon(v2));
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".selectedIcon")) != null) {
                param1.setSelectedIcon(v2.length() == 0 ? null : IconLoader.loadIcon(v2));
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".rolloverIcon")) != null) {
                param1.setRolloverIcon(v2.length() == 0 ? null : IconLoader.loadIcon(v2));
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".rolloverSelectedIcon")) != null) {
                param1.setRolloverSelectedIcon(v2.length() == 0 ? null : IconLoader.loadIcon(v2));
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".disabledIcon")) != null) {
                param1.setDisabledIcon(v2.length() == 0 ? null : IconLoader.loadIcon(v2));
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".disabledSelectedIcon")) != null) {
                param1.setDisabledSelectedIcon(v2.length() == 0 ? null : IconLoader.loadIcon(v2));
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".borderPainted")) != null) {
                param1.setBorderPainted(Boolean.parseBoolean(v2));
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".contentAreaFilled")) != null) {
                param1.setContentAreaFilled(Boolean.parseBoolean(v2));
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".rolloverEnabled")) != null) {
                param1.setRolloverEnabled(Boolean.parseBoolean(v2));
            }
            if (Boolean.parseBoolean(ResourceBundleHelper.getString(param0 + ".iconOnly"))) {
                SwingComponentFactory.configureButton(param1);
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".focusPainted")) != null) {
                param1.setFocusPainted(Boolean.parseBoolean(v2));
            }
            int v3 = -1;
            v4 = -1;
            v5 = -1;
            v6 = -1;
            v2 = ResourceBundleHelper.getString(param0 + ".margin" + "s");
            if (v2 != null) {
                try {
                    v6 = Integer.parseInt(v2);
                    v5 = v6;
                    v4 = v6;
                    v3 = v6;
                }
                catch (NumberFormatException v732) {
                    v732.printStackTrace(System.err);
                }
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".margin" + "Top")) != null) {
                try {
                    v3 = Integer.parseInt(v2);
                }
                catch (NumberFormatException v733) {
                    v733.printStackTrace(System.err);
                }
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".margin" + "Bottom")) != null) {
                try {
                    v4 = Integer.parseInt(v2);
                }
                catch (NumberFormatException v734) {
                    v734.printStackTrace(System.err);
                }
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".margin" + "Left")) != null) {
                try {
                    v5 = Integer.parseInt(v2);
                }
                catch (NumberFormatException v735) {
                    v735.printStackTrace(System.err);
                }
            }
            if ((v2 = ResourceBundleHelper.getString(param0 + ".margin" + "Right")) != null) {
                try {
                    v6 = Integer.parseInt(v2);
                }
                catch (NumberFormatException v736) {
                    v736.printStackTrace(System.err);
                }
            }
            if (v3 < 0 && v4 < 0 && v5 < 0) {
                if (v6 < 0) return;
            }
            if ((v72 = param1.getMargin()) == null) {
                v72 = new Insets(0, 0, 0, 0);
            }
            if (v3 < 0) break block35;
            v72.top = v3;
        }
        if (v4 >= 0) {
            v72.bottom = v4;
        }
        if (v5 >= 0) {
            v72.left = v5;
        }
        if (v6 >= 0) {
            v72.right = v6;
        }
        param1.setMargin(v72);
    }

    private static void setLabelText(String param0, JLabel param1) {
        int v3;
        String v2 = ResourceBundleHelper.getString(param0 + ".text");
        if (v2 != null) {
            param1.setText(v2);
        }
        if ((v3 = ResourceBundleHelper.getMnemonic(ResourceBundleHelper.getString(param0 + ".verticalAlignment"))) >= 0) {
            param1.setVerticalAlignment(v3);
        }
        if ((v3 = ResourceBundleHelper.getAccelerator(ResourceBundleHelper.getString(param0 + ".horizontalAlignment"))) >= 0) {
            param1.setHorizontalAlignment(v3);
        }
        if ((v3 = ResourceBundleHelper.getMnemonic(ResourceBundleHelper.getString(param0 + ".verticalTextPosition"))) >= 0) {
            param1.setVerticalTextPosition(v3);
        }
        if ((v3 = ResourceBundleHelper.getAccelerator(ResourceBundleHelper.getString(param0 + ".horizontalTextPosition"))) >= 0) {
            param1.setHorizontalTextPosition(v3);
        }
    }

    private static int getMnemonic(String param0) {
        if (param0 != null) {
            if ("top".startsWith(param0 = param0.toLowerCase())) {
                return 1;
            }
            if ("bottom".startsWith(param0)) {
                return 3;
            }
            if ("center".startsWith(param0)) {
                return 0;
            }
        }
        return -1;
    }

    private static int getAccelerator(String param0) {
        block6: {
            block5: {
                if (param0 == null) break block5;
                if ("left".startsWith(param0 = param0.toLowerCase())) {
                    return 2;
                }
                if ("right".startsWith(param0)) {
                    return 4;
                }
                if ("center".startsWith(param0)) break block6;
            }
            return -1;
        }
        return 0;
    }

    private static void localizeFileChooser(String param0, JFileChooser param1) {
        String v2 = ResourceBundleHelper.getString(param0 + ".title");
        if (v2 != null) {
            param1.setDialogTitle(v2);
        }
    }

    private static void setTextFieldText(String param0, JTextField param1) {
        String v2 = ResourceBundleHelper.getString(param0 + ".columns");
        if (v2 == null) return;
        try {
            param1.setColumns(Integer.parseInt(v2));
            return;
        }
        catch (NumberFormatException v737) {
            v737.printStackTrace(System.err);
            return;
        }
    }

    private static void setComboBoxItems(String param0, JComboBox param1) {
        String v2 = ResourceBundleHelper.getString(param0 + ".editable");
        if (v2 != null) {
            param1.setEditable(Boolean.parseBoolean(v2));
        }
    }

    private static void setTextAreaText(String param0, JTextArea param1) {
        String v2 = ResourceBundleHelper.getString(param0 + ".columns");
        if (v2 != null) {
            try {
                param1.setColumns(Integer.parseInt(v2));
            }
            catch (NumberFormatException v738) {
                v738.printStackTrace(System.err);
            }
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".rows")) == null) return;
        try {
            param1.setRows(Integer.parseInt(v2));
            return;
        }
        catch (NumberFormatException v739) {
            v739.printStackTrace(System.err);
            return;
        }
    }

    private static void localizeSpinner(String param0, JSpinner param1) {
        JComponent v2 = param1.getEditor();
        if (v2 != null) {
            if (v2.getName() == null) {
                v2.setName("editor");
            }
        } else {
            return;
        }
        if (v2 instanceof JSpinner.DefaultEditor) {
            JSpinner.DefaultEditor v3 = (JSpinner.DefaultEditor)v2;
            v3.getTextField().setName("text");
        }
        ResourceBundleHelper.localizeComponent(param0, v2);
    }

    private static void localizeSlider(String param0, JSlider param1) {
        String v2 = ResourceBundleHelper.getString(param0 + ".maximum");
        if (v2 != null) {
            try {
                param1.setMaximum(Integer.parseInt(v2));
            }
            catch (NumberFormatException v740) {
                v740.printStackTrace(System.err);
            }
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".minimum")) != null) {
            try {
                param1.setMinimum(Integer.parseInt(v2));
            }
            catch (NumberFormatException v741) {
                v741.printStackTrace(System.err);
            }
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".value")) != null) {
            try {
                param1.setValue(Integer.parseInt(v2));
            }
            catch (NumberFormatException v742) {
                v742.printStackTrace(System.err);
            }
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".majorTickSpacing")) != null) {
            try {
                param1.setMajorTickSpacing(Integer.parseInt(v2));
            }
            catch (NumberFormatException v743) {
                v743.printStackTrace(System.err);
            }
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".minorTickSpacing")) != null) {
            try {
                param1.setMinorTickSpacing(Integer.parseInt(v2));
            }
            catch (NumberFormatException v744) {
                v744.printStackTrace(System.err);
            }
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".inverted")) != null) {
            param1.setInverted(Boolean.parseBoolean(v2));
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".snapToTicks")) != null) {
            param1.setSnapToTicks(Boolean.parseBoolean(v2));
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".paintTicks")) != null) {
            param1.setPaintTicks(Boolean.parseBoolean(v2));
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".paintTrack")) != null) {
            param1.setPaintTrack(Boolean.parseBoolean(v2));
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".paintLabels")) != null) {
            param1.setPaintLabels(Boolean.parseBoolean(v2));
        }
        if ((v2 = ResourceBundleHelper.getString(param0 + ".orientation")) != null) {
            if ("horizontal".startsWith(v2 = v2.toLowerCase())) {
                param1.setOrientation(0);
            } else if ("vertical".startsWith(v2)) {
                param1.setOrientation(1);
            }
        }
        if (!param1.getPaintLabels()) return;
        Hashtable<Integer, JLabel> v3 = null;
        int v4 = param1.getMinimum();
        int v5 = param1.getMaximum();
        int v6 = param1.getMajorTickSpacing();
        int v7 = v4;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                v7 += v6;
            }
            if (v7 > v5) {
                if (v3 == null) return;
                param1.setLabelTable(v3);
                return;
            }
            String v8 = param0 + ".Label" + Integer.toString(v7);
            String v9 = ResourceBundleHelper.getString(v8 + ".text");
            String v10 = ResourceBundleHelper.getString(v8 + ".icon");
            if (v9 == null && v10 == null) continue;
            if (v3 == null) {
                v3 = new Hashtable<Integer, JLabel>();
            }
            JLabel v11 = new JLabel(v9, 0);
            v11.setName(v8);
            ResourceBundleHelper.setJComponentText(v8, v11);
            ResourceBundleHelper.setLabelText(v8, v11);
            v3.put(v7, v11);
        }
    }

    private static ResourceBundle getBundle() {
        if (RESOURCE_BUNDLE == null) {
            RESOURCE_BUNDLE = ResourceBundle.getBundle(productName);
        }
        return RESOURCE_BUNDLE;
    }

    private static int getInt(String param0) {
        if (!(param0.length() > 1 & Character.isDigit(param0.charAt(0)))) {
            return param0.charAt(0);
        }
        return Integer.parseInt(param0);
    }
}

