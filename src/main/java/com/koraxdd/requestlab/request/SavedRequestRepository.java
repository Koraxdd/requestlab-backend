package com.koraxdd.requestlab.request;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SavedRequestRepository extends JpaRepository<SavedRequest, UUID> {
    List<SavedRequest> findByCollectionId(UUID collectionId);

    Optional<SavedRequest> findByIdAndCollectionUserId(UUID id, UUID userId);
}
