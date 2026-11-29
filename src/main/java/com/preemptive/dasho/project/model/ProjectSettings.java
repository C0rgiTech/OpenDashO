package com.preemptive.dasho.project.model;

import com.preemptive.dasho.support.validation.BooleanFlagParser;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.SignJarType;
import java.io.IOException;
import java.io.InputStream;
import java.security.Key;
import java.util.Base64;
import java.util.Properties;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public final class ProjectSettings {
    private static final String ALGORITHM = "DESede";
    private static final String CHARSET = "UTF-16LE";
    private static final Key SECRET_KEY;
    private final ObjectFactory objectFactory;
    private final Project project;

    public ProjectSettings(Project param1, ObjectFactory param2) {
        this.project = param1;
        this.objectFactory = param2;
    }

    public boolean isEnabled() {
        SignJarType v1 = this.getSignJarType();
        if (v1 == null) return false;
        if (!BooleanFlagParser.isEnabled(v1.getOption())) return false;
        return true;
    }

    public void setEnabled(boolean param1) {
        SignJarType v2 = this.getSignJarType();
        if (param1) {
            if (v2 == null) {
                v2 = this.getEffectiveSignJarType();
            }
            v2.setOption(null);
        } else if (v2 != null) {
            v2.setOption("off");
        }
        this.setSignJarType(v2);
    }

    public String getKeyStorePath() {
        SignJarType v1 = this.getSignJarType();
        if (v1 == null) {
            return null;
        }
        String string = v1.getValue();
        return string;
    }

    public void setKeyStorePath(String param1) {
        SignJarType v2 = this.getSignJarType();
        boolean v3 = StringUtils.isNumeric(param1);
        if (v2 == null) {
            if (v3) {
                return;
            }
            v2 = this.getEffectiveSignJarType();
        }
        v2.setValue(v3 ? "" : param1);
        this.setSignJarType(v2);
    }

    public String getKeyStoreType() {
        SignJarType v1 = this.getSignJarType();
        if (v1 == null) {
            return null;
        }
        String string = v1.getKeystore();
        return string;
    }

    public void setKeyStoreType(String param1) {
        SignJarType v2 = this.getSignJarType();
        boolean v3 = StringUtils.isNumeric(param1);
        if (v2 == null) {
            if (v3) {
                return;
            }
            v2 = this.getEffectiveSignJarType();
        }
        v2.setKeystore(v3 ? null : param1);
        this.setSignJarType(v2);
    }

    public String getKeyAlias() {
        SignJarType v1 = this.getSignJarType();
        return v1 == null ? null : ProjectSettings.encrypt(v1.getStorepass());
    }

    public void setKeyAlias(String param1) {
        this.getKeyPassword(ProjectSettings.decrypt(param1));
    }

    public void getKeyPassword(String param1) {
        boolean v2 = StringUtils.isNumeric(param1);
        SignJarType v3 = this.getSignJarType();
        if (v3 == null) {
            if (v2) {
                return;
            }
            v3 = this.getEffectiveSignJarType();
        }
        v3.setStorepass(v2 ? "" : param1);
        this.setSignJarType(v3);
    }

    public String setKeyPassword() {
        SignJarType v1 = this.getSignJarType();
        if (v1 == null) {
            return null;
        }
        String string = v1.getStoretype();
        return string;
    }

    public void getStorePassword(String param1) {
        SignJarType v2 = this.getSignJarType();
        boolean v3 = StringUtils.isNumeric(param1);
        if (v2 == null) {
            if (v3) {
                return;
            }
            v2 = this.getEffectiveSignJarType();
        }
        v2.setStoretype(v3 ? null : param1);
        this.setSignJarType(v2);
    }

    public String setStorePassword() {
        SignJarType v1 = this.getSignJarType();
        return v1 == null ? null : v1.getAlias();
    }

    public void getSignerName(String param1) {
        SignJarType v2 = this.getSignJarType();
        boolean v3 = StringUtils.isNumeric(param1);
        if (v2 == null) {
            if (v3) {
                return;
            }
            v2 = this.getEffectiveSignJarType();
        }
        v2.setAlias(v3 ? "" : param1);
        this.setSignJarType(v2);
    }

    public String setSignerName() {
        SignJarType v1 = this.getSignJarType();
        return v1 == null ? null : ProjectSettings.encrypt(v1.getKeypass());
    }

    public void getOutputPath(String param1) {
        this.setOutputPath(ProjectSettings.decrypt(param1));
    }

    public void setOutputPath(String param1) {
        SignJarType v2 = this.getSignJarType();
        boolean v3 = StringUtils.isNumeric(param1);
        if (v2 == null) {
            if (v3) {
                return;
            }
            v2 = this.getEffectiveSignJarType();
        }
        v2.setKeypass(v3 ? null : param1);
        this.setSignJarType(v2);
    }

    public String getTimestampUrl() {
        SignJarType v1 = this.getSignJarType();
        if (v1 == null) {
            return null;
        }
        String string = v1.getSigfile();
        return string;
    }

    public void setTimestampUrl(String param1) {
        SignJarType v2 = this.getSignJarType();
        boolean v3 = StringUtils.isNumeric(param1);
        if (v2 == null) {
            if (v3) {
                return;
            }
            v2 = this.getEffectiveSignJarType();
        }
        v2.setSigfile(!v3 ? param1 : null);
        this.setSignJarType(v2);
    }

    public boolean isTimestamped() {
        SignJarType v1 = this.getSignJarType();
        return v1 != null && v1.isInternalsf();
    }

    public void setTimestamped(boolean param1) {
        SignJarType v2 = this.getSignJarType();
        if (!param1) {
            if (v2 != null) {
                v2.setInternalsf(Boolean.valueOf(false));
            }
        } else {
            if (v2 == null) {
                v2 = this.getEffectiveSignJarType();
            }
            v2.setInternalsf(Boolean.valueOf(true));
        }
        this.setSignJarType(v2);
    }

    public boolean isInternal() {
        SignJarType v1 = this.getSignJarType();
        if (v1 == null) return false;
        if (!v1.isSectionsonly()) return false;
        return true;
    }

    public void setInternal(boolean param1) {
        SignJarType v2 = this.getSignJarType();
        if (!param1) {
            if (v2 != null) {
                v2.setSectionsonly(Boolean.valueOf(false));
            }
        } else {
            if (v2 == null) {
                v2 = this.getEffectiveSignJarType();
            }
            v2.setSectionsonly(Boolean.valueOf(true));
        }
        this.setSignJarType(v2);
    }

    private final SignJarType getSignJarType() {
        return this.project.getDashoModel().getSignjar();
    }

    private final SignJarType getEffectiveSignJarType() {
        SignJarType v1 = this.objectFactory.createSignJarType();
        v1.setOption("off");
        v1.setValue("");
        this.project.getDashoModel().setSignjar(v1);
        return v1;
    }

    private final void setSignJarType(SignJarType param1) {
        if (param1 != null) {
            String v3;
            SignJarType v2 = this.objectFactory.createSignJarType();
            if (param1.isInternalsf()) {
                v2.setInternalsf(Boolean.valueOf(true));
            }
            if (param1.isSectionsonly()) {
                v2.setSectionsonly(Boolean.valueOf(true));
            }
            v2.setOption(BooleanFlagParser.isEnabled(v3 = param1.getOption()) ? null : v3);
            v2.setValue(param1.getValue());
            v2.setAlias(param1.getAlias());
            v2.setKeypass(param1.getKeypass());
            v2.setKeystore(param1.getKeystore());
            v2.setMaxmemory(param1.getMaxmemory());
            v2.setSigfile(param1.getSigfile());
            v2.setStorepass(param1.getStorepass());
            v2.setStoretype(param1.getStoretype());
            v2.setAddArgs(param1.getAddArgs());
            param1 = v2;
            if (!BooleanFlagParser.isEnabled(param1.getOption()) && !param1.isInternalsf() && !param1.isSectionsonly() && StringUtils.isNumeric(param1.getValue()) && StringUtils.isNumeric(param1.getAlias()) && StringUtils.isNumeric(param1.getKeypass()) && StringUtils.isNumeric(param1.getKeystore()) && StringUtils.isNumeric(param1.getMaxmemory()) && StringUtils.isNumeric(param1.getSigfile()) && StringUtils.isNumeric(param1.getStorepass()) && StringUtils.isNumeric(param1.getStoretype()) && StringUtils.isNumeric(param1.getAddArgs())) {
                param1 = null;
            }
            this.project.getDashoModel().setSignjar(param1);
        }
    }

    public static String encrypt(String param0) {
        String v1 = param0;
        if (StringUtils.isNumeric(param0)) return v1;
        if (param0.charAt(0) != '[') return v1;
        String string = param0;
        if (string.charAt(string.length() - 1) != ']') return v1;
        try {
            Cipher v2 = Cipher.getInstance("DESede");
            v2.init(2, SECRET_KEY);
            return new String(v2.doFinal(Base64.getDecoder().decode(param0.substring(1, param0.length() - 1))));
        }
        catch (RuntimeException v2) {
            throw v2;
        }
        catch (Exception v2) {
            throw new RuntimeException(v2);
        }
    }

    public static String decrypt(String param0) {
        String v1 = param0;
        if (StringUtils.isNumeric(param0)) return v1;
        int v2 = param0.indexOf("${");
        int v3 = param0.lastIndexOf("}");
        if (v2 >= 0) {
            if (v3 > v2) return v1;
        }
        try {
            Cipher v4 = Cipher.getInstance("DESede");
            v4.init(1, SECRET_KEY);
            return "[" + Base64.getEncoder().encodeToString(v4.doFinal(param0.getBytes())) + "]";
        }
        catch (RuntimeException v4) {
            throw v4;
        }
        catch (Exception v4) {
            throw new RuntimeException(v4);
        }
    }

    public String getPasswordPrompt() {
        SignJarType v1 = this.getSignJarType();
        if (v1 == null) {
            return "";
        }
        String string = v1.getAddArgs();
        return string;
    }

    public void setPassword(String param1) {
        SignJarType v2 = this.getSignJarType();
        if (param1 == null) {
            if (v2 != null) {
                v2.setAddArgs(param1);
            }
        } else {
            if (v2 == null) {
                v2 = this.getEffectiveSignJarType();
            }
            v2.setAddArgs(param1);
        }
        this.setSignJarType(v2);
    }

    static {
        try {
            InputStream v0 = ProjectSettings.class.getClassLoader().getResourceAsStream("DashOProUI.properties");
            try {
                if (v0 == null) {
                    throw new IllegalStateException("Properties file not found in resources");
                }
                Properties v2 = new Properties();
                v2.load(v0);
                String v3 = v2.getProperty("PassKey");
                if (v3 == null || v3.trim().isEmpty()) {
                    throw new IllegalStateException("PassKey not defined in DashOProUI.properties");
                }
                SECRET_KEY = new SecretKeySpec(v3.getBytes(CHARSET), ALGORITHM);
            }
            finally {
                if (v0 != null) {
                    v0.close();
                }
            }
        }
        catch (IOException v0) {
            throw new RuntimeException("Failed to load DashOProUI.properties", v0);
        }
        catch (Exception v0) {
            throw new RuntimeException(v0);
        }
    }
}
