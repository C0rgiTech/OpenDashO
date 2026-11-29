package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRuleEditor;
import com.preemptive.dasho.ClassModel;
import com.preemptive.dasho.EnabledState;
import com.preemptive.dasho.FilterExpressionNode;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.ProjectTree2;
import com.preemptive.dasho.RuleSpecification;
import com.preemptive.dasho.SimplePatternNode;
import com.preemptive.dasho.dox.model.JavaType;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeNode;

public abstract class ModelTransferHandler<TClassTypeAdapter extends ClassModel<?>>
extends ProjectTree2 {
    public ModelTransferHandler(ProjectTree2.DisplayOptions param1) {
        super(param1);
    }

    public ModelTransferHandler() {
    }

    public final List<TClassTypeAdapter> getSelectedNames(Project param1) {
        ArrayList v2 = new ArrayList();
        if (!this.hasSelection()) {
            DefaultMutableTreeNode v3 = (DefaultMutableTreeNode)this.modelProvider.getRoot();
            Enumeration<TreeNode> v4 = v3.children();
            while (v4.hasMoreElements()) {
                RuleSpecification v5 = (RuleSpecification)v4.nextElement();
                TClassTypeAdapter v6 = (TClassTypeAdapter)this.importData(param1, v2, v5);
                this.validateDrop(v6, v5);
                Enumeration<TreeNode> v7 = v5.children();
                while (v7.hasMoreElements()) {
                    TreeNode v8 = v7.nextElement();
                    if (v8 instanceof FilterExpressionNode) {
                        this.importReference(v6, (FilterExpressionNode)v8);
                        continue;
                    }
                    if (v8 instanceof SimplePatternNode) {
                        this.importName(v6, (SimplePatternNode)v8);
                        continue;
                    }
                    throw new IllegalStateException(v8.getClass().getName());
                }
            }
        }
        return v2;
    }

    private final void importReference(TClassTypeAdapter param1, FilterExpressionNode param2) {
        JavaTypeProperty<JavaType> v3 = ((ClassModel)param1).createMethod(param2.getMessage(), param2.getAnnotation(), param2.getMessage(), param2.getFilterExpression());
        this.validateDrop(v3, param2);
        Enumeration<TreeNode> v4 = param2.children();
        if (!v4.hasMoreElements()) {
            return;
        }
        TreeNode v5 = v4.nextElement();
        throw new IllegalStateException(v5.getClass().getName());
    }

    private final void importName(TClassTypeAdapter param1, SimplePatternNode param2) {
        this.validateDrop(((ClassModel)param1).createField(param2.getMessage(), param2.getAnnotation(), param2.getMessage()), param2);
    }

    private final void validateDrop(Object param1, AbstractRuleEditor param2) {
        if (param1 instanceof EnabledState) {
            ((EnabledState)param1).setIncludeInherited(param2.isValid());
        }
    }

    public abstract TClassTypeAdapter importData(Project var1, List<TClassTypeAdapter> var2, RuleSpecification var3);
}

