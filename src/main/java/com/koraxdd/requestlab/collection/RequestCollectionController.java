package com.koraxdd.requestlab.collection;

import com.koraxdd.requestlab.collection.dto.CollectionRequest;
import com.koraxdd.requestlab.collection.dto.CollectionResponse;
import com.koraxdd.requestlab.request.dto.SavedRequestRequest;
import com.koraxdd.requestlab.request.dto.SavedRequestResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/collections")
public class RequestCollectionController {
    private final RequestCollectionService requestCollectionService;

    public RequestCollectionController(RequestCollectionService requestCollectionService) {
        this.requestCollectionService = requestCollectionService;
    }

    @GetMapping
    public ResponseEntity<List<CollectionResponse>> getCollections(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        List<CollectionResponse> collections = requestCollectionService.getCollections(userId);

        return ResponseEntity.ok(collections);
    }

    @PostMapping
    public ResponseEntity<CollectionResponse> createCollection(@Valid @RequestBody CollectionRequest collectionRequest,
                                                               Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        CollectionResponse collection = requestCollectionService.createCollection(collectionRequest, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(collection);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CollectionResponse> renameCollection(@PathVariable UUID id,
                                                               @Valid @RequestBody CollectionRequest collectionRequest,
                                                               Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        CollectionResponse collection = requestCollectionService.renameCollection(id, collectionRequest, userId);

        return ResponseEntity.ok(collection);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCollection(@PathVariable UUID id, Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        requestCollectionService.deleteCollection(id, userId);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/{id}/requests")
    public ResponseEntity<List<SavedRequestResponse>> getSavedRequestsByCollection(@PathVariable UUID id,
                                                                                   Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        List<SavedRequestResponse> requests = requestCollectionService.getSavedRequestsByCollection(id, userId);

        return ResponseEntity.ok(requests);
    }

    @PostMapping("/{id}/requests")
    public ResponseEntity<SavedRequestResponse> saveRequestIntoCollection(@PathVariable UUID id,
                                                                          @Valid @RequestBody SavedRequestRequest savedRequestRequest,
                                                                          Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        SavedRequestResponse request = requestCollectionService.saveRequestIntoCollection(
                id,
                savedRequestRequest,
                userId
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(request);
    }
}
