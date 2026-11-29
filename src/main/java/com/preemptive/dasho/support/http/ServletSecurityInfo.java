package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.auth.SecurityConstraint;

public class ServletSecurityInfo {
    public String urlPattern;
    public String[] rolesAllowed;
    public String transportGuarantee;
    public SecurityConstraint emptyRoleSemantic;

    public SecurityConstraint getEmptyRoleSemantic() {
        return this.emptyRoleSemantic;
    }

    public void setEmptyRoleSemantic(SecurityConstraint param1) {
        this.emptyRoleSemantic = param1;
    }

    public String getUrlPattern() {
        return this.urlPattern;
    }

    public void setUrlPattern(String param1) {
        this.urlPattern = param1;
    }

    public String getTransportGuarantee() {
        return this.transportGuarantee;
    }

    public void setTransportGuarantee(String param1) {
        this.transportGuarantee = param1;
    }

    public void setRolesAllowed(String[] param1) {
        this.rolesAllowed = param1;
    }

    public String[] getRolesAllowed() {
        return this.rolesAllowed;
    }
}
