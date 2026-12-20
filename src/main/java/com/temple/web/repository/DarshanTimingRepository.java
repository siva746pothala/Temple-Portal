package com.temple.web.repository;
import com.temple.web.entity.DarshanTiming;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DarshanTimingRepository extends JpaRepository<DarshanTiming, Long> {
    List<DarshanTiming> findAllByOrderByDisplayOrderAsc();
}
