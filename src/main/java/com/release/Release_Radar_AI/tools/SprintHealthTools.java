
package com.release.Release_Radar_AI.tools;

import com.release.Release_Radar_AI.client.JiraIntegrationClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class SprintHealthTools {

    private final JiraIntegrationClient jiraIntegrationClient;

    public SprintHealthTools(
            JiraIntegrationClient jiraIntegrationClient) {
        this.jiraIntegrationClient = jiraIntegrationClient;
    }

    @Tool(description = """
            Retrieve the health information of a Jira sprint.

            Returns:
            - Total issues
            - Completed issues
            - In-progress issues
            - Not-started issues
            - Overdue issues
            - Stale issues
            - Issues needing attention
            - Completion percentage
            - Details of issues needing attention

            Use this tool when the user asks about sprint health,
            overdue issues, stale issues, sprint risks,
            or issues requiring attention.

            """)
    public String getSprintHealth(Long sprintId) {

        return jiraIntegrationClient.getSprintHealth(sprintId);
    }
}
