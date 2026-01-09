package com.example.resolveTask;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.client.*;
import java.util.Map;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = "github.endpoint=http://localhost:8081")
class GithubControllerTest {

    private WireMockServer wireMockServer;

    @LocalServerPort
    private int appPort;

    @Autowired
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        int wireMockPort = 8081; // do application w wesrsji tesotwej
        wireMockServer = new WireMockServer(WireMockConfiguration.options().port(wireMockPort));
        wireMockServer.start();
        WireMock.configureFor("localhost", wireMockPort);
    }

    @AfterEach
    void tearDown() {
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }

    @Test
    @DisplayName("Should return positive value with formatted data from GitHub")
    void githubShouldReturnPositiveValue() {
        // Give
        String owner = "Patryk244";
        String githubResponse = """
            [
                {
                    "name": "aircraft-application",
                    "fork": false,
                    "owner": { "login": "Patryk244" },
                    "commits_url": "https://api.github.com/repos/Patryk244/aircraft-application/commits"
                }
            ]
            """;

        stubFor(get(urlEqualTo("/users/" + owner + "/repos"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(githubResponse)));

        String baseUrl = "http://localhost:" + appPort + "/v1/git?owner=" + owner + "&isFork=false";

        // When
        ResponseEntity<Map> response = restTemplate.getForEntity(baseUrl, Map.class);


        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("Repository name: aircraft-application"));
        assertEquals("Owner: Patryk244, branches: https://api.github.com/repos/Patryk244/aircraft-application/commits",
                response.getBody().get("Repository name: aircraft-application"));
    }

    @Test
    @DisplayName("Should return {} value with formatted data from GitHub")
    void githubShouldReturnEmptyMap() {
        // Give
        String owner = "Patryk244";
        String githubResponse = "{}";

        stubFor(get(urlEqualTo("/users/" + owner + "/repos"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(githubResponse)));

        String baseUrl = "http://localhost:" + appPort + "/v1/git?owner=" + owner + "&isFork=true";

        // When
        ResponseEntity<Map> response = restTemplate.getForEntity(baseUrl, Map.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Should handle with error")
    void githubShouldReturnErrorValueWithStandardRestTemplate() {
        // Given
        String owner = "Not";
        stubFor(get(urlEqualTo("/users/" + owner + "/repos"))
                .willReturn(aResponse().withStatus(404)));

        String baseUrl = "http://localhost:" + appPort + "/v1/git?owner=" + owner + "&isFork=false";

        // When & Then
        HttpClientErrorException exception = assertThrows(HttpClientErrorException.class, () -> {
            restTemplate.getForEntity(baseUrl, Map.class);
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getResponseBodyAsString().contains("404 NOT_FOUND"));
    }
}