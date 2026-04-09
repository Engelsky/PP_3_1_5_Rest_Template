package ru.kata.resttemplate;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;

public class UserApiClient {
    private static final String USER_API_URL = "http://94.198.50.185:7081/api/users";

    private final RestTemplate restTemplate;
    private HttpHeaders headers;

    public UserApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void initSession() {
        ResponseEntity<User[]> response =
                restTemplate.exchange(USER_API_URL,  HttpMethod.GET, null, User[].class);

        checkStatus(response, "GET");

        User[] users = response.getBody();
        System.out.println("Список пользователей:");
        System.out.println(users != null ? Arrays.toString(users) : "null");

        String setCookie = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        if (setCookie == null || setCookie.isBlank()) {
            throw new IllegalStateException("Не удалось получить session id из Set-Cookie");
        }

        String sessionId = extractSessionId(setCookie);

        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add(HttpHeaders.COOKIE, sessionId);

        System.out.println("Session Id: " + sessionId);
    }

    public String createUser(User user) {
        return sendWithBody(HttpMethod.POST, USER_API_URL, user);
    }

    public String updateUser(User user) {
        return sendWithBody(HttpMethod.PUT, USER_API_URL, user);
    }

    public String deleteUser(Long id) {
        ensureSessionInitialized();

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                USER_API_URL + "/" + id, HttpMethod.DELETE, requestEntity, String.class);

        checkStatus(response, "DELETE");

        String body = requireBody(response, "DELETE");
        System.out.println("Ответ DELETE: " + body);
        return body;
    }

    private String sendWithBody(HttpMethod method, String url, User user) {
        ensureSessionInitialized();

        HttpEntity<User> requestEntity = new HttpEntity<>(user, headers);

        ResponseEntity<String> response =
                restTemplate.exchange(url, method, requestEntity, String.class);

        checkStatus(response, method.name());

        String body = requireBody(response, method.name());
        System.out.println("Ответ " + method.name() + ": " + body);
        return body;
    }

    private void ensureSessionInitialized() {
        if (headers == null) {
            throw new IllegalStateException("Сессия не инициализирована. Сначала вызови initSession()");
        }
    }

    private String extractSessionId(String setCookie) {
        return setCookie.split(";", 2)[0];
    }

    private void checkStatus(ResponseEntity<?> response, String methodName) {
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException(
                    "Запрос " + methodName + " завершился с ошибкой: " + response.getStatusCode()
            );
        }
    }

    private String requireBody(ResponseEntity<String> response, String methodName) {
        String body = response.getBody();
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("Пустой body в ответе " +  methodName);
        }
        return body;
    }
}