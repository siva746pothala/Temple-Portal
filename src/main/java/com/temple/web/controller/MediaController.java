package com.temple.web.controller;

import com.temple.web.service.LocalMediaStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;

@RestController
@RequestMapping("/media")
public class MediaController {

    private final LocalMediaStorageService mediaService;

    public MediaController(LocalMediaStorageService mediaService) {
        this.mediaService = mediaService;
    }

    @GetMapping("/{category}/{filename}")
    public ResponseEntity<Resource> serveImage(@PathVariable String category, @PathVariable String filename) throws IOException {
        Resource resource = mediaService.loadAsResource(category, filename);
        String mimeType = Files.probeContentType(resource.getFile().toPath());
        MediaType mediaType = (mimeType != null) ? MediaType.parseMediaType(mimeType) : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .cacheControl(CacheControl.maxAge(java.time.Duration.ofHours(6)))
                .body(resource);
    }
}
