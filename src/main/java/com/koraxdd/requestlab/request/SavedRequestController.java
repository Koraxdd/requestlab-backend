package com.koraxdd.requestlab.request;

import com.koraxdd.requestlab.request.dto.SavedRequestResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/requests")
public class SavedRequestController {
    private final SavedRequestService savedRequestService;

    public SavedRequestController(SavedRequestService savedRequestService) {
        this.savedRequestService = savedRequestService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<SavedRequestResponse> getSavedRequest(@PathVariable UUID id, Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        SavedRequestResponse request = savedRequestService.getSavedRequest(id, userId);

        return ResponseEntity.ok(request);
    }
}
