package com.temple.web.repository;
import com.temple.web.entity.TempleOffering;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TempleOfferingRepository extends JpaRepository<TempleOffering, Long> {
    List<TempleOffering> findByOfferingTypeAndIsActiveTrueOrderByIdAsc(String offeringType);
}
