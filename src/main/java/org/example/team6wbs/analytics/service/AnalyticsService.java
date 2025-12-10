package org.example.team6wbs.analytics.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.example.team6wbs.analytics.RawLocation;
import org.example.team6wbs.analytics.entity.Location;
import org.example.team6wbs.analytics.repository.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class AnalyticsService {

    private final LocationRepository locationRepository;

    public AnalyticsService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    public String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip) || !ip.contains(",")) {
            return request.getRemoteAddr();
        }
        return ip.split(",")[0];
    }

    public RawLocation getRawLocation(String address) {
        RestTemplate restTemplate = new RestTemplate();
        String json = restTemplate.getForObject("http://ip-api.com/json/" + address, String.class);

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);

            double lat = root.path("lat").asDouble();
            double lon = root.path("lon").asDouble();

            String desc = root.path("city").textValue() + ", " + root.path("regionName").textValue();

            return new RawLocation(lat, lon, desc);

        } catch(JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Location getLocation(HttpServletRequest request) {
        String address = this.getClientIp(request);
        RawLocation rawLocation = this.getRawLocation(address);
        Location location = this.locationRepository.findByLatitudeAndLongitude(rawLocation.getLatitude(), rawLocation.getLongitude());
        if(location == null) {
            location = new Location(rawLocation);
            this.locationRepository.save(location);
        }
        return location;
    }
}
