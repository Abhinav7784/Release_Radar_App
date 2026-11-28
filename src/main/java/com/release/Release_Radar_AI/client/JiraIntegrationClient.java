package com.release.Release_Radar_AI.client;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class JiraIntegrationClient {

    private final WebClient webClient;

    public JiraIntegrationClient(
            WebClient.Builder webClientBuilder,
            @Value("${jira.api.base-url}") String jiraBaseUrl) {

        this.webClient = webClientBuilder
                .baseUrl(jiraBaseUrl)
                .build();
    }

    public String getSprintSummary(Long sprintId) {

        System.out.printf("getSprintSummary 1");

        return webClient.get()
                .uri("/api/jira/sprint-summary?sprintId={sprintId}", sprintId)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    public String getSprintHealth(Long sprintId) {

        System.out.printf("getSprintHealth 2");

        return webClient.get()
                .uri("/api/jira/sprint-health?sprintId={sprintId}", sprintId)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }


    public String getReleaseSummary(Long fixVersionId) {

        System.out.printf("getReleaseSummary 3");
        String releaseSummary = webClient.get()
                .uri("/api/jira/release-summary?fixVersionId={fixVersionId}",
                        fixVersionId)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        System.out.printf("Release Summary : "+releaseSummary);
        return releaseSummary;
    }


    public String getReleases() {

        System.out.printf("getReleases 4");
        return webClient.get()
                .uri("/api/jira/releases")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }


    public String getSprintWorkload(Long sprintId) {

        System.out.printf("getSprintWorkload 5");
        return webClient.get()
                .uri("/api/jira/workload?sprintId={sprintId}", sprintId)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }



}
