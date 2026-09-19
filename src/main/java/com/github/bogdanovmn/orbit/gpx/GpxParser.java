package com.github.bogdanovmn.orbit.gpx;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.XMLConstants;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class GpxParser {

    Track parse(byte[] content) {
        Document document = document(content);
        List<TrackPoint> points = new ArrayList<>();
        NodeList trkPoints = document.getElementsByTagName("trkpt");
        for (int i = 0; i < trkPoints.getLength(); i++) {
            Element trkpt = (Element) trkPoints.item(i);
            points.add(
                new TrackPoint(
                    coordinate(trkpt, "lat"),
                    coordinate(trkpt, "lon"),
                    childValue(trkpt, "ele")
                        .map(Double::parseDouble)
                        .orElse(null),
                    childValue(trkpt, "time")
                        .map(GpxParser::parseTime)
                        .orElse(null)
                )
            );
        }
        return new Track(
            trackName(document),
            List.copyOf(points)
        );
    }

    private Document document(byte[] content) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            return factory.newDocumentBuilder().parse(
                new ByteArrayInputStream(content)
            );
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new IllegalArgumentException("Invalid GPX file", e);
        }
    }

    private String trackName(Document document) {
        NodeList tracks = document.getElementsByTagName("trk");
        for (int i = 0; i < tracks.getLength(); i++) {
            Optional<String> name = childValue((Element) tracks.item(i), "name");
            if (name.isPresent()) {
                return name.get();
            }
        }
        return childValue(
                (Element) document.getElementsByTagName("metadata").item(0),
                "name"
            )
            .orElse(null);
    }

    private double coordinate(Element element, String attribute) {
        return Double.parseDouble(element.getAttribute(attribute).strip());
    }

    private Optional<String> childValue(Element element, String childName) {
        if (element == null) {
            return Optional.empty();
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element childElement
                && childElement.getTagName().equals(childName)
            ) {
                String value = child.getTextContent().strip();
                return value.isEmpty() ? Optional.empty() : Optional.of(value);
            }
        }
        return Optional.empty();
    }

    private static Instant parseTime(String value) {
        try {
            return OffsetDateTime.parse(value).toInstant();
        } catch (DateTimeParseException noOffset) {
            return LocalDateTime.parse(value).toInstant(ZoneOffset.UTC);
        }
    }
}