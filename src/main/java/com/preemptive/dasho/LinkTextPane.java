package com.preemptive.dasho;

import com.preemptive.dasho.HyperlinkActionListener;
import com.preemptive.dasho.HyperlinkMatcher;
import javax.swing.JTextPane;
import javax.swing.text.StyledDocument;
import javax.swing.text.html.HTMLEditorKit;

public class LinkTextPane
extends JTextPane {
    public LinkTextPane(String param1, HyperlinkActionListener param2) {
        HTMLEditorKit v3 = new HTMLEditorKit();
        StyledDocument v4 = (StyledDocument)v3.createDefaultDocument();
        this.putClientProperty("JEditorPane.honorDisplayProperties", true);
        this.setStyledDocument(v4);
        this.setEditorKit(v3);
        this.setEditable(false);
        this.setOpaque(false);
        this.setName(param1);
        this.addHyperlinkListener(param2);
    }

    public LinkTextPane(String param1) {
        this(param1, new HyperlinkActionListener(new HyperlinkMatcher[0]));
    }
}

