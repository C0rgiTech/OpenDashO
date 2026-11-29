package com.preemptive.dasho.support.http.auth;

import java.io.Serializable;
import java.util.Arrays;

public class SecurityConstraint
implements Cloneable,
Serializable {
    private String name;
    private String[] roles;
    private int dataConstraint = -1;
    private boolean wildcardRole = false;
    private boolean everyoneRole = false;
    private boolean constrained = false;

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    public void setName(String param1) {
        this.name = param1;
    }

    public void setRoles(String[] param1) {
        this.roles = param1;
        this.wildcardRole = false;
        this.everyoneRole = false;
        if (param1 != null) {
            int v2 = param1.length;
            while (true) {
                int n = v2;
                v2 += -1;
                if (n <= 0) break;
                this.wildcardRole |= "*".equals(param1[v2]);
                this.everyoneRole |= "**".equals(param1[v2]);
            }
        }
    }

    public boolean hasWildcardRole() {
        return this.wildcardRole;
    }

    public boolean hasEveryoneRole() {
        return this.everyoneRole;
    }

    public String[] getRoles() {
        return this.roles;
    }

    public void setConstrained(boolean param1) {
        this.constrained = param1;
    }

    public boolean isConstrained() {
        return this.constrained;
    }

    public boolean requiresAuthentication() {
        if (!this.constrained) return false;
        if (this.wildcardRole) return false;
        if (this.roles == null) return true;
        if (this.roles.length != 0) return false;
        return true;
    }

    public void setDataConstraint(int param1) {
        if (param1 < 0 || param1 > 2) {
            throw new IllegalArgumentException("Constraint out of range");
        }
        this.dataConstraint = param1;
    }

    public int getDataConstraint() {
        return this.dataConstraint;
    }

    public String toString() {
        String string;
        StringBuilder stringBuilder = new StringBuilder().append("SC{").append(this.name).append(",").append(this.wildcardRole ? "*" : (this.roles == null ? "-" : Arrays.asList(this.roles).toString())).append(",");
        if (this.dataConstraint == -1) {
            string = "DC_UNSET}";
            return stringBuilder.append(string).toString();
        }
        if (this.dataConstraint == 0) {
            string = "NONE}";
            return stringBuilder.append(string).toString();
        }
        if (this.dataConstraint == 1) {
            string = "INTEGRAL}";
            return stringBuilder.append(string).toString();
        }
        string = "CONFIDENTIAL}";
        return stringBuilder.append(string).toString();
    }
}
