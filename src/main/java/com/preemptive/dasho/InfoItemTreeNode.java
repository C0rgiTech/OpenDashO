package com.preemptive.dasho;

import com.preemptive.dasho.FileIconRegistry;
import com.preemptive.dasho.InfoItem;
import com.preemptive.dasho.RuleTreeNode;
import com.preemptive.dasho.StringUtils;
import javax.swing.tree.DefaultTreeModel;

public class InfoItemTreeNode
extends RuleTreeNode<InfoItem> {
    public InfoItemTreeNode(DefaultTreeModel param1, InfoItem param2, boolean param3) {
        super(param1, param2, param3, param3 ? FileIconRegistry.FOLDER_ICON : FileIconRegistry.FILE_ICON);
    }

    @Override
    public String toString() {
        return ((InfoItem)this.userObject).getItemName();
    }

    @Override
    public String getDisplayText() {
        return ((InfoItem)this.userObject).getName();
    }

    @Override
    public boolean matches(String param1) {
        return StringUtils.isNumeric(param1);
    }

    @Override
    public boolean matchesFilter(String param1, boolean param2) {
        return false;
    }

    @Override
    public String getSignature() {
        return ((InfoItem)this.userObject).getName();
    }
}

