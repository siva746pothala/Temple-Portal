package com.temple.web.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "receipts")
public class Receipt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "receipt_number", nullable = false, unique = true, length = 32)
    private String receiptNumber;

    @Column(name = "access_token", nullable = false, unique = true, length = 64)
    private String accessToken;

    @Column(nullable = false, length = 20)
    private String category;

    @Column(name = "reference_item_name", nullable = false, length = 150)
    private String referenceItemName;

    @Column(name = "devotee_name", nullable = false, length = 120)
    private String devoteeName;

    @Column(length = 80)
    private String gotra;

    @Column(name = "devotee_phone", nullable = false, length = 20)
    private String devoteePhone;

    @Column(name = "scheduled_date")
    private LocalDate scheduledDate;

    @Column(name = "amount_inr", nullable = false)
    private int amountInr;

    @Column(name = "payment_mode", nullable = false, length = 30)
    private String paymentMode = "COUNTER_CASH";

    @Column(name = "payment_ref", length = 100)
    private String paymentRef;

    @Column(name = "payment_status", nullable = false, length = 20)
    private String paymentStatus = "PENDING";

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_fields", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> customFields = new HashMap<>();

    public Long getId() { return id; }
    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getReferenceItemName() { return referenceItemName; }
    public void setReferenceItemName(String referenceItemName) { this.referenceItemName = referenceItemName; }
    public String getDevoteeName() { return devoteeName; }
    public void setDevoteeName(String devoteeName) { this.devoteeName = devoteeName; }
    public String getGotra() { return gotra; }
    public void setGotra(String gotra) { this.gotra = gotra; }
    public String getDevoteePhone() { return devoteePhone; }
    public void setDevoteePhone(String devoteePhone) { this.devoteePhone = devoteePhone; }
    public LocalDate getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDate scheduledDate) { this.scheduledDate = scheduledDate; }
    public int getAmountInr() { return amountInr; }
    public void setAmountInr(int amountInr) { this.amountInr = amountInr; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getPaymentRef() { return paymentRef; }
    public void setPaymentRef(String paymentRef) { this.paymentRef = paymentRef; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public Map<String, Object> getCustomFields() { return customFields; }
    public void setCustomFields(Map<String, Object> customFields) {
        this.customFields = (customFields != null) ? customFields : new HashMap<>();
    }
}
