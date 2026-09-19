package com.github.bogdanovmn.orbit.fit;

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
@RequestMapping("/fit")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
class FitController {

    private final FitService fitService;

    @GetMapping
    List<FitBrief> list(@CurrentUserId UUID userId) {
        return fitService.list(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    FitBrief upload(@RequestParam("file") MultipartFile file, @CurrentUserId UUID userId) {
        return fitService.upload(file, userId);
    }

    @GetMapping("/{id}")
    FitDetail get(@PathVariable UUID id, @CurrentUserId UUID userId) {
        return fitService.get(id, userId);
    }

    @DeleteMapping("/{id}")
    void delete(@PathVariable UUID id, @CurrentUserId UUID userId) {
        fitService.delete(id, userId);
    }
}