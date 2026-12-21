package com.koraxdd.requestlab.request;

import com.koraxdd.requestlab.common.exception.RequestExecutionException;
import com.koraxdd.requestlab.request.dto.SavedRequestResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SavedRequestService {
    private final SavedRequestRepository savedRequestRepository;

    public SavedRequestService(SavedRequestRepository savedRequestRepository) {
        this.savedRequestRepository = savedRequestRepository;
    }

    public SavedRequestResponse getSavedRequest(UUID id, UUID userId) {
        SavedRequest request = savedRequestRepository.findByIdAndCollectionUserId(id, userId)
                .orElseThrow(() -> new RequestExecutionException(
                        HttpStatus.NOT_FOUND, "Request not found"));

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
}
