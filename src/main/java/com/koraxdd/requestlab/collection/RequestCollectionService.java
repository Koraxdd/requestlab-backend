package com.koraxdd.requestlab.collection;

import com.koraxdd.requestlab.collection.dto.CollectionRequest;
import com.koraxdd.requestlab.collection.dto.CollectionResponse;
import com.koraxdd.requestlab.common.exception.RequestExecutionException;
import com.koraxdd.requestlab.request.SavedRequest;
import com.koraxdd.requestlab.request.SavedRequestRepository;
import com.koraxdd.requestlab.request.dto.SavedRequestRequest;
import com.koraxdd.requestlab.request.dto.SavedRequestResponse;
import com.koraxdd.requestlab.user.User;
import com.koraxdd.requestlab.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class RequestCollectionService {
    private final RequestCollectionRepository requestCollectionRepository;
    private final SavedRequestRepository savedRequestRepository;
    private final UserRepository userRepository;

    public RequestCollectionService(RequestCollectionRepository requestCollectionRepository,
                                    UserRepository userRepository, SavedRequestRepository savedRequestRepository) {
        this.requestCollectionRepository = requestCollectionRepository;
        this.savedRequestRepository = savedRequestRepository;
        this.userRepository = userRepository;
    }

    public List<CollectionResponse> getCollections(UUID userId) {
        return requestCollectionRepository.findAllByUserId(userId).stream()
                .map(collection -> new CollectionResponse(
                        collection.getId(),
                        collection.getName()
                ))
                .toList();
    }

    @Transactional
    public CollectionResponse createCollection(CollectionRequest collectionRequest, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        RequestCollection collection = requestCollectionRepository.save(new RequestCollection(
                user,
                collectionRequest.name()
        ));

        return new CollectionResponse(collection.getId(), collection.getName());
    }

    @Transactional
    public CollectionResponse renameCollection(UUID collectionId, CollectionRequest collectionRequest, UUID userId) {
        RequestCollection collection = getCollectionByIdAndUserId(collectionId, userId);

        collection.setName(collectionRequest.name());

        return new CollectionResponse(collection.getId(), collection.getName());
    }

    @Transactional
    public void deleteCollection(UUID collectionId, UUID userId) {
        RequestCollection collection = getCollectionByIdAndUserId(collectionId, userId);

        requestCollectionRepository.delete(collection);
    }

    public List<SavedRequestResponse> getSavedRequestsByCollection(UUID collectionId, UUID userId) {
        RequestCollection collection = getCollectionByIdAndUserId(collectionId, userId);

        return savedRequestRepository.findByCollectionId(collection.getId()).stream()
                .map(request -> new SavedRequestResponse(
                        request.getId(),
                        request.getCollection().getId(),
                        request.getName(),
                        request.getMethod(),
                        request.getUrl(),
                        request.getHeaders(),
                        request.getBody()
                )).toList();
    }

    @Transactional
    public SavedRequestResponse saveRequestIntoCollection(UUID collectionId, SavedRequestRequest savedRequestRequest,
                                                          UUID userId) {
        RequestCollection collection = getCollectionByIdAndUserId(collectionId, userId);

        SavedRequest request = savedRequestRepository.save(new SavedRequest(
                collection,
                savedRequestRequest.name(),
                savedRequestRequest.method(),
                savedRequestRequest.url(),
                savedRequestRequest.headers(),
                savedRequestRequest.body()
        ));

        return new SavedRequestResponse(
                request.getId(),
                request.getCollection().getId(),
                request.getName(),
                request.getMethod(),
                request.getUrl(),
                request.getHeaders(),
                request.getBody()
        );
    }

    private RequestCollection getCollectionByIdAndUserId(UUID collectionId, UUID userId) {
        return requestCollectionRepository.findByIdAndUserId(collectionId, userId)
                .orElseThrow(() -> new RequestExecutionException(HttpStatus.NOT_FOUND, "Collection not found"));
    }
}
