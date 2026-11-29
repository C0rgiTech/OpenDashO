package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.support.crypto.SignatureHelper;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.Properties;
import java.util.TreeSet;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public final class LicenseFile {
    public static boolean debug;
    private static final String ALGORITHM;
    private static final String MAC_ALGORITHM;
    private static final String DATE_FORMAT;
    private static final String SIGNATURE_PROPERTY;
    private static final String LICENSE_PROPERTY;
    private static final String XML_ENCODING;
    private static final String UTF_8;
    private static final String MESSAGE_DIGEST_ALGORITHM;
    private static final byte[] signatureBytes;
    private static final byte[] licenseBytes;
    private static final byte[] macBytes;
    private static final byte[] keyBytes;
    private static final byte[] payloadBytes;
    private static final String licenseType;
    private static final String licenseVersion;
    private static final String licenseId;
    private static final String customerName;
    private static final String registrationEmail;
    private static final String instanceId;
    private static final String flavor;
    private static final String maskedKey;
    private static final String warning;
    private static final String statusMessage;
    private static final String expirationText;
    private static final String issueDateText;
    private static final String token;
    private static final String rawContent;
    private static final String checksum;
    private static final TreeSet<String> warnings;
    private static final ExpiryWarningTask[] customProperties;
    private static final SimpleDateFormat dateFormat;
    private static final DocumentBuilderFactory documentBuilderFactory;
    private static final Base64.Decoder base64Decoder;
    private final transient byte[] signedBytes;
    private final transient Date issueDate;
    private final transient Date expirationDate;
    private final transient Properties properties;

    public Date getExpirationDate() {
        if (this.expirationDate == null) {
            return null;
        }
        Date date = new Date(this.expirationDate.getTime());
        return date;
    }

    public Date getIssueDate() {
        return new Date(this.issueDate.getTime());
    }

    public boolean isExpired() {
        return this.expirationDate != null ? !this.expirationDate.after(LicenseFile.getTimestamp()) : false;
    }

    public boolean isEvaluation() {
        return this.issueDate.before(LicenseFile.getTimestamp());
    }

    public String getLicenseId() {
        String string;
        try {
            string = new String(this.signedBytes, "UTF-16LE");
        }
        catch (UnsupportedEncodingException v1) {
            throw new RuntimeException(v1);
        }
        return string;
    }

    public int getLicenseVersion() {
        Date v1 = LicenseFile.getTimestamp();
        LicenseFile.setIssueDate(v1);
        if (v1.before(this.issueDate)) {
            return (int)((this.issueDate.getTime() - v1.getTime() + 3601000L) / 86400000L);
        }
        return 0;
    }

    public Properties getProperties() {
        Properties v1 = new Properties();
        if (!this.properties.isEmpty()) {
            v1.putAll((Map<?, ?>)this.properties);
        }
        return v1;
    }

    public static LicenseFile readFromFile(Date param0, File param1) {
        block3: {
            LicenseFile licenseFile;
            try {
                licenseFile = param1 != null ? LicenseFile.readFromReader(param0, new FileReader(param1)) : null;
            }
            catch (FileNotFoundException v2) {
                if (debug) {
                    v2.printStackTrace(System.err);
                }
                break block3;
            }
            return licenseFile;
        }
        return null;
    }

    public static LicenseFile readFromReader(Date param0, Reader param1) {
        try {
            if (param1 == null) return null;
            LicenseFile licenseFile = LicenseFile.readFromString(param0, LicenseFile.readAll(param1));
            return licenseFile;
        }
        catch (IOException v2) {
            if (!debug) return null;
            v2.printStackTrace(System.err);
            return null;
        }
    }

    public static LicenseFile readFromString(Date param0, String param1) {
        try {
            return new LicenseFile(param0, base64Decoder.decode(param1));
        }
        catch (GeneralSecurityException v2) {
            if (!debug) return null;
            v2.printStackTrace(System.err);
            return null;
        }
        catch (IllegalArgumentException v2) {
            if (!debug) return null;
            v2.printStackTrace(System.err);
            return null;
        }
    }

    private LicenseFile(Date param1, byte[] param2) throws GeneralSecurityException {
        try {
            this.properties = new Properties();
            setIssueDate(param1);
            Document v3 = LicenseFile.documentBuilderFactory.newDocumentBuilder().parse(new ByteArrayInputStream(SignatureHelper.sign(false, SignatureHelper.hashWithKey(SignatureHelper.hmac(LicenseFile.signatureBytes, 42), 32), SignatureHelper.hashWithKey(SignatureHelper.hmac(LicenseFile.licenseBytes, 81), 16), param2)));
            Element v4 = v3.getDocumentElement();
            if (!v4.getNodeName().equals("ShelfLifeToken")) {
                throw new GeneralSecurityException("Malformed token data");
            }
            byte[] v5 = null;
            byte[] v6 = null;
            byte[] v7 = null;
            byte[] v8 = null;
            byte[] v9 = null;
            byte[] v10 = null;
            Date v11 = null;
            Date v12 = null;
            NodeList v13 = v4.getChildNodes();
            for (int v14 = 0; v14 < v13.getLength(); ++v14) {
                Node v15 = v13.item(v14);
                String v16 = v15.getNodeName();
                if (v16.equals("PreEmptiveCertificate")) {
                    v5 = LicenseFile.base64Decoder.decode(LicenseFile.getNodeText(v15));
                    continue;
                }
                if (v16.equals("ShelfLifeID")) {
                    v10 = SignatureHelper.sign(false, SignatureHelper.hashWithKey(SignatureHelper.hmac(LicenseFile.keyBytes, 42), 32), SignatureHelper.hashWithKey(SignatureHelper.hmac(LicenseFile.payloadBytes, 81), 16), LicenseFile.base64Decoder.decode(LicenseFile.getNodeText(v15)));
                    continue;
                }
                if (v16.equals("PreEmptiveSignature")) {
                    v6 = LicenseFile.base64Decoder.decode(LicenseFile.getNodeText(v15));
                    continue;
                }
                if (v16.equals("ExpirationDate")) {
                    if (v11 != null) {
                        throw new GeneralSecurityException("Malformed token data");
                    }
                    v11 = LicenseFile.dateFormat.parse(LicenseFile.getNodeText(v15));
                    continue;
                }
                if (v16.equals("ExpirationPeriod")) {
                    if (v11 != null) {
                        throw new GeneralSecurityException("Malformed token data");
                    }
                    int v17 = Integer.parseInt(LicenseFile.getNodeText(v15));
                    if (v17 < 0) {
                        throw new GeneralSecurityException("Malformed token data");
                    }
                    v11 = this.addDays(param1, v17);
                    continue;
                }
                if (v16.equals("WarningDate")) {
                    String v18 = LicenseFile.getNodeText(v15);
                    if (v18 == null || v18.length() <= 0) continue;
                    if (v12 != null) {
                        throw new GeneralSecurityException("Malformed token data");
                    }
                    v12 = LicenseFile.dateFormat.parse(v18);
                    continue;
                }
                if (v16.equals("WarningPeriod")) {
                    String v19 = LicenseFile.getNodeText(v15);
                    if (v19 == null || v19.length() <= 0) continue;
                    if (v12 != null) {
                        throw new GeneralSecurityException("Malformed token data");
                    }
                    int v20 = Integer.parseInt(v19);
                    if (v20 < 0) {
                        throw new GeneralSecurityException("Malformed token data");
                    }
                    v12 = this.addDays(v11, -v20);
                    continue;
                }
                if (v16.equals("UserCertificate")) {
                    v7 = LicenseFile.base64Decoder.decode(LicenseFile.getNodeText(v15));
                    continue;
                }
                if (v16.equals("UserSignature")) {
                    v8 = LicenseFile.base64Decoder.decode(LicenseFile.getNodeText(v15));
                    continue;
                }
                if (v16.equals("UserHMAC")) {
                    v9 = LicenseFile.base64Decoder.decode(LicenseFile.getNodeText(v15));
                    continue;
                }
                if (!v16.equals("Property")) continue;
                this.parseNode(v15);
            }
            if (v5 == null || v6 == null || v10 == null || v11 == null) {
                throw new GeneralSecurityException("Malformed token data");
            }
            if (v7 == null) {
                if (v9 == null) {
                    throw new GeneralSecurityException("Malformed token data");
                }
            }
            else if (v8 == null) {
                throw new GeneralSecurityException("Malformed token data");
            }
            if (v12 != null && v12.after(v11)) {
                throw new GeneralSecurityException("Malformed token data");
            }
            String v21 = this.appendNodeText(v4, new StringBuffer()).toString();
            if (v7 == null) {
                Mac v22 = Mac.getInstance("HmacSHA1");
                v22.init(new SecretKeySpec(SignatureHelper.hashWithKey(SignatureHelper.hmac(LicenseFile.macBytes, 81), 32), "HmacSHA1"));
                if (!Arrays.equals(v9, v22.doFinal(v21.getBytes("UTF-16LE")))) {
                    throw new GeneralSecurityException("Token data failed integrity check");
                }
            }
            else if (!SignatureHelper.verify(v7, v21.getBytes("UTF-16LE"), v8)) {
                throw new GeneralSecurityException("Token data failed integrity check");
            }
            if (!SignatureHelper.verify(v5, v10, v6)) {
                throw new GeneralSecurityException("Token data failed integrity check");
            }
            this.signedBytes = v10;
            this.issueDate = v11;
            this.expirationDate = v12;
        }
        catch (ParserConfigurationException v23) {
            throw new RuntimeException(v23);
        }
        catch (IOException | DOMException | java.text.ParseException | SAXException v24) {
            throw new GeneralSecurityException("Malformed token data", v24);
        }
    }

    private final Date addDays(Date param1, int param2) {
        if (param1 == null) {
            throw new IllegalArgumentException("base");
        }
        return new Date(param1.getTime() + (long)param2 * 86400000L);
    }

    private static void setIssueDate(Date param0) {
        if (param0 != null) {
            param0.setHours(0);
            param0.setMinutes(0);
            param0.setSeconds(0);
        }
    }

    private final void parseNode(Node param1) throws GeneralSecurityException {
        String v2 = null;
        String v3 = null;
        NodeList v4 = param1.getChildNodes();
        int v5 = 0;
        while (true) {
            if (v5 >= v4.getLength()) {
                if (v2 == null) throw new GeneralSecurityException("Malformed token data");
                if (v2.length() == 0) throw new GeneralSecurityException("Malformed token data");
                if (v3 == null) {
                    throw new GeneralSecurityException("Malformed token data");
                }
                this.properties.setProperty(v2, v3);
                return;
            }
            Node v6 = v4.item(v5);
            String v7 = v6.getNodeName();
            if (v7.equals("Name")) {
                v2 = LicenseFile.getNodeText(v6);
            } else if (v7.equals("Value")) {
                v3 = LicenseFile.getNodeText(v6);
            }
            ++v5;
        }
    }

    private final StringBuffer appendNodeText(Node param1, StringBuffer param2) {
        if (warnings.contains(param1.getNodeName())) return param2;
        param1.normalize();
        NodeList v3 = param1.getChildNodes();
        if (v3.getLength() == 1 && v3.item(0).getNodeType() == 3) {
            param2.append(LicenseFile.getNodeText(param1));
            return param2;
        } else {
            for (int v4 = 0; v4 < v3.getLength(); ++v4) {
                this.appendNodeText(v3.item(v4), param2);
            }
        }
        return param2;
    }

   public static Date getTimestamp() {
      int v0 = customProperties.length;
      var v1 = new Thread[v0];

      for (int v2 = 0; v2 < v0; v2++) {
         v1[v2] = new Thread(customProperties[v2]);
      }

      Date var6 = new Date();

      for (int v3 = 0; v3 < v0; v3++) {
         v1[v3].start();
      }

      for (int var7 = 0; var7 < v0; var7++) {
         try {
            v1[var7].join(2000L);
         } catch (InterruptedException var5) {
         }
      }

      for (int var8 = 0; var8 < v0; var8++) {
         var v4 = customProperties[var8].expirationDate;
         if (v4 != null && v4.after(var6)) {
            var6 = v4;
         }
      }

      return var6;
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
   private static String readAll(Reader param0) throws IOException {
      try {
         var v1 = new StringBuffer();
         var v2 = new char[256];

         while (true) {
            var v3 = param0.read(v2);
            if (v3 == -1) {
               return v1.toString();
            }

            v1.append(v2, 0, v3);
         }
      } finally {
         try {
            param0.close();
         } catch (IOException var8) {
         }
      }
   }

    private static DocumentBuilderFactory getDocumentBuilderFactory() throws ParserConfigurationException {
        DocumentBuilderFactory v0 = DocumentBuilderFactory.newInstance();
        v0.setNamespaceAware(true);
        v0.setValidating(false);
        v0.setExpandEntityReferences(false);
        v0.setXIncludeAware(false);
        v0.setFeature("http://javax.xml.XMLConstants/feature/secure-processing", true);
        v0.setFeature(DATE_FORMAT, true);
        v0.setFeature(SIGNATURE_PROPERTY, false);
        v0.setFeature(LICENSE_PROPERTY, false);
        v0.setFeature(XML_ENCODING, false);
        LicenseFile.configureFactory(v0, "http://javax.xml.XMLConstants/property/accessExternalDTD", "");
        LicenseFile.configureFactory(v0, "http://javax.xml.XMLConstants/property/accessExternalSchema", "");
        return v0;
    }

    private static void configureFactory(DocumentBuilderFactory param0, String param1, String param2) {
        try {
            param0.setAttribute(param1, param2);
        }
        catch (IllegalArgumentException illegalArgumentException) {}
    }

    private static String getNodeText(Node param0) throws DOMException {
        String v1 = "";
        if (param0.getNodeType() == 2) {
            return param0.getNodeValue();
        }
        Node v2 = param0.getFirstChild();
        if (v2 == null) return v1;
        Node v3 = v2.getNextSibling();
        if (v3 != null) {
            StringBuffer v4 = new StringBuffer();
            LicenseFile.collectNodeText(param0, v4);
            return v4.toString();
        }
        if (v2.getNodeType() != 3) return LicenseFile.getNodeText(v2);
        return v2.getNodeValue();
    }

   private static void collectNodeText(Node param0, StringBuffer param1) throws DOMException {
      for (Node v2 = param0.getFirstChild(); v2 != null; v2 = v2.getNextSibling()) {
         if (v2.getNodeType() == 3) {
            param1.append(v2.getNodeValue());
         } else {
            collectNodeText(v2, param1);
         }
      }
   }

    public static /* synthetic */ String getRawContent() {
        return "HEAD";
    }

    static {
        warnings = new TreeSet();
        customProperties = new ExpiryWarningTask[]{new ExpiryWarningTask("http://www.google.com"), new ExpiryWarningTask("http://time.gov")};
        dateFormat = new SimpleDateFormat("MM/dd/yyyy");
        base64Decoder = Base64.getDecoder();
        ALGORITHM = "Malformed token data";
        MAC_ALGORITHM = "Token data failed integrity check";
        DATE_FORMAT = "http://apache.org/xml/features/disallow-doctype-decl";
        SIGNATURE_PROPERTY = "http://xml.org/sax/features/external-general-entities";
        LICENSE_PROPERTY = "http://xml.org/sax/features/external-parameter-entities";
        XML_ENCODING = "http://apache.org/xml/features/nonvalidating/load-external-dtd";
        UTF_8 = "UTF-16LE";
        MESSAGE_DIGEST_ALGORITHM = "HmacSHA1";
        licenseType = "HEAD";
        licenseVersion = "ShelfLifeToken";
        licenseId = "UserCertificate";
        customerName = "UserSignature";
        registrationEmail = "UserHMAC";
        instanceId = "PreEmptiveCertificate";
        flavor = "PreEmptiveSignature";
        maskedKey = "ShelfLifeID";
        warning = "WarningDate";
        statusMessage = "WarningPeriod";
        expirationText = "ExpirationDate";
        issueDateText = "ExpirationPeriod";
        token = "Property";
        rawContent = "Value";
        checksum = "Name";
        try {
            documentBuilderFactory = LicenseFile.getDocumentBuilderFactory();
            warnings.add(customerName);
        }
        catch (ParserConfigurationException v0) {
            throw new ExceptionInInitializerError(v0);
        }
        warnings.add(registrationEmail);
        try {
            signatureBytes = "Dbj7+6wGataas3xWAm3#j61A!OwFq:".getBytes(UTF_8);
            licenseBytes = "JtA>4h{vJ<lnhr-o8P+KFVgHQuD+R_".getBytes(UTF_8);
            keyBytes = "Hx:Y.\\2.}^<N@.<dvoL\\h1W>[pQ$=#".getBytes(UTF_8);
            payloadBytes = "P@)P02$c/jB%]64pKG?X$^@gQck<{5.".getBytes(UTF_8);
            macBytes = "mh$a4[hkV,T(vME(0tSVRncmO%0d%;".getBytes(UTF_8);
        }
        catch (UnsupportedEncodingException v0) {
            throw new Error(v0);
        }
    }

    private static class ExpiryWarningTask
    implements Runnable {
        private final String licenseId;
        public Date expirationDate;

        public ExpiryWarningTask(String param1) {
            this.licenseId = param1;
        }

        @Override
        public void run() {
            this.getExpirationDate();
        }

        public Date getExpirationDate() {
            try {
                URL v1 = new URL(this.licenseId);
                HttpURLConnection v2 = (HttpURLConnection)v1.openConnection();
                v2.setConnectTimeout(1000);
                v2.setReadTimeout(1000);
                v2.setAllowUserInteraction(false);
                v2.setRequestMethod("HEAD");
                try {
                    this.expirationDate = new Date(v2.getDate());
                    return this.expirationDate;
                }
                finally {
                    v2.disconnect();
                }
            }
            catch (IOException iOException) {
                this.expirationDate = null;
            }
            return this.expirationDate;
        }
    }
}
