package com.koraxdd.requestlab.collection;

import com.koraxdd.requestlab.user.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/collections")
public class RequestCollectionController {
    private final RequestCollectionService requestCollectionService;

    public RequestCollectionController(RequestCollectionService requestCollectionService) {
        this.requestCollectionService = requestCollectionService;
    }

    @GetMapping
    public ResponseEntity<List<RequestCollection>> getCollections(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<RequestCollection> collections = requestCollectionService.getCollections(userDetails.getUser().getId());

        return ResponseEntity.ok(collections);
    }
}
