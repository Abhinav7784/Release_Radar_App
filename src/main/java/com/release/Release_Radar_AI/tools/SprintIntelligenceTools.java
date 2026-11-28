
package com.release.Release_Radar_AI.tools;

import com.release.Release_Radar_AI.client.JiraIntegrationClient;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class SprintIntelligenceTools {

    private final JiraIntegrationClient jiraIntegrationClient;

    public SprintIntelligenceTools(
            JiraIntegrationClient jiraIntegrationClient) {

        this.jiraIntegrationClient = jiraIntegrationClient;
    }

    @Tool(description = """
            Generate a comprehensive Jira Sprint Intelligence Report.

            Retrieves and combines:
            1. Sprint Summary
            2. Sprint Health
            3. Sprint Workload

            Returns overall sprint progress, stories, bugs,
            completed and pending issues, status breakdown,
            stale and overdue issues, developer workload,
            and issues needing attention.

            Use this tool when the user requests a complete
            sprint intelligence report or comprehensive
            sprint analysis.

            Use the supplied sprint ID.
            Never invent Jira information.
            """)
    public String getSprintIntelligenceReport(Long sprintId) {

        try {

            System.out.println(
                    ">>> Generating Sprint Intelligence Report: "
                            + sprintId
            );

            // 1. Get Sprint Summary
            String summary =
                    jiraIntegrationClient.getSprintSummary(sprintId);

            // 2. Get Sprint Health
            String health =
                    jiraIntegrationClient.getSprintHealth(sprintId);

            // 3. Get Sprint Workload
            String workload =
                    jiraIntegrationClient.getSprintWorkload(sprintId);

            // Combine all three JSON responses
            String report = """
                    {
                        "sprintId": %d,
                        "sprintSummary": %s,
                        "sprintHealth": %s,
                        "sprintWorkload": %s
                    }
                    """.formatted(
                    sprintId,
                    summary,
                    health,
                    workload
            );

            System.out.println(
                    ">>> Sprint Intelligence Report generated successfully"
            );

            return report;

        } catch (Exception ex) {

            System.err.println(
                    ">>> Sprint Intelligence Report failed: "
                            + ex.getMessage()
            );

            throw new IllegalStateException(
                    "Unable to generate Sprint Intelligence Report "
                            + "for sprint ID: " + sprintId,
                    ex
            );
        }
    }
}
