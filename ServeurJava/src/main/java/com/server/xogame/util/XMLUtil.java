package com.server.xogame.util;

import com.server.xogame.model.MoveRequest;
import com.server.xogame.model.GameResponse;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import java.io.StringReader;
import java.io.StringWriter;

public class XMLUtil {

    public static MoveRequest parseMoveRequest(String xml) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(MoveRequest.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        return (MoveRequest) unmarshaller.unmarshal(new StringReader(xml));
    }

    public static String toXML(GameResponse response) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(GameResponse.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

        StringWriter writer = new StringWriter();
        marshaller.marshal(response, writer);
        return writer.toString();
    }

    public static String toXML(MoveRequest request) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(MoveRequest.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

        StringWriter writer = new StringWriter();
        marshaller.marshal(request, writer);
        return writer.toString();
    }
}