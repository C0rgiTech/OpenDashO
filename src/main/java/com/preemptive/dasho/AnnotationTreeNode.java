package com.preemptive.dasho;

import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.InfoAnnotationTransferable;
import com.preemptive.dasho.RuleTreeNode;
import javax.swing.tree.DefaultTreeModel;

public class AnnotationTreeNode
extends RuleTreeNode<InfoAnnotationTransferable> {
    private String annotationText;

    public AnnotationTreeNode(DefaultTreeModel param1, InfoAnnotationTransferable param2) {
        super(param1, param2, false, ClassIconRegistry.ANNOTATION_ICON);
    }

    @Override
    public boolean isLeaf() {
        return true;
    }

    @Override
    public String toString() {
        return ((InfoAnnotationTransferable)this.userObject).getName();
    }

    @Override
    public String getDisplayText() {
        return ((InfoAnnotationTransferable)this.userObject).getName();
    }

    @Override
    public boolean matches(String param1) {
        return false;
    }

    @Override
    public boolean matchesFilter(String param1, boolean param2) {
        return false;
    }

    @Override
    public String getSignature() {
        if (this.annotationText == null) {
            this.annotationText = String.format("@%s", ((InfoAnnotationTransferable)this.userObject).name);
        }
        return this.annotationText;
    }
}

