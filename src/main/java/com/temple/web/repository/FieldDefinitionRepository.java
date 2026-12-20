package com.temple.web.repository;

import com.temple.web.entity.FieldDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FieldDefinitionRepository extends JpaRepository<FieldDefinition, Long> {
    List<FieldDefinition> findByEntityTypeAndIsActiveTrueOrderBySortOrderAscIdAsc(String entityType);
    Optional<FieldDefinition> findByEntityTypeAndFieldKey(String entityType, String fieldKey);
}
