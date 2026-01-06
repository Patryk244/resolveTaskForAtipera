package com.example.resolveTask;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import org.slf4j.*;

import java.util.HashMap;

@RequiredArgsConstructor
@RestController
@RequestMapping("/v1")
public class GithubController {

    private final GithubService githubService;
    private static final Logger logger = LoggerFactory.getLogger(GithubController.class);


    @GetMapping("git")
    public ResponseEntity<HashMap<String, String>> allRepo(@RequestParam String isFork, @RequestParam String owner) {
        logger.info("Github API");
        JsonNode githubData = githubService.getRepositories(owner);
        HashMap<String, String> receivedInfoGithub =
                githubService.getRepositoriesByForkStatus(githubData, isFork);
        return ResponseEntity.ok(receivedInfoGithub);
    }
}