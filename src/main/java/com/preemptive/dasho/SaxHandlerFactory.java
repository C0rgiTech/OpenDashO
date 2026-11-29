package com.preemptive.dasho;

import com.preemptive.dasho.ClassMappingHandler;
import com.preemptive.dasho.HibernateMappingHandler;
import com.preemptive.dasho.ProjectXmlHandler;
import com.preemptive.dasho.SpringBeansHandler;
import com.preemptive.dasho.StrutsMappingHandler;
import com.preemptive.dasho.XmlDocument;

public class SaxHandlerFactory {
    public static ProjectXmlHandler createHandler(XmlDocument param0, String param1) {
        if (param1.equals("hibernate-mapping")) {
            return new HibernateMappingHandler(param0);
        }
        if (param1.equals("beans")) {
            return new SpringBeansHandler(param0);
        }
        if (param1.equals("struts")) {
            return new StrutsMappingHandler(param0);
        }
        if (param1.equals("mapping")) {
            return new ClassMappingHandler(param0);
        }
        return null;
    }
}

