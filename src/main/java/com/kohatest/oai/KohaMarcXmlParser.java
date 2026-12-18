package com.kohatest.oai;

import com.kohatest.dto.MarcControlFieldDto;
import com.kohatest.dto.MarcDataFieldDto;
import com.kohatest.dto.MarcRecordDto;
import com.kohatest.dto.MarcSubfieldDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class KohaMarcXmlParser {
    private static final Logger LOGGER = LoggerFactory.getLogger(KohaMarcXmlParser.class);

    private static final String MARC_NS = "http://www.loc.gov/MARC21/slim";
    private final XMLInputFactory xmlInputFactory;

    public KohaMarcXmlParser() {
        this.xmlInputFactory = XMLInputFactory.newInstance();
        this.xmlInputFactory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        this.xmlInputFactory.setProperty("javax.xml.stream.isSupportingExternalEntities", false);
    }

    public MarcRecordDto parse(String xml) {
        if (xml == null || xml.isBlank()) {
            throw new IllegalStateException("Leere OAI-PMH-Antwort");
        }

        try {
            XMLStreamReader reader = xmlInputFactory.createXMLStreamReader(new StringReader(xml));

            String leader = "";
            String errorCode = null;
            StringBuilder errorMessage = new StringBuilder();

            List<MarcControlFieldDto> controlfields = new ArrayList<>();
            List<MarcDataFieldDto> datafields = new ArrayList<>();

            boolean inError = false;
            boolean inLeader = false;
            boolean inControl = false;
            boolean inData = false;
            boolean inSubfield = false;

            String currentTag = null;
            String ind1 = " ";
            String ind2 = " ";
            String subfieldCode = null;
            List<MarcSubfieldDto> currentSubfields = null;

            StringBuilder text = new StringBuilder();

            while (reader.hasNext()) {
                int event = reader.next();
                switch (event) {
                    case XMLStreamConstants.START_ELEMENT -> {
                        text.setLength(0);
                        String local = reader.getLocalName();
                        String ns = reader.getNamespaceURI();

                        if ("error".equals(local)) {
                            inError = true;
                            errorCode = reader.getAttributeValue(null, "code");
                        } else if (MARC_NS.equals(ns) && "leader".equals(local)) {
                            inLeader = true;
                        } else if (MARC_NS.equals(ns) && "controlfield".equals(local)) {
                            inControl = true;
                            currentTag = reader.getAttributeValue(null, "tag");
                        } else if (MARC_NS.equals(ns) && "datafield".equals(local)) {
                            inData = true;
                            currentTag = reader.getAttributeValue(null, "tag");
                            ind1 = Objects.toString(reader.getAttributeValue(null, "ind1"), " ");
                            ind2 = Objects.toString(reader.getAttributeValue(null, "ind2"), " ");
                            currentSubfields = new ArrayList<>();
                        } else if (inData && MARC_NS.equals(ns) && "subfield".equals(local)) {
                            inSubfield = true;
                            subfieldCode = reader.getAttributeValue(null, "code");
                        }
                    }
                    case XMLStreamConstants.CHARACTERS, XMLStreamConstants.CDATA ->
                            text.append(reader.getText());
                    case XMLStreamConstants.END_ELEMENT -> {
                        String local = reader.getLocalName();

                        if (inError && "error".equals(local)) {
                            errorMessage.append(text.toString().trim());
                            inError = false;
                        } else if (inLeader && "leader".equals(local)) {
                            leader = text.toString();
                            inLeader = false;
                        } else if (inControl && "controlfield".equals(local)) {
                            if (currentTag != null) {
                                // Leerzeichen z. B. in 008 bewusst nicht trimmen
                                controlfields.add(new MarcControlFieldDto(text.toString(), currentTag));
                            }
                            inControl = false;
                            currentTag = null;
                        } else if (inSubfield && "subfield".equals(local)) {
                            if (currentSubfields != null && subfieldCode != null) {
                                currentSubfields.add(new MarcSubfieldDto(text.toString().trim(), subfieldCode));
                            }
                            inSubfield = false;
                            subfieldCode = null;
                        } else if (inData && "datafield".equals(local)) {
                            if (currentTag != null && currentSubfields != null) {
                                datafields.add(new MarcDataFieldDto(currentSubfields, currentTag, ind1, ind2));
                            }
                            inData = false;
                            currentTag = null;
                            currentSubfields = null;
                        }
                    }
                }
            }

            if (errorCode != null) {
                throw new IllegalStateException("OAI-PMH Fehler [" + errorCode + "]: " + errorMessage);
            }

            return new MarcRecordDto(leader, controlfields, datafields);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Fehler beim Parsen des MARCXML", e);
        }
    }
}