package com.koraxdd.requestlab.request;

import com.koraxdd.requestlab.request.dto.SavedRequestRequest;
import com.koraxdd.requestlab.request.dto.SavedRequestResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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

    @PutMapping("/{id}")
    public ResponseEntity<SavedRequestResponse> updateSavedRequest(@PathVariable UUID id,
                                                                   @Valid @RequestBody SavedRequestRequest savedRequestRequest,
                                                                   Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        SavedRequestResponse request = savedRequestService.updateSavedRequest(id, savedRequestRequest, userId);

        return ResponseEntity.ok(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSavedRequest(@PathVariable UUID id, Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        savedRequestService.deleteSavedRequest(id, userId);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
