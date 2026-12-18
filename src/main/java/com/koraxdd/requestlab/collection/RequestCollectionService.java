package com.koraxdd.requestlab.collection;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RequestCollectionService {
    private final RequestCollectionRepository requestCollectionRepository;

    public RequestCollectionService(RequestCollectionRepository requestCollectionRepository) {
        this.requestCollectionRepository = requestCollectionRepository;
    }

    public List<RequestCollection> getCollections(UUID userId) {
        return requestCollectionRepository.findAllByUserId(userId);
    }
}
