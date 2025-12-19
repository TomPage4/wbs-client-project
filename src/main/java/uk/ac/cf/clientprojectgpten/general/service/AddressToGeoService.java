package uk.ac.cf.clientprojectgpten.general.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Optional;

@Service
public class AddressToGeoService {

    private final RestTemplate restTemplate;

    public AddressToGeoService() {
        this.restTemplate = new RestTemplate();
    }

    public Optional<double[]> geocode(String address) {

        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Address is empty");
        }

        System.out.println("=== GEOCODING START ===");
        System.out.println("Input: " + address);

        String url = UriComponentsBuilder
                .fromHttpUrl("https://nominatim.openstreetmap.org/search")
                .queryParam("street", address)
                .queryParam("city", "Cardiff")
                .queryParam("country", "United Kingdom")
                .queryParam("countrycodes", "gb")
                .queryParam("format", "json")
                .queryParam("limit", 1)
                .queryParam("email", "paget@cardiff.ac.uk")
                .encode()
                .toUriString();

        System.out.println("URL: " + url);

        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "WBS-Dashboard/1.0 (paget@cardiff.ac.uk)");
        headers.set("Accept", "application/json");

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<JsonNode> response;
        try {
            response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    JsonNode.class
            );
        } catch (Exception e) {
            throw new IllegalArgumentException("Geocoding HTTP failure", e);
        }

        System.out.println("Status: " + response.getStatusCode());
        System.out.println("Body: " + response.getBody());

        JsonNode body = response.getBody();

        if (body == null || !body.isArray() || body.isEmpty()) {
//            throw new IllegalArgumentException(
//                    "Unable to determine location for address: " + address
//            );
            return Optional.empty();
        }

        JsonNode result = body.get(0);

        if (!result.has("lat") || !result.has("lon")) {
            throw new IllegalArgumentException("Malformed geocoding response");
        }

        double lat = result.get("lat").asDouble();
        double lon = result.get("lon").asDouble();

        System.out.println("Resolved lat=" + lat + ", lon=" + lon);
        System.out.println("=== GEOCODING END ===");

        return Optional.of(new double[]{lat, lon});
    }
}
