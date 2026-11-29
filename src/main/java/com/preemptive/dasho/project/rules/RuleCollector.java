package com.preemptive.dasho.project.rules;
import com.preemptive.dasho.project.model.AnnotationModel;
import com.preemptive.dasho.project.model.AnnotationClassesRule;
import com.preemptive.dasho.project.model.ChecksModelBuilder;
import com.preemptive.dasho.project.model.JavaTypeProperty;


import java.util.Collection;
import java.util.List;

public interface RuleCollector {
   void visit(
      ChecksModelBuilder var1,
      AnnotationModel var2,
      AnnotationClassesRule var3,
      JavaTypeProperty var4,
      Collection<AnnotationModel> var5,
      List<AnnotationModel> var6
   );
}
