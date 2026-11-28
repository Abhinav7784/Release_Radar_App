
package com.release.Release_Radar_AI.tools;

import com.release.Release_Radar_AI.client.JiraIntegrationClient;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class SprintWorkloadTools {

    private final JiraIntegrationClient jiraIntegrationClient;

    public SprintWorkloadTools(
            JiraIntegrationClient jiraIntegrationClient) {
        this.jiraIntegrationClient = jiraIntegrationClient;
    }

    @Tool(description = """
            Retrieve developer-wise workload information
            for a Jira sprint using its sprint ID.

            Returns:
            - Total developers
            - Total issues
            - Developer account IDs
            - Developer names
            - Total assigned issues per developer
            - Stories and bugs per developer
            - Completed and pending issues per developer

            Use this tool when the user asks about:
            - Sprint workload
            - Developer workload
            - Developer-wise issue distribution
            - Assigned issues
            - Pending work per developer
            - Developer capacity distribution

            Preserve developer account IDs when distinguishing
            developers who have the same display name.

            Do not assume that workload equals available capacity.
            """)
    public String getSprintWorkload(Long sprintId) {

        return jiraIntegrationClient.getSprintWorkload(sprintId);
    }
}
