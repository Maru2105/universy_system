package org.example.Client;

import org.example.Client.model.User;
import org.springframework.http.*;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Arrays;

public class ApiClient {
    private final RestTemplate rest;
    private final String baseUrl;
    private final HttpHeaders defaultHeaders = new HttpHeaders();

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        defaultHeaders.setContentType(MediaType.APPLICATION_JSON);
        defaultHeaders.setAccept(List.of(MediaType.APPLICATION_JSON));

        this.rest = new RestTemplate();
        boolean hasJacksonConverter = rest.getMessageConverters().stream()
                .anyMatch(c -> c instanceof MappingJackson2HttpMessageConverter);
        if (!hasJacksonConverter) {
            rest.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
        }
    }



    public User login(String username, String password) {
        String b64 = Base64.getEncoder()
                .encodeToString((username + ":" + password)
                        .getBytes(StandardCharsets.UTF_8));
        defaultHeaders.set(HttpHeaders.AUTHORIZATION, "Basic " + b64);

        return get("/api/users/me", User.class);
    }

    public <T> T get(String path, Class<T> respType) {
        HttpEntity<Void> ent = new HttpEntity<>(defaultHeaders);
        ResponseEntity<T> resp = rest.exchange(
                baseUrl + path,
                HttpMethod.GET,
                ent,
                respType
        );
        return resp.getBody();
    }

    public <T> List<T> getList(String path, Class<T[]> arrType) {
        T[] arr = get(path, arrType);
        return Arrays.asList(arr);
    }


    public <T> T postForObject(String path, Object body, Class<T> respType) {
        HttpHeaders headers = new HttpHeaders();
        headers.putAll(defaultHeaders);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<Object> ent = new HttpEntity<>(body, headers);
        ResponseEntity<T> resp = rest.exchange(
                baseUrl + path,
                HttpMethod.POST,
                ent,
                respType
        );
        return resp.getBody();
    }
}
