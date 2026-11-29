package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.support.text.HtmlDocumentFormatter;
import java.util.ArrayList;
import java.util.List;

public class ItemDescription {
    private String title;
    private String subtitle;
    private static HtmlDocumentFormatter FORMATTER = new HtmlDocumentFormatter();

    public ItemDescription() {
        this("");
    }

    public ItemDescription(String param1) {
        this(param1, param1);
    }

    public ItemDescription(String param1, String param2) {
        this.title = param1;
        this.subtitle = param2;
    }

    public ItemDescription(ClassModel param1) {
        this.buildFromTarget(param1);
    }

    public ItemDescription(List<? extends ClassModel> param1) {
        this.buildFromTargets(param1);
    }

    public String getTitle() {
        return this.title;
    }

    public String getSubtitle() {
        return this.subtitle;
    }

    private final void buildFromTargets(List<? extends ClassModel> param1) {
        if (param1 == null) {
            this.subtitle = "";
            this.title = "";
            return;
        }
        if (param1.size() == 1) {
            this.buildFromTarget(param1.get(0));
            return;
        }
        ArrayList<String> v2 = new ArrayList<String>();
        for (ClassModel classModel : param1) {
            if (classModel == null) continue;
            v2.add(classModel.getName());
        }
        String v3 = FORMATTER.formatBulletList(v2);
        this.title = "Multiple classes and methods" + (v3 == null ? "" : " under " + FORMATTER.wrapHtml(v3));
        this.subtitle = FORMATTER.formatList(param1);
    }

    private final void buildFromTarget(ClassModel param1) {
        this.title = FORMATTER.formatClass(param1);
        this.subtitle = FORMATTER.formatMember(param1);
    }
}
