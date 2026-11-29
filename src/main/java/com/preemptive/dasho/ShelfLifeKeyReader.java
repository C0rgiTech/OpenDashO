package com.preemptive.dasho;

import com.preemptive.dasho.ShelfLifeToken;
import com.preemptive.dasho.SignatureHelper;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

public final class ShelfLifeKeyReader {
    private static final byte[] CERTIFICATE_KEY_BYTES;
    private static final byte[] CERTIFICATE_IV_BYTES;
    private static final byte[] HMAC_KEY_BYTES;
    private static final byte[] IDENTITY_KEY_BYTES;
    private static final byte[] IDENTITY_IV_BYTES;
    private static final DocumentBuilderFactory DOCUMENT_BUILDER_FACTORY;
    private static final XPathFactory XPATH_FACTORY;
    private static final XPathExpression SHELF_LIFE_ID_PATH;
    private static final XPathExpression CERTIFICATE_PATH;
    private static final XPathExpression SIGNATURE_PATH;
    private static final Base64.Decoder BASE64_DECODER;
    private final transient byte[] shelfLifeId;
    private final transient byte[] certificate;
    private final transient byte[] signature;

    public ShelfLifeKeyReader(File param1) throws GeneralSecurityException, IOException {
        this(new FileReader(param1));
    }

    public ShelfLifeKeyReader(Reader param1) throws GeneralSecurityException, IOException {
        this(ShelfLifeKeyReader.readAll(param1));
    }

   public ShelfLifeKeyReader(String param1) throws GeneralSecurityException {
      int v2 = param1.indexOf("<data>");
      int v3 = param1.indexOf("</data>", v2);
      if (v2 >= 0 && v3 >= 0) {
         var v4 = param1.substring(v2 + 6, v3);
         v2 = param1.indexOf("<check>", v3);
         v3 = param1.indexOf("</check>", v2);
         if (v2 >= 0 && v3 >= 0) {
            Object var19;
            label72: {
               try {
                  byte var10001 = 1;
                  byte var20 = 3;
                  var10001 = 12;
                  byte var21 = 12;
                  var var18 = Mac.getInstance("HmacSHA1");
                  var18.init(new SecretKeySpec(SignatureHelper.hashWithKey(SignatureHelper.hmac(HMAC_KEY_BYTES, 81), 32), "HmacSHA1"));
                  if (!Arrays.equals(BASE64_DECODER.decode(param1.substring(v2 + 7, v3)), var18.doFinal(v4.getBytes("UTF-16LE")))) {
                     throw new GeneralSecurityException("Key data failed integrity check");
                  }

                  Object v6 = DOCUMENT_BUILDER_FACTORY.newDocumentBuilder()
                     .parse(
                        new ByteArrayInputStream(
                           SignatureHelper.sign(
                              false,
                              SignatureHelper.hashWithKey(SignatureHelper.hmac(CERTIFICATE_KEY_BYTES, 42), 32),
                              SignatureHelper.hashWithKey(SignatureHelper.hmac(CERTIFICATE_IV_BYTES, 81), 16),
                              BASE64_DECODER.decode(v4)
                           )
                        )
                     );
                  var v7 = (String)SHELF_LIFE_ID_PATH.evaluate(v6, XPathConstants.STRING);
                  var v8 = (String)CERTIFICATE_PATH.evaluate(v6, XPathConstants.STRING);
                  var v9 = (String)SIGNATURE_PATH.evaluate(v6, XPathConstants.STRING);
                  if (!isBlank(v7) && !isBlank(v8) && !isBlank(v9)) {
                     this.shelfLifeId = SignatureHelper.sign(
                        false,
                        SignatureHelper.hashWithKey(SignatureHelper.hmac(IDENTITY_KEY_BYTES, 42), 32),
                        SignatureHelper.hashWithKey(SignatureHelper.hmac(IDENTITY_IV_BYTES, 81), 16),
                        BASE64_DECODER.decode(v7)
                     );
                     this.certificate = BASE64_DECODER.decode(v8);
                     this.signature = BASE64_DECODER.decode(v9);
                     if (!SignatureHelper.verify(this.certificate, this.shelfLifeId, this.signature)) {
                        byte var24 = 17;
                        var24 = 17;
                        byte var23 = 34;
                        throw new GeneralSecurityException("Key data failed integrity check");
                     }

                     return;
                  }

                  byte var10003 = 6;
                  byte var10002 = 6;
                  throw new GeneralSecurityException("Malformed key data");
               } catch (UnsupportedEncodingException var10) {
                  var19 = var10;
               } catch (ParserConfigurationException var11) {
                  var19 = var11;
               } catch (SAXException var12) {
                  var19 = var12;
                  break label72;
               } catch (IOException var13) {
                  var19 = var13;
                  break label72;
               } catch (XPathExpressionException var14) {
                  var19 = var14;
               }

               var var17 = var19;
               throw new RuntimeException((Throwable)var17);
            }

            var v5 = var19;
            throw new GeneralSecurityException("Malformed key data", (Throwable)v5);
         } else {
            throw new InvalidKeyException("Malformed key data");
         }
      } else {
         throw new InvalidKeyException("Malformed key data");
      }
   }
    public ShelfLifeToken getKeyInfo() {
        return new ShelfLifeToken(this);
    }

    public final byte[] getShelfLifeId() {
        return ShelfLifeKeyReader.copyBytes(this.shelfLifeId);
    }

    public final byte[] getCertificate() {
        return ShelfLifeKeyReader.copyBytes(this.certificate);
    }

    public final byte[] getSignature() {
        return ShelfLifeKeyReader.copyBytes(this.signature);
    }

    private static boolean isBlank(String param0) {
        if (param0 == null) return true;
        if (param0.length() != 0) return false;
        return true;
    }

    private static byte[] copyBytes(byte[] param0) {
        byte[] v1 = new byte[param0.length];
        System.arraycopy(param0, 0, v1, 0, v1.length);
        return v1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static String readAll(Reader param0) throws IOException {
        String v52;
        try {
            StringBuffer v1 = new StringBuffer();
            char[] v2 = new char[256];
            while (true) {
                int v3 = param0.read(v2);
                if (v3 == -1) {
                    v52 = v1.toString();
                    break;
                }
                v1.append(v2, 0, v3);
            }
        } catch (Throwable v4) {
            try {
                param0.close();
            } catch (IOException iOException) {
            }
            throw v4;
        }
        param0.close();
        return v52;
    }

    private static DocumentBuilderFactory createDocumentBuilderFactory() throws ParserConfigurationException {
        DocumentBuilderFactory v0 = DocumentBuilderFactory.newInstance();
        v0.setNamespaceAware(true);
        v0.setValidating(false);
        v0.setExpandEntityReferences(false);
        v0.setXIncludeAware(false);
        v0.setFeature("http://javax.xml.XMLConstants/feature/secure-processing", true);
        v0.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        v0.setFeature("http://xml.org/sax/features/external-general-entities", false);
        v0.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        v0.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        ShelfLifeKeyReader.setAttributeSafely(v0, "http://javax.xml.XMLConstants/property/accessExternalDTD", "");
        ShelfLifeKeyReader.setAttributeSafely(v0, "http://javax.xml.XMLConstants/property/accessExternalSchema", "");
        return v0;
    }

    private static void setAttributeSafely(DocumentBuilderFactory param0, String param1, String param2) {
        try {
            param0.setAttribute(param1, param2);
            return;
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return;
        }
    }

    static {
        XPATH_FACTORY = XPathFactory.newInstance();
        BASE64_DECODER = Base64.getDecoder();
        try {
            DOCUMENT_BUILDER_FACTORY = ShelfLifeKeyReader.createDocumentBuilderFactory();
            SHELF_LIFE_ID_PATH = XPATH_FACTORY.newXPath().compile("/ShelfLifeKey/ShelfLifeID/text()");
            CERTIFICATE_PATH = XPATH_FACTORY.newXPath().compile("/ShelfLifeKey/Certificate/text()");
            SIGNATURE_PATH = XPATH_FACTORY.newXPath().compile("/ShelfLifeKey/Signature/text()");
        }
        catch (XPathExpressionException v0) {
            throw new RuntimeException(v0);
        }
        catch (ParserConfigurationException v0) {
            throw new ExceptionInInitializerError(v0);
        }
        try {
            IDENTITY_KEY_BYTES = "Hx:Y.\\2.}^<N@.<dvoL\\h1W>[pQ$=#".getBytes("UTF-16LE");
            IDENTITY_IV_BYTES = "P@)P02$c/jB%]64pKG?X$^@gQck<{5.".getBytes("UTF-16LE");
            CERTIFICATE_KEY_BYTES = "#[e)0]DfXWRc0+L{2p1b232R,Ik<Lg".getBytes("UTF-16LE");
            CERTIFICATE_IV_BYTES = "G~:/2i#.y-<snYue?71rA0D=~u^2()".getBytes("UTF-16LE");
            HMAC_KEY_BYTES = "=6fcNyehB%UY![JFuwu7T6<Hb~v5/W".getBytes("UTF-16LE");
        }
        catch (UnsupportedEncodingException v0) {
            throw new Error(v0);
        }
    }
}

