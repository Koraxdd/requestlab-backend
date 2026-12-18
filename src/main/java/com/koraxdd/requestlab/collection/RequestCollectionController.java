package com.koraxdd.requestlab.collection;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public ResponseEntity<List<RequestCollection>> getCollections(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        List<RequestCollection> collections = requestCollectionService.getCollections(userId);

        return ResponseEntity.ok(collections);
    }
}
