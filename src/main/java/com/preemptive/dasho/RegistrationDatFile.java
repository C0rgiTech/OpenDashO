package com.preemptive.dasho;

import com.preemptive.dasho.LicenseManager2;
import com.preemptive.dasho.TextFileReader;
import com.preemptive.dasho.XmlUtils;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DatFileException;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.Iterator;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

public class RegistrationDatFile {
    private Document document;
    private String cachedValue;

    public static File findDatFile() {
        File v1;
        File v2;
        Iterator<File> v0 = LicenseManager2.getLicenseFiles().iterator();
        do {
            if (v0.hasNext()) continue;
            return null;
        } while (!(v2 = new File(v1 = v0.next(), "dasho.dat")).canRead());
        return v2;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public RegistrationDatFile(File param1) {
        String v2;
        if (!param1.exists()) {
            throw new DashOError(this.describeReadError(param1));
        }
        if (!param1.canRead()) {
            throw new DatFileException(this.describeReadError(param1));
        }
        try {
            v2 = new TextFileReader(param1).readText();
        }
        catch (IOException v3) {
            // empty catch block
            throw new DatFileException(this.describeReadError(param1), v3);
        }
        try {
            InputSource v3 = new InputSource(new StringReader(v2));
            DocumentBuilderFactory v4 = XmlUtils.newDocumentBuilderFactory(false);
            DocumentBuilder v5 = v4.newDocumentBuilder();
            v5.setErrorHandler(new ErrorHandler(){

                @Override
                public void warning(SAXParseException param1) throws SAXException {
                }

                @Override
                public void error(SAXParseException param1) throws SAXException {
                    throw new SAXException("Parsing error", param1);
                }

                @Override
                public void fatalError(SAXParseException param1) throws SAXException {
                    throw new SAXException("Fatal parsing error", param1);
                }
            });
            this.document = v5.parse(v3);
            Element v6 = this.document.getDocumentElement();
            if (v6 == null) throw new SAXException("invalid/missing root");
            if (v6.getNodeName().equalsIgnoreCase("dasho")) return;
            throw new SAXException("invalid/missing root");
        }
        catch (ParserConfigurationException | SAXException | IOException v7) {
            throw new DatFileException(this.describeReadError(param1), v7);
        }
    }

    private final String describeReadError(File param1) {
        return "Registration error: " + param1.getPath() + " exists but is not readable.\nPlease run DashO again. If the issue persists, please contact PreEmptive Solutions Support.";
    }

    public final String getRegisteredValue() {
        if (this.cachedValue == null) {
            this.cachedValue = RegistrationDatFile.getElementText(this.findElement("6"));
        }
        return this.cachedValue;
    }

    private final Element findElement(String param1) {
        Node node;
        if (this.document == null) {
            throw new IllegalStateException();
        }
        if (param1 == null) throw new IllegalArgumentException();
        if (param1.length() == 0) {
            throw new IllegalArgumentException();
        }
        NodeList v2 = this.document.getDocumentElement().getElementsByTagName(RegistrationDatFile.getElementTag(param1));
        if (v2.getLength() == 0) {
            node = null;
            return (Element)node;
        }
        node = v2.item(0);
        return (Element)node;
    }

    private static String getElementTag(String param0) {
        return "r" + param0;
    }

    private static String getElementText(Element param0) {
        if (param0 == null) {
            return null;
        }
        param0.normalize();
        Node v1 = param0.getFirstChild();
        if (v1 == null) return "";
        if (v1.getNodeType() != 3) return "";
        String string = v1.getNodeValue().trim();
        return string;
    }
}

