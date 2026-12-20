package com.temple.web.repository;
import com.temple.web.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    Optional<Receipt> findByReceiptNumberAndAccessToken(String receiptNumber, String accessToken);
    List<Receipt> findTop30ByOrderByCreatedAtDesc();
}
