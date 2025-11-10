package app.services;

import app.utils.Utils;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class FetchTools {

    private final ObjectMapper mapper = new Utils().getObjectMapper();

    public <T> T getFromApi(String uri, Class<T> dtoClass) {
        try {
            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(uri))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("DEBUG RAW RESPONSE: " + response.body()); // <— TEMP DEBUG

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), dtoClass);
            } else {
                System.out.println("GET request failed: " + response.statusCode());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
