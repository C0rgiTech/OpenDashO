package com.preemptive.dasho;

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
