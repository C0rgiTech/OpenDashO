package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.support.logging.DiagnosticMessage;
import com.preemptive.dasho.support.text.HtmlDocumentFormatter;
import com.preemptive.dasho.project.rules.ItemDescription;
import com.preemptive.dasho.support.text.StringUtils;
import java.util.List;
import java.util.Properties;

public class LicenseRecord {
    private HtmlDocumentFormatter license = new HtmlDocumentFormatter();
    private BuildContext memberReference;
    private boolean valid;
    private Properties properties;
    private final String licenseId;
    private String productCode;
    private ItemDescription signature;

    public LicenseRecord(BuildContext param1) {
        this.memberReference = param1;
        this.licenseId = param1.getDisplayName();
        this.properties = param1.getProperties();
        this.validate();
    }

    private final void validate() {
        this.signature = new ItemDescription();
        List<CheckLocationTypeAdapter> v1 = this.memberReference.getSourceFiles();
        this.valid = false;
        if (v1 != null && v1.size() > 0) {
            this.signature = v1.size() == 1 ? new ItemDescription(v1.get(0)) : new ItemDescription(v1);
        }
    }

    public boolean isValid() {
        return this.valid;
    }

    public String getLicenseId() {
        return this.licenseId;
    }

    public String getProductCode() {
        return this.signature.getTitle();
    }

    public String getSignature() {
        return this.signature.getSubtitle();
    }

    public BuildContext getMemberReference() {
        return this.memberReference;
    }

    public void update() {
        this.productCode = null;
        if (this.memberReference != null) {
            this.properties = this.memberReference.getProperties();
            this.validate();
        }
    }

    public String formatList(List<DiagnosticMessage> param1) {
        if (this.productCode == null) {
            StringBuilder v2 = new StringBuilder();
            for (DiagnosticMessage v4 : param1) {
                this.appendTo(v2, v4);
            }
            if (v2.length() > 2) {
                v2.setLength(v2.length() - 2);
            }
            this.productCode = v2.toString();
        }
        return this.productCode;
    }

    private final void appendTo(StringBuilder param1, DiagnosticMessage param2) {
        if (param2 == null) {
            return;
        }
        String v3 = this.properties.getProperty(param2.getKey(), "");
        if (v3.length() > 0) {
            String v4 = param2.getDetail();
            if (v4 != null) {
                v3 = v4;
            }
            if (param2.isError()) {
                v3 = StringUtils.stripAccents(v3);
            }
            param1.append(param2.getMessage()).append("=").append(v3).append(", ");
        }
    }
}
