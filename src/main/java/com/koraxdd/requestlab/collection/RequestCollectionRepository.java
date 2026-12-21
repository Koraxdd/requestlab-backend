package com.koraxdd.requestlab.collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RequestCollectionRepository extends JpaRepository<RequestCollection, UUID> {
    List<RequestCollection> findAllByUserId(UUID userId);

    Optional<RequestCollection> findByIdAndUserId(UUID id, UUID userId);
}
