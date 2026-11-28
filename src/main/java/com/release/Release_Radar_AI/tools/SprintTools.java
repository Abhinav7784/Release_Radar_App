package com.release.Release_Radar_AI.tools;



import com.release.Release_Radar_AI.client.JiraIntegrationClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class SprintTools {

    private final JiraIntegrationClient jiraIntegrationClient;

    public SprintTools(JiraIntegrationClient jiraIntegrationClient) {
        this.jiraIntegrationClient = jiraIntegrationClient;
    }

    @Tool(description = """
            Get the summary of a Jira sprint.
            Returns total issues, stories, bugs, completed issues,
            pending issues and status breakdown.
            Use this tool when the user asks about sprint progress,
            sprint summary or sprint status.
            """)
    public String getSprintSummary(Long sprintId) {

        return jiraIntegrationClient.getSprintSummary(sprintId);
    }
}
