package com.preemptive.dasho;

import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.HtmlTextUtils;
import com.preemptive.dasho.HyperlinkActionListener;
import com.preemptive.dasho.HyperlinkMatcher;
import com.preemptive.dasho.LookAndFeelHelper;
import com.preemptive.dasho.ProductInfo;
import com.preemptive.dasho.UrlLauncher;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.KeyboardFocusManager;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.StyledDocument;
import javax.swing.text.html.HTMLEditorKit;

public class HtmlMessageRenderer {
    public static void render(ProductInfo param0, String param1, String param2) {
        if (param2 == null) {
            return;
        }
        String v3 = HtmlTextUtils.collapseSpaces(HtmlTextUtils.linkToPlainText(param2));
        if (param0.isConsoleMode()) {
            System.out.println(v3);
            return;
        }
        Color v4 = LookAndFeelHelper.getColor("TextPane.background");
        String v5 = " bgcolor=\"#" + Integer.toHexString(v4.getRGB() & 0xFFFFFF) + "\"";
        HTMLEditorKit v6 = new HTMLEditorKit();
        StyledDocument v7 = (StyledDocument)v6.createDefaultDocument();
        JTextPane v8 = new JTextPane(v7);
        v8.setEditorKit(v6);
        v8.setEditable(false);
        v8.setOpaque(true);
        v8.setBorder(new EmptyBorder(0, 0, 0, 0));
        if (UrlLauncher.isDesktopSupported()) {
            v8.addHyperlinkListener(new HyperlinkActionListener(new HyperlinkMatcher[0]));
            v8.setText("<html><body " + v5 + ">" + param2 + "</body></html>");
        } else {
            v8.setText("<html><body " + v5 + ">" + v3 + "</body></html>");
        }
        v8.setEditable(false);
        JPanel v9 = new JPanel(new GridBagLayout());
        v9.setBackground(v4);
        v9.setBorder(LineBorder.createBlackLineBorder());
        v9.add((Component)v8, new GridBagConstraintsBuilder(0, 0).fillBoth().expandBoth().insetsEach(4, 0, 4, 8));
        Dimension v10 = v8.getPreferredScrollableViewportSize();
        v10.width = v10.width / 2 + 24;
        v10.height = v10.height * 3 + 4;
        v9.setPreferredSize(v10);
        JOptionPane.showMessageDialog(KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusedWindow(), v9, param1, 1, null);
    }
}

