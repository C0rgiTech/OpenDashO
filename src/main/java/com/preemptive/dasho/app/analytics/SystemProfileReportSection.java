package com.preemptive.dasho.app.analytics;

import com.preemptive.dasho.support.time.Iso8601Date;
import com.preemptive.dasho.app.licensing.LicenseRecord2;
import com.preemptive.dasho.project.xml.XmlEscapeUtils;

public final class SystemProfileReportSection
extends XmlEscapeUtils {
    private static final String OS_KEY = "os";
    private static final String NAME_KEY = "name";
    private static final String SERVICE_PACK_MAJOR_KEY = "sp-major";
    private static final String SERVICE_PACK_MINOR_KEY = "sp-minor";
    private static final String PRODUCT_CODE_KEY = "product-code";
    private static final String INSTALLED_DATE_KEY = "installed-date";
    private final LicenseRecord2 systemProfile = stringEncoder.getRepository();

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "os");
    }

    public void writeSectionBody(StringBuffer param1) {
        SystemProfileReportSection.appendStringAttribute((StringBuffer)param1, (String)"name", (String)this.systemProfile.licenseKey);
        SystemProfileReportSection.appendWideAttribute((StringBuffer)param1, (String)"sp-major", (long)this.systemProfile.issuedAt);
        SystemProfileReportSection.appendWideAttribute((StringBuffer)param1, (String)"sp-minor", (long)this.systemProfile.expiresAt);
        SystemProfileReportSection.appendElement((StringBuffer)param1, (String)"product-code", (String)SystemProfileReportSection.toHex((String)this.systemProfile.licensee));
        if (this.systemProfile.checkedAt != 0L) {
            SystemProfileReportSection.appendStringAttribute((StringBuffer)param1, (String)"installed-date", (String)new Iso8601Date(this.systemProfile.checkedAt).toString());
        }
    }
}
