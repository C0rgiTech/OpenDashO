package com.preemptive.dasho;

import com.preemptive.dasho.EmptyEntityResolver;
import com.preemptive.dasho.FileUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.xml.sax.EntityResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

public final class XmlUtils {
    private static final EntityResolver ENTITY_RESOLVER = new EmptyEntityResolver();
    private static TransformerFactory TRANSFORMER_FACTORY;

    public static DocumentBuilder newDocumentBuilder() throws ParserConfigurationException {
        return XmlUtils.newDocumentBuilderNonValidating(false);
    }

    public static DocumentBuilder newDocumentBuilderNonValidating(boolean param0) throws ParserConfigurationException {
        DocumentBuilderFactory v1 = XmlUtils.newDocumentBuilderFactory(param0);
        DocumentBuilder v2 = v1.newDocumentBuilder();
        v2.setEntityResolver(ENTITY_RESOLVER);
        v2.setErrorHandler(new ErrorHandler(){

            @Override
            public void error(SAXParseException param1) throws SAXException {
                throw param1;
            }

            @Override
            public void fatalError(SAXParseException param1) throws SAXException {
                throw param1;
            }

            @Override
            public void warning(SAXParseException param1) throws SAXException {
                throw param1;
            }
        });
        return v2;
    }

    public static DocumentBuilderFactory newDocumentBuilderFactory(boolean param0) throws ParserConfigurationException {
        DocumentBuilderFactory v1 = DocumentBuilderFactory.newInstance();
        v1.setNamespaceAware(true);
        v1.setValidating(false);
        v1.setExpandEntityReferences(false);
        v1.setIgnoringComments(param0);
        v1.setXIncludeAware(false);
        v1.setFeature("http://javax.xml.XMLConstants/feature/secure-processing", true);
        v1.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        v1.setFeature("http://xml.org/sax/features/external-general-entities", false);
        v1.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        v1.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        XmlUtils.setFactoryFeature(v1, "http://javax.xml.XMLConstants/property/accessExternalDTD", "");
        XmlUtils.setFactoryFeature(v1, "http://javax.xml.XMLConstants/property/accessExternalSchema", "");
        return v1;
    }

    public static SAXParserFactory newSaxParserFactory() throws ParserConfigurationException {
        SAXParserFactory v0 = SAXParserFactory.newInstance();
        v0.setNamespaceAware(true);
        v0.setValidating(false);
        v0.setXIncludeAware(false);
        XmlUtils.setSaxFeature(v0, "http://javax.xml.XMLConstants/feature/secure-processing", true);
        XmlUtils.setSaxFeature(v0, "http://apache.org/xml/features/disallow-doctype-decl", true);
        XmlUtils.setSaxFeature(v0, "http://xml.org/sax/features/external-general-entities", false);
        XmlUtils.setSaxFeature(v0, "http://xml.org/sax/features/external-parameter-entities", false);
        XmlUtils.setSaxFeature(v0, "http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        return v0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static Transformer newTransformer() throws TransformerException {
        Transformer v0;
        synchronized (XmlUtils.class) {
            if (TRANSFORMER_FACTORY == null) {
                TRANSFORMER_FACTORY = TransformerFactory.newInstance();
                TRANSFORMER_FACTORY.setFeature("http://javax.xml.XMLConstants/feature/secure-processing", true);
                XmlUtils.setTransformerFeature(TRANSFORMER_FACTORY, "http://javax.xml.XMLConstants/property/accessExternalDTD", "");
                XmlUtils.setTransformerFeature(TRANSFORMER_FACTORY, "http://javax.xml.XMLConstants/property/accessExternalStylesheet", "");
            }
            // ** MonitorExit[v0] (shouldn't be in output)
            v0 = TRANSFORMER_FACTORY.newTransformer();
            ((Transformer)v0).setOutputProperty("omit-xml-declaration", "no");
            ((Transformer)v0).setOutputProperty("method", "xml");
            ((Transformer)v0).setOutputProperty("encoding", "UTF-8");
            ((Transformer)v0).setOutputProperty("indent", "yes");
            return v0;
        }
    }

    public static Document parse(InputStream param0) throws IOException {
        Throwable v22;
        block4: {
        Document v1 = null;
            try {
                v1 = XmlUtils.newDocumentBuilder().parse(param0);
            }
            catch (ParserConfigurationException | SAXException v2) {
                try {
                    throw new IOException(v2);
                }
                catch (Throwable v23) {
                    v22 = v23;
                    break block4;
                }
            }
            FileUtils.closeQuietly(param0);
            return v1;
        }
        FileUtils.closeQuietly(param0);
        if (v22 instanceof IOException) {
            throw (IOException)v22;
        }
        throw new IOException(v22);
    }

    public static InputStream toInputStream(Document param0) throws TransformerException {
        String v6;
        StringWriter v1 = new StringWriter();
        StreamResult v2 = new StreamResult(v1);
        Transformer v3 = XmlUtils.newTransformer();
        DocumentType v4 = param0.getDoctype();
        if (v4 != null) {
            String v5 = v4.getPublicId();
            if (v5 != null) {
                v3.setOutputProperty("doctype-public", v5);
            }
            if ((v6 = v4.getSystemId()) != null) {
                v3.setOutputProperty("doctype-system", v6);
            }
        }
        v3.transform(new DOMSource(param0), v2);
        v6 = param0.getInputEncoding();
        if (v6 == null) {
            return new ByteArrayInputStream(v1.toString().getBytes());
        }
        try {
            return new ByteArrayInputStream(v1.toString().getBytes(v6));
        }
        catch (UnsupportedEncodingException unsupportedEncodingException) {
            return new ByteArrayInputStream(v1.toString().getBytes());
        }
    }

    private static void setFactoryFeature(DocumentBuilderFactory param0, String param1, String param2) {
        try {
            param0.setAttribute(param1, param2);
        }
        catch (IllegalArgumentException illegalArgumentException) {}
    }

    private static void setTransformerFeature(TransformerFactory param0, String param1, String param2) {
        try {
            param0.setAttribute(param1, param2);
            return;
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return;
        }
    }

    private static void setSaxFeature(SAXParserFactory param0, String param1, boolean param2) throws ParserConfigurationException {
        try {
            param0.setFeature(param1, param2);
            return;
        }
        catch (SAXException v3) {
            ParserConfigurationException v4 = new ParserConfigurationException("Unable to configure SAX parser feature: " + param1);
            v4.initCause(v3);
            throw v4;
        }
    }
}

