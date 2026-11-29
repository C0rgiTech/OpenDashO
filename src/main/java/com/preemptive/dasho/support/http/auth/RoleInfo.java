package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.engine.protection.ProtectionLevel;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public class RoleInfo {
    private boolean anyAuth;
    private boolean anyUser;
    private boolean checked;
    private boolean forbidden;
    private ProtectionLevel userDataConstraint;
    private final Set<String> roles = new CopyOnWriteArraySet<String>();

    public boolean isChecked() {
        return this.checked;
    }

    public void setChecked(boolean param1) {
        this.checked = param1;
        if (!param1) {
            this.forbidden = false;
            this.roles.clear();
            this.anyUser = false;
            this.anyAuth = false;
        }
    }

    public boolean isForbidden() {
        return this.forbidden;
    }

    public void setForbidden(boolean param1) {
        this.forbidden = param1;
        if (param1) {
            this.checked = true;
            this.userDataConstraint = null;
            this.anyUser = false;
            this.anyAuth = false;
            this.roles.clear();
        }
    }

    public boolean isAnyAuth() {
        return this.anyUser;
    }

    public void setAnyAuth(boolean param1) {
        this.anyUser = param1;
        if (param1) {
            this.checked = true;
        }
    }

    public boolean isAnyUser() {
        return this.anyAuth;
    }

    public void setAnyUser(boolean param1) {
        this.anyAuth = param1;
        if (param1) {
            this.checked = true;
        }
    }

    public ProtectionLevel getUserDataConstraint() {
        return this.userDataConstraint;
    }

    public void setUserDataConstraint(ProtectionLevel param1) {
        if (param1 == null) {
            throw new NullPointerException("Null UserDataConstraint");
        }
        if (this.userDataConstraint != null) {
            this.userDataConstraint = this.userDataConstraint.min(param1);
            return;
        }
        this.userDataConstraint = param1;
    }

    public Set<String> getRoles() {
        return this.roles;
    }

    public void addRole(String param1) {
        this.roles.add(param1);
    }

    public void combine(RoleInfo param1) {
        if (param1.forbidden) {
            this.setForbidden(true);
        } else if (param1.checked) {
            this.setChecked(true);
            if (param1.anyAuth) {
                this.setAnyUser(true);
            }
            if (param1.anyUser) {
                this.setAnyAuth(true);
            }
            this.roles.addAll(param1.roles);
        }
        this.setUserDataConstraint(param1.userDataConstraint);
    }

    public String toString() {
        return String.format("RoleInfo@%x{%s%s%s%s,%s}", new Object[]{this.hashCode(), this.forbidden ? "Forbidden," : "", this.checked ? "Checked," : "", this.anyAuth ? "AnyAuth," : "", this.anyUser ? "*" : this.roles, this.userDataConstraint});
    }
}
