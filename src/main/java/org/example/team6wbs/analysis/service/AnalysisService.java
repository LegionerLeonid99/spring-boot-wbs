package org.example.team6wbs.analysis.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.team6wbs.utility.Pair;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AnalysisService {

    public Pair<Double, Double> getCoordinates(String address) {
        RestTemplate restTemplate = new RestTemplate();
        String json = restTemplate.getForObject("http://ip-api.com/json/" + address, String.class);

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);

            double lat = root.path("lat").asDouble();
            double lon = root.path("lon").asDouble();

            String location = root.path("city").textValue() + ", " + root.path("regionName").textValue();

            return new Pair(lat, lon);

        } catch(JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }

    }
}
