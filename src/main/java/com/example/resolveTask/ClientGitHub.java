package com.example.resolveTask;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import org.springframework.web.util.UriComponentsBuilder;


@Component
@RequiredArgsConstructor
public class ClientGitHub {

    private final RestTemplate restTemplate;

    @Value("${github.endpoint}")
    private String apiGithub;

    private String getRepository(String owner) {
        return UriComponentsBuilder.fromUriString(apiGithub + "/users/" +  owner + "/repos")
                .build()
                .toUriString();
    }

    public JsonNode responseForRepository(String owner) {
        return restTemplate.getForObject(getRepository(owner), JsonNode.class);
    }

}