package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelType;
import com.preemptive.dasho.AnnotationTreeNode;
import com.preemptive.dasho.CheckLocationMethodModel;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.ClassModelInfo;
import com.preemptive.dasho.ClassTreeNode;
import com.preemptive.dasho.GlobPatternNode;
import com.preemptive.dasho.GroupNodeRef;
import com.preemptive.dasho.HierarchyTreeNode;
import com.preemptive.dasho.InfoAnnotationTransferable;
import com.preemptive.dasho.InfoFieldTransferable;
import com.preemptive.dasho.InfoItem;
import com.preemptive.dasho.InfoItemTreeNode;
import com.preemptive.dasho.InfoModule;
import com.preemptive.dasho.MethodTreeNode;
import com.preemptive.dasho.MethodTreeNode2;
import com.preemptive.dasho.ModuleTreeNode;
import com.preemptive.dasho.PackageTreeNode2;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.RuleCheckDescriptor;
import com.preemptive.dasho.RuleFilter;
import com.preemptive.dasho.RuleTreeNode;
import com.preemptive.dasho.TreeNodeFactory;
import com.preemptive.dasho.dox.model.JavaType;
import com.preemptive.exception.DashOError;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.MutableTreeNode;

public class TreeModelBuilder {
    private final Map<String, TreeBuildContext> nodeTypeOptions = new TreeMap<String, TreeBuildContext>();
    private final Map<String, TreeBuildContext> attributeOptions = new TreeMap<String, TreeBuildContext>();
    private boolean recursive = false;

    public void setProject(InfoModule param1) {
        if (this.recursive) {
            throw new DashOError("Module added to model builder after check rules.");
        }
        String[] v2 = param1.name.split("\\.");
        this.setProjectOptions(param1, v2, 0, this.nodeTypeOptions);
    }

    public void setNodeType(GroupNodeRef param1) {
        if (this.recursive) {
            throw new DashOError("Package added to model builder after check rules.");
        }
        String[] v2 = param1.name.split("\\.");
        this.setNodeOptions(param1, v2, 0, this.attributeOptions);
    }

    public void setRootNode(CheckLocationTypeAdapter param1) {
        TreeBuildContext v4;
        this.recursive = true;
        String v2 = param1.getSignatureName();
        String[] v3 = v2.split("\\.");
        if (v3.length == 0) {
            v4 = this.attributeOptions.get("");
            if (v4 == null) {
                v4 = new TreeBuildContext("", true);
                this.attributeOptions.put("", v4);
            }
        } else {
            v4 = this.createContext(v3, 0, this.attributeOptions);
        }
        v4.selectedPaths.add(param1);
    }

    public DefaultTreeModel buildClassTree(RuleFilter param1) {
        HierarchyTreeNode v2 = new HierarchyTreeNode();
        DefaultTreeModel v3 = new DefaultTreeModel(v2);
        for (TreeBuildContext v5 : this.nodeTypeOptions.values()) {
            RuleTreeNode v6 = this.createNode(v3, v5, null, param1);
            v2.add(v6);
        }
        return v3;
    }

    public DefaultTreeModel buildPackageTree(RuleFilter param1) {
        HierarchyTreeNode v2 = new HierarchyTreeNode();
        DefaultTreeModel v3 = new DefaultTreeModel(v2);
        for (TreeBuildContext v5 : this.attributeOptions.values()) {
            RuleTreeNode v6 = this.createChildNode(v3, v5, null, param1);
            v2.add(v6);
        }
        return v3;
    }

    public DefaultTreeModel buildListTree(List<GlobPatternNode> param1) {
        HierarchyTreeNode v2 = new HierarchyTreeNode();
        DefaultTreeModel v3 = new DefaultTreeModel(v2);
        for (GlobPatternNode v5 : param1) {
            this.addPath(v2, v3, v5);
        }
        return v3;
    }

    private final void addPath(RuleTreeNode param1, DefaultTreeModel param2, GlobPatternNode param3) {
        InfoItemTreeNode v4 = this.findNodePath(param2, param3);
        param1.add(v4);
        if (param3.isWildcard()) {
            for (GlobPatternNode v6 : param3.getChildren()) {
                this.addPath(v4, param2, v6);
            }
        }
    }

    private final void setNodeOptions(GroupNodeRef param1, String[] param2, int param3, Map<String, TreeBuildContext> param4) {
        String v5 = param2[param3];
        TreeBuildContext v6 = param4.get(v5);
        if (v6 == null) {
            v6 = new TreeBuildContext(v5, false);
            param4.put(v5, v6);
        }
        if (param3 == param2.length - 1) {
            v6.setNodeType(param1);
            return;
        }
        this.setNodeOptions(param1, param2, param3 + 1, v6.attributes);
    }

    private final void setProjectOptions(InfoModule param1, String[] param2, int param3, Map<String, TreeBuildContext> param4) {
        String v5 = param2[param3];
        TreeBuildContext v6 = param4.get(v5);
        if (v6 == null) {
            v6 = new TreeBuildContext(v5, false);
            param4.put(v5, v6);
        }
        if (param3 == param2.length - 1) {
            v6.setProject(param1);
            return;
        }
        this.setProjectOptions(param1, param2, param3 + 1, v6.attributes);
    }

    private final TreeBuildContext createContext(String[] param1, int param2, Map<String, TreeBuildContext> param3) {
        String v4 = param1[param2];
        TreeBuildContext v5 = param3.get(v4);
        if (v5 == null) {
            v5 = new TreeBuildContext(v4, true);
            param3.put(v4, v5);
        }
        if (param2 == param1.length - 1) {
            return v5;
        }
        return this.createContext(param1, param2 + 1, v5.attributes);
    }

    private final RuleTreeNode createNode(DefaultTreeModel param1, TreeBuildContext param2, String param3, RuleFilter param4) {
        RuleTreeNode v9;
        String v8;
        StringBuilder v5 = new StringBuilder(param2.label);
        TreeBuildContext v6 = param2;
        while (v6.project == null && v6.attributes.size() == 1) {
            v6 = v6.attributes.values().iterator().next();
            v5.append(".").append(v6.label);
        }
        String v7 = v5.toString();
        String string = v8 = param3 == null ? v7 : param3 + "." + v7;
        if (v6.recursive) {
            v9 = TreeNodeFactory.createModuleNode(param1, v7);
        } else if (v6.project == null) {
            v9 = new ModuleTreeNode(param1, v7, v8);
        } else {
            v8 = v6.project.name;
            v9 = new ModuleTreeNode(param1, v6.project, v7);
        }
        for (TreeBuildContext v11 : v6.attributes.values()) {
            RuleTreeNode v12 = this.createNode(param1, v11, v8, param4);
            v9.add((MutableTreeNode)v12);
        }
        TreeMap<String, RuleTreeNode> v10 = new TreeMap<String, RuleTreeNode>();
        if (v6.project != null) {
            for (ClassModelInfo v13 : v6.project.getFields()) {
                v10.put(v13.getShortName(), this.createTreePath(param1, v13, param4, null));
            }
        }
        if (v6.project != null) {
            for (GroupNodeRef v13 : v6.project) {
                this.setNodeType(v13);
                TreeBuildContext v14 = new TreeBuildContext(v13.getName(), false);
                v14.setNodeType(v13);
                v10.put(v13.getName(), this.createChildNode(param1, v14, v7, param4));
            }
        }
        for (RuleTreeNode v13 : v10.values()) {
            v9.add((MutableTreeNode)v13);
        }
        return v9;
    }

    private final RuleTreeNode createChildNode(DefaultTreeModel param1, TreeBuildContext param2, String param3, RuleFilter param4) {
        RuleTreeNode v9;
        String v8;
        StringBuilder v5 = new StringBuilder(param2.label);
        TreeBuildContext v6 = param2;
        while (v6.nodeType == null && v6.attributes.size() == 1) {
            v6 = v6.attributes.values().iterator().next();
            v5.append(".").append(v6.label);
        }
        String v7 = v5.toString();
        String string = v8 = param3 == null ? v7 : param3 + "." + v7;
        if (v6.recursive) {
            v9 = TreeNodeFactory.createPackageNode(param1, v7);
        } else if (v6.nodeType == null) {
            v9 = new PackageTreeNode2(param1, v7, v8);
        } else {
            v8 = v6.nodeType.name;
            v9 = new PackageTreeNode2(param1, v6.nodeType, v7);
        }
        for (TreeBuildContext v11 : v6.attributes.values()) {
            RuleTreeNode v12 = this.createChildNode(param1, v11, v8, param4);
            v9.add((MutableTreeNode)v12);
        }
        TreeMap<String, MutableTreeNode> v10 = new TreeMap<String, MutableTreeNode>();
        HashSet<CheckLocationTypeAdapter> v15 = new HashSet<CheckLocationTypeAdapter>(v6.selectedPaths);
        if (v6.nodeType != null) {
            for (ClassModelInfo v13 : v6.nodeType) {
                if (!param4.includeClass(v13)) continue;
                CheckLocationTypeAdapter v14 = this.buildRootNode(v13, v15);
                if (v14 != null) {
                    v15.remove(v14);
                }
                v10.put(v13.getShortName(), this.createTreePath(param1, v13, param4, v14));
            }
        }
        Iterator<CheckLocationTypeAdapter> v12 = v15.iterator();
        while (v12.hasNext()) {
            CheckLocationTypeAdapter v13 = v12.next();
            TreeNodeFactory v14 = TreeNodeFactory.createClassNode(param1, v13.getSimpleName(), v13.getSignatureName());
            for (PatternMatcher<? extends JavaType> patternMatcher : v13.getEntries()) {
                CheckLocationMethodModel v17 = (CheckLocationMethodModel)patternMatcher;
                TreeNodeFactory v18 = TreeNodeFactory.createMethodNode(param1, v17.getTargetJavaType().getName(), v17.getSignature());
                ((DefaultMutableTreeNode)v14).add(v18);
            }
            v10.put(v14.toString(), v14);
        }
        for (MutableTreeNode v13 : v10.values()) {
            v9.add(v13);
        }
        return v9;
    }

    private final CheckLocationTypeAdapter buildRootNode(ClassModelInfo param1, Set<CheckLocationTypeAdapter> param2) {
        for (CheckLocationTypeAdapter v4 : param2) {
            if (!v4.getName().equals(param1.name)) continue;
            return v4;
        }
        return null;
    }

    private final ClassTreeNode createTreePath(DefaultTreeModel param1, ClassModelInfo param2, RuleFilter param3, CheckLocationTypeAdapter param4) {
        ClassTreeNode v5 = new ClassTreeNode(param1, param2);
        this.populateModel(param3, param2, v5, param1);
        if (param3.isShowLocalRules()) {
            Iterator<InfoFieldTransferable> v6 = param2.getFieldIterator();
            while (v6.hasNext()) {
                InfoFieldTransferable v7 = v6.next();
                MethodTreeNode2 methodTreeNode2 = new MethodTreeNode2(param1, v7);
                v5.add(methodTreeNode2);
                this.populateModel(param3, v7, methodTreeNode2, param1);
            }
        }
        if (param3.isShowGlobalRules()) {
            TreeMap<String, MutableTreeNode> v8 = new TreeMap<String, MutableTreeNode>();
            for (RuleCheckDescriptor ruleCheckDescriptor : param2) {
                if (!param3.accept(ruleCheckDescriptor)) continue;
                MethodTreeNode v9 = new MethodTreeNode(param1, ruleCheckDescriptor);
                this.populateModel(param3, ruleCheckDescriptor, v9, param1);
                v8.put(v9.toString(), v9);
            }
            if (param4 != null) {
                for (PatternMatcher<? extends JavaType> patternMatcher : param4.getEntries()) {
                    if (!(patternMatcher instanceof CheckLocationMethodModel)) continue;
                    CheckLocationMethodModel v9 = (CheckLocationMethodModel)patternMatcher;
                    String v10 = v9.getTargetJavaType().getName();
                    if (v10.equals("<init>")) {
                        v10 = param2.getShortName();
                    }
                    if (v8.containsKey(v10 + "(" + v9.getSignature() + ")")) continue;
                    TreeNodeFactory v11 = TreeNodeFactory.createMethodNode(param1, v10, v9.getSignature());
                    v8.put(v11.toString(), v11);
                }
            }
            for (MutableTreeNode ruleTreeNode : v8.values()) {
                v5.add(ruleTreeNode);
            }
        }
        return v5;
    }

    private final void populateModel(RuleFilter param1, AbstractModelType param2, RuleTreeNode param3, DefaultTreeModel param4) {
        if (param1.isShowInheritedRules()) {
            Iterator<InfoAnnotationTransferable> v5 = param2.iterateSuperTypes();
            while (v5.hasNext()) {
                param3.add(new AnnotationTreeNode(param4, v5.next()));
            }
        }
    }

    private final InfoItemTreeNode findNodePath(DefaultTreeModel param1, GlobPatternNode param2) {
        InfoItem v3 = new InfoItem(param2.renderPath(false), param2.getPattern(), param2.renderPath(true));
        return new InfoItemTreeNode(param1, v3, param2.isWildcard());
    }

    private static class TreeBuildContext {
        private GroupNodeRef nodeType;
        private InfoModule project;
        private final String label;
        private final Map<String, TreeBuildContext> attributes;
        private boolean recursive;
        private final Set<CheckLocationTypeAdapter> selectedPaths;

        public TreeBuildContext(String param1, boolean param2) {
            this.label = param1;
            this.attributes = new TreeMap<String, TreeBuildContext>();
            this.recursive = param2;
            this.selectedPaths = new HashSet<CheckLocationTypeAdapter>();
        }

        public void setNodeType(GroupNodeRef param1) {
            this.nodeType = param1;
        }

        public void setProject(InfoModule param1) {
            this.project = param1;
        }
    }
}

