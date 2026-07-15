package org.example.create.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.create.dtos.ShortenRequestDTO;
import org.example.create.dtos.ShortenResponseDTO;
import org.example.create.service.URLShorteningService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
public class CreateController {

    private final URLShorteningService urlShorteningService;

    @Value("${app.base-url}")
    private String baseUrl;

    @PostMapping("/shorten")
    public ResponseEntity<ShortenResponseDTO> shorten(
            @Valid @RequestBody ShortenRequestDTO request) {

        System.out.println("Controller hit");
        log.info("Shorten Controller: new shorten url request received for url " + request.getUrl());
        String code = urlShorteningService.shorten(request.getUrl(), request.getAlias(), request.getTtl());
        log.info("Shorten Controller: url shortened to " + code);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ShortenResponseDTO(code, baseUrl + "/" + code));
    }
}