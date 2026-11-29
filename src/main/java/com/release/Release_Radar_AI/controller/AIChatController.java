package com.release.Release_Radar_AI.controller;

import com.release.Release_Radar_AI.dto.ChatRequest;
import com.release.Release_Radar_AI.dto.ChatResponse;
import com.release.Release_Radar_AI.service.AIChatService;
import com.release.Release_Radar_AI.service.PdfGeneratorService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api/ai")
public class AIChatController {

    private final AIChatService aiChatService;
    private final PdfGeneratorService pdfGeneratorService;

    public AIChatController(AIChatService aiChatService, PdfGeneratorService pdfGeneratorService) {
        this.aiChatService = aiChatService;
        this.pdfGeneratorService = pdfGeneratorService;
    }

    @PostMapping("/chat")
    public Mono<ChatResponse> chat(@RequestBody ChatRequest request) {

        return aiChatService.chat(request.message())
                .map(ChatResponse::new);
    }

//    @PostMapping(
//            value = "/chat/pdf",
//            produces = MediaType.APPLICATION_PDF_VALUE
//    )
//    public Mono<ResponseEntity<byte[]>> chatPdf(
//            @RequestBody ChatRequest request) {
//
//        return aiChatService.chat(request.message())
//
//                .flatMap(response ->
//                        Mono.fromCallable(() ->
//                                        pdfGeneratorService.generate(response)
//                                )
//                                .subscribeOn(Schedulers.boundedElastic())
//                )
//
//                .map(pdf ->
//                        ResponseEntity.ok()
//                                .header(
//                                        HttpHeaders.CONTENT_DISPOSITION,
//                                        "attachment; filename=Sprint-Action-Plan.pdf"
//                                )
//                                .contentType(MediaType.APPLICATION_PDF)
//                                .body(pdf)
//                );
//    }

    @PostMapping(
            value = "/chat/pdf",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    public Mono<ResponseEntity<byte[]>> chatPdf(
            @RequestBody ChatRequest request) {

        return aiChatService.chat(request.message())
                .flatMap(response ->
                        Mono.fromCallable(() ->
                                pdfGeneratorService.generate(response)
                        ).subscribeOn(Schedulers.boundedElastic())
                )
                .map(pdf ->
                        ResponseEntity.ok()
                                .header(
                                        HttpHeaders.CONTENT_DISPOSITION,
                                        "attachment; filename=Sprint-Action-Plan.pdf"
                                )
                                .contentType(MediaType.APPLICATION_PDF)
                                .contentLength(pdf.length)
                                .body(pdf)
                );
    }
}
