package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.bytecode.model.AnnotationOrigin;
import java.util.Arrays;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject(value="Servlet Mapping")
public class ServletMapping {
    private String[] urlPatterns;
    private String servletName;
    private boolean isDefault;
    private AnnotationOrigin origin;

    public ServletMapping() {
        this(AnnotationOrigin.EMBEDDED);
    }

    public ServletMapping(AnnotationOrigin param1) {
        this.origin = param1;
    }

    @ManagedAttribute(value="url patterns", readonly=true)
    public String[] getUrlPatterns() {
        return this.urlPatterns;
    }

    @ManagedAttribute(value="servlet name", readonly=true)
    public String getServletName() {
        return this.servletName;
    }

    public void setUrlPatterns(String[] param1) {
        this.urlPatterns = param1;
    }

    public void setUrlPattern(String param1) {
        this.urlPatterns = new String[]{param1};
    }

    public void setServletName(String param1) {
        this.servletName = param1;
    }

    @ManagedAttribute(value="default", readonly=true)
    public boolean isDefault() {
        return this.isDefault;
    }

    public void setDefault(boolean param1) {
        this.isDefault = param1;
    }

    public AnnotationOrigin getOrigin() {
        return this.origin;
    }

    public String toString() {
        String string;
        StringBuilder stringBuilder = new StringBuilder();
        if (this.urlPatterns == null) {
            string = "[]";
            return stringBuilder.append(string).append("=>").append(this.servletName).toString();
        }
        string = Arrays.asList(this.urlPatterns).toString();
        return stringBuilder.append(string).append("=>").append(this.servletName).toString();
    }
}
