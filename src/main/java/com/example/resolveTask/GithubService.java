package com.example.resolveTask;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import org.slf4j.*;

import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class GithubService {

    private final ClientGitHub clientGitHub;
    private static final Logger logger = LoggerFactory.getLogger(GithubService.class);

    public JsonNode getRepositories(String owner) {
        logger.info("Github Service getRepositories");
        return clientGitHub.responseForRepository(owner);
    }

    public HashMap<String, String> getRepositoriesByForkStatus(JsonNode githubData , String isFork) {
        HashMap<String, String> repositoriesInfo = new HashMap<>();
        logger.info("Github Service getRepositoriesByForkStatus");
        githubData.forEach(element -> {
            if (element.get("fork").toString().equals(isFork)) {
                String name = "Repository name: " + element.get("name").asText();
                String owner = element.get("owner").get("login").asText();
                String branch = element.get("commits_url").asText();
                String moreInfo = "Owner: " + owner + ", branches: " + branch;
                repositoriesInfo.put(name, moreInfo);
            } else {
                logger.info("It is not fork");
            }
        });

        return repositoriesInfo;
    }
}