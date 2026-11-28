
package com.release.Release_Radar_AI.tools;

import com.release.Release_Radar_AI.client.JiraIntegrationClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class ReleaseTools {

    private final JiraIntegrationClient jiraIntegrationClient;

    public ReleaseTools(JiraIntegrationClient jiraIntegrationClient) {
        this.jiraIntegrationClient = jiraIntegrationClient;
    }

    @Tool(description = """
            Retrieve the summary of a Jira software release using
            its fix version ID.

            Returns:
            - Release name
            - Release date
            - Total issues
            - Total stories
            - Total bugs
            - Completed issues
            - Pending issues
            - Status breakdown

            Use this tool when the user asks about release progress,
            release summary, release completion, pending bugs,
            or issues included in a release.

            The fixVersionId is required.
            """)
    public String getReleaseSummary(Long fixVersionId) {

        return jiraIntegrationClient.getReleaseSummary(fixVersionId);
    }
}
