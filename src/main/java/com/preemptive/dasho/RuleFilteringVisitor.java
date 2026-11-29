package com.preemptive.dasho;

import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.ClassModelInfo;
import com.preemptive.dasho.GroupNodeRef;
import com.preemptive.dasho.InfoModule;
import com.preemptive.dasho.LibraryScanner;
import com.preemptive.dasho.ProjectTree;
import com.preemptive.dasho.RuleFilter;
import com.preemptive.dasho.TreeModelBuilder;
import java.util.List;
import javax.swing.tree.TreePath;

public class RuleFilteringVisitor
extends ProjectTree<LibraryScanner> {
    public final RuleFilter ruleFilter;

    public RuleFilteringVisitor(RuleFilter param1) {
        this.ruleFilter = param1;
    }

    public void visit(LibraryScanner param1) {
        this.visitFiltered(param1, null);
    }

    public void visitFiltered(LibraryScanner param1, List<CheckLocationTypeAdapter> param2) {
        TreeModelBuilder v3 = new TreeModelBuilder();
        if (param1.classes.size() != 0) {
            for (InfoModule infoModule : param1) {
                for (Object v7 : infoModule) {
                    if (!this.ruleFilter.acceptResource((GroupNodeRef)v7)) continue;
                    v3.setProject(infoModule);
                }
            }
        } else {
            block2: for (GroupNodeRef groupNodeRef : param1.packages) {
                if (!this.ruleFilter.acceptResource(groupNodeRef)) continue;
                for (Object v7 : groupNodeRef) {
                    if (!this.ruleFilter.includeClass((ClassModelInfo)v7)) continue;
                    v3.setNodeType(groupNodeRef);
                    continue block2;
                }
            }
        }
        if (param2 != null) {
            for (CheckLocationTypeAdapter checkLocationTypeAdapter : param2) {
                v3.setRootNode(checkLocationTypeAdapter);
            }
        }
        if (param1.classes.size() != 0) {
            this.setModel(v3.buildClassTree(this.ruleFilter));
        } else {
            this.setModel(v3.buildPackageTree(this.ruleFilter));
        }
        var v4 = this.getModel().getRoot();
        TreePath treePath = new TreePath(v4);
        for (int v62 = 0; v62 < this.getModel().getChildCount(v4); ++v62) {
            Object v7;
            v7 = this.getModel().getChild(v4, v62);
            TreePath v8 = treePath.pathByAddingChild(v7);
            this.expandPath(v8);
        }
    }

    @Override
    public void setRootObject(LibraryScanner param1) {
    }
}
