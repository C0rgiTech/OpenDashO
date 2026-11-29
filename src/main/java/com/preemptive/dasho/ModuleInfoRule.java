package com.preemptive.dasho;

import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassReferenceImpl;
import com.preemptive.dasho.DashOClassPool;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.PatternRuleMatcher;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.exception.DashOException;
import java.util.List;

public class ModuleInfoRule
extends DashOClassPool {
    public ModuleInfoRule(LogPrintStream param1, ProjectConfig param2) throws DashOException {
        super(param1, param2);
    }

    @Override
    public ClassInfo createRule(String param1) throws DashOException {
        ClassInfo v2 = this.findClassByType(new ClassName(param1));
        if (this.hasClass(param1)) {
            this.removeClass(v2);
        }
        return v2;
    }

    @Override
    public ClassInfo parseRuleName(String param1) throws DashOException {
        return null;
    }

    @Override
    public ClassInfo createRuleFromModel(ClassName param1) throws DashOException {
        return null;
    }

    @Override
    public boolean acceptsFile(List<PatternRuleMatcher> param1, ClassReferenceImpl param2) {
        if (param2.getClassReference().getInternalName().equals("module-info")) {
            return true;
        }
        return super.acceptsFile(param1, param2);
    }
}

