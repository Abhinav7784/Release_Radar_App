
package com.release.Release_Radar_AI.tools;

import com.release.Release_Radar_AI.client.JiraIntegrationClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class ReleaseListTools {

    private final JiraIntegrationClient jiraIntegrationClient;

    public ReleaseListTools(
            JiraIntegrationClient jiraIntegrationClient) {
        this.jiraIntegrationClient = jiraIntegrationClient;
    }

    @Tool(description = """
            Retrieve all available Jira releases (fix versions)
            from the configured Jira project.

            Returns:
            - Release ID
            - Release name
            - Release date
            - Released status
            - Archived status

            Use this tool when the user asks:
            - What releases are available?
            - List all Jira releases.
            - Show upcoming releases.
            - Find a release by name.

            Use the returned release ID as fixVersionId
            when calling the release summary tool.

            Never invent release IDs or release details.
            """)
    public String getReleases() {

        return jiraIntegrationClient.getReleases();
    }
}
