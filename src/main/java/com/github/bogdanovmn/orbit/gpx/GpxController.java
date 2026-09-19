package com.github.bogdanovmn.orbit.gpx;

import com.github.bogdanovmn.orbit.infrastructure.security.CurrentUserId;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/gpx")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
class GpxController {

    private final GpxService gpxService;

    @GetMapping
    List<GpxBrief> list(@CurrentUserId UUID userId) {
        return gpxService.list(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    GpxBrief upload(@RequestParam("file") MultipartFile file, @CurrentUserId UUID userId) {
        return gpxService.upload(file, userId);
    }

    @GetMapping("/{id}")
    GpxDetail get(
        @PathVariable UUID id,
        @RequestParam(defaultValue = "auto") String transport,
        @CurrentUserId UUID userId
    ) {
        return gpxService.get(id, Transport.byUrlParam(transport), userId);
    }

    @DeleteMapping("/{id}")
    void delete(@PathVariable UUID id, @CurrentUserId UUID userId) {
        gpxService.delete(id, userId);
    }
}