package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.project.rules.GlobPatternNode;
import com.preemptive.dasho.project.rules.PathMapConfig;
import com.preemptive.dasho.gui.controls.ProjectTree;
import com.preemptive.dasho.gui.controls.TreeModelBuilder;
import com.preemptive.dasho.support.io.TreePathCollector;
import java.util.Collections;
import java.util.List;
import javax.swing.tree.TreePath;

public class SortedTreeView
extends ProjectTree<PathMapConfig> {
    public final TreePathCollector treeModel;

    public SortedTreeView(TreePathCollector param1) {
        this.treeModel = param1;
    }

    public void applySortedModel(PathMapConfig param1) {
        TreeModelBuilder v2 = new TreeModelBuilder();
        List<GlobPatternNode> v3 = this.treeModel.collectResources(param1);
        Collections.sort(v3);
        this.setModel(v2.buildListTree(v3));
        var v4 = this.getModel().getRoot();
        TreePath v5 = new TreePath(v4);
        for (int v6 = 0; v6 < this.getModel().getChildCount(v4); ++v6) {
            var v7 = this.getModel().getChild(v4, v6);
            TreePath v8 = v5.pathByAddingChild(v7);
            this.expandPath(v8);
        }
    }

   // restored missing interface implementation (renamer dropped it)
   public void setRootObject(PathMapConfig param1) {
      this.applySortedModel(param1);
   }
}
