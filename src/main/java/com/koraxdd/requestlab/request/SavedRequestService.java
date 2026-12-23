package com.koraxdd.requestlab.request;

import com.koraxdd.requestlab.common.exception.RequestExecutionException;
import com.koraxdd.requestlab.request.dto.SavedRequestRequest;
import com.koraxdd.requestlab.request.dto.SavedRequestResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SavedRequestService {
    private final SavedRequestRepository savedRequestRepository;

    public SavedRequestService(SavedRequestRepository savedRequestRepository) {
        this.savedRequestRepository = savedRequestRepository;
    }

    public SavedRequestResponse getSavedRequest(UUID id, UUID userId) {
        SavedRequest request = getSavedRequestByIdAndUserId(id, userId);

        return mapToResponse(request);
    }

    @Transactional
    public SavedRequestResponse updateSavedRequest(UUID id, SavedRequestRequest savedRequestRequest, UUID userId) {
        SavedRequest request = getSavedRequestByIdAndUserId(id, userId);

        request.setName(savedRequestRequest.name());
        request.setMethod(savedRequestRequest.method());
        request.setUrl(savedRequestRequest.url());
        request.setHeaders(savedRequestRequest.headers());
        request.setBody(savedRequestRequest.body());

        return mapToResponse(request);
    }

    @Transactional
    public void deleteSavedRequest(UUID id, UUID userId) {
        SavedRequest request = getSavedRequestByIdAndUserId(id, userId);
        savedRequestRepository.delete(request);
    }

    private SavedRequest getSavedRequestByIdAndUserId(UUID id, UUID userId) {
        return savedRequestRepository.findByIdAndCollectionUserId(id, userId)
                .orElseThrow(() -> new RequestExecutionException(
                        HttpStatus.NOT_FOUND, "Request not found"));
    }

    private SavedRequestResponse mapToResponse(SavedRequest request) {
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
