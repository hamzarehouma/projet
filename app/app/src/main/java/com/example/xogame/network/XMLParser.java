package com.example.xogame.network;

import com.example.xogame.model.MoveRequest;
import com.example.xogame.model.GameResponse;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import java.io.IOException;

public class XMLParser {
    private static final XmlMapper xmlMapper = new XmlMapper();

    public static String toXML(Object object) throws IOException {
        return xmlMapper.writeValueAsString(object);
    }

    public static MoveRequest parseMoveRequest(String xml) throws IOException {
        return xmlMapper.readValue(xml, MoveRequest.class);
    }

    public static GameResponse parseGameResponse(String xml) throws IOException {
        return xmlMapper.readValue(xml, GameResponse.class);
    }

    public static Object fromXML(String xml) throws IOException {
        try {
            return xmlMapper.readValue(xml, MoveRequest.class);
        } catch (IOException e) {
            return xmlMapper.readValue(xml, GameResponse.class);
        }
    }
}