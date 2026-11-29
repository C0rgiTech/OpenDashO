package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationModel;
import com.preemptive.dasho.dox.model.AnnotationType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.PropertyType;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;

public class AnnotationEntry
implements AnnotationModel {
    public final AnnotationType annotationType;
    private final Properties properties = new Properties();
    private boolean modified;

    public AnnotationEntry(AnnotationType param1) {
        this.annotationType = param1;
        Iterator v2 = param1.getProperty().iterator();
        while (v2.hasNext()) {
            PropertyType v3 = (PropertyType)v2.next();
            this.properties.setProperty(v3.getName(), v3.getValue());
        }
        return;
    }

    public String toString() {
        return this.getName();
    }

    public int compareTo(Object param1) {
        if (!(param1 instanceof AnnotationModel)) return -1;
        int n = ((AnnotationModel)param1).getName().compareTo(this.getName());
        return n;
    }

    @Override
    public String getName() {
        return this.annotationType.getName();
    }

    @Override
    public Properties getProperties() {
        Properties v1 = new Properties();
        v1.putAll((Map<?, ?>)this.properties);
        return v1;
    }

    @Override
    public String getValue() {
        return this.annotationType.getValue();
    }

   public final void toXml(ObjectFactory param1) {
      var v2 = this.annotationType.getProperty();
      v2.clear();
      var v3 = this.properties.keys();

      while (v3.hasMoreElements()) {
         var v4 = v3.nextElement();
         if (v4 != this.properties) {
            var v5 = this.properties.get(v4);
            if (v5 != this.properties) {
               var v6 = param1.createPropertyType();
               v6.setName(v4 == null ? "" : v4.toString());
               v6.setValue(v5 == null ? null : v5.toString());
               v2.add(v6);
            }
         }
      }
   }

    @Override
    public void markConfigured() {
        this.modified = true;
    }

    @Override
    public void clearConfigured() {
        this.modified = false;
    }

    @Override
    public boolean isConfigured() {
        return this.modified;
    }

    @Override
    public boolean isCancelled() {
        return false;
    }
}

