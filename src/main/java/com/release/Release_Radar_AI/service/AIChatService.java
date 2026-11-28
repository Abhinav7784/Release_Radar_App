
package com.release.Release_Radar_AI.service;

import com.release.Release_Radar_AI.tools.SprintTools;
import com.release.Release_Radar_AI.tools.SprintHealthTools;
import com.release.Release_Radar_AI.tools.ReleaseTools;
import com.release.Release_Radar_AI.tools.ReleaseListTools;
import com.release.Release_Radar_AI.tools.SprintWorkloadTools;
import com.release.Release_Radar_AI.tools.SprintIntelligenceTools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;


@Service
public class AIChatService {

    private final ChatClient chatClient;
    private final SprintTools sprintTools;
    private final SprintHealthTools sprintHealthTools;
    private final ReleaseTools releaseTools;
    private final ReleaseListTools releaseListTools;
    private final SprintWorkloadTools sprintWorkloadTools;
    private final SprintIntelligenceTools sprintIntelligenceTools;


    public AIChatService(
            ChatClient chatClient,
            SprintTools sprintTools,
            SprintHealthTools sprintHealthTools,
            ReleaseTools releaseTools, ReleaseListTools releaseListTools, SprintWorkloadTools sprintWorkloadTools, SprintIntelligenceTools sprintIntelligenceTools) {

        this.chatClient = chatClient;
        this.sprintTools = sprintTools;
        this.sprintHealthTools = sprintHealthTools;
        this.releaseTools = releaseTools;
        this.releaseListTools = releaseListTools;
        this.sprintWorkloadTools = sprintWorkloadTools;
        this.sprintIntelligenceTools = sprintIntelligenceTools;
    }

    public Mono<String> chat(String message) {

        return Mono.fromCallable(() ->
                chatClient.prompt()
                        .user(message)
                        .tools(
                                sprintTools,
                                sprintHealthTools,
                                releaseTools,
                                releaseListTools,
                                sprintWorkloadTools,
                                sprintIntelligenceTools
                        )
                        .call()
                        .content()
        ).subscribeOn(Schedulers.boundedElastic());
    }
}
