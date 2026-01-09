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
    private static final String NAME = "name";
    private static final String OWNER = "owner";
    private static final String LOGIN = "login";
    private static final String COMMITS_URL = "commits_url";


    public JsonNode getRepositories(String owner) {
        logger.info("Github Service getRepositories");
        return clientGitHub.responseForRepository(owner);
    }

    public HashMap<String, String> getRepositoriesByForkStatus(String ownerGit , String isFork) {
        JsonNode githubData = getRepositories(ownerGit);
        HashMap<String, String> repositoriesInfo = new HashMap<>();
        logger.info("Github Service getRepositoriesByForkStatus");
        githubData.forEach(element -> {
            if (element.get("fork").toString().equals(isFork)) {
                String name = "Repository name: " + element.get(NAME).asString();
                String owner = element.get(OWNER).get(LOGIN).asString();
                String branch = element.get(COMMITS_URL).asString(); // przenis do
                String moreInfo = "Owner: " + owner + ", branches: " + branch;
                repositoriesInfo.put(name, moreInfo);
            } else {
                logger.info("It is not fork");
            }
        });

        return repositoriesInfo;
    }
}