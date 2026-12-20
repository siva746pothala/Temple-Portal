package com.temple.web.service;

import com.temple.web.dto.*;
import com.temple.web.entity.*;
import com.temple.web.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

@Service
public class TempleBookingService {

    private final TempleOfferingRepository offeringRepo;
    private final RoomTypeRepository roomTypeRepo;
    private final RoomBookingRepository roomBookingRepo;
    private final ReceiptRepository receiptRepo;
    private final SecureRandom secureRandom = new SecureRandom();

    public TempleBookingService(
            TempleOfferingRepository offeringRepo,
            RoomTypeRepository roomTypeRepo,
            RoomBookingRepository roomBookingRepo,
            ReceiptRepository receiptRepo) {
        this.offeringRepo = offeringRepo;
        this.roomTypeRepo = roomTypeRepo;
        this.roomBookingRepo = roomBookingRepo;
        this.receiptRepo = receiptRepo;
    }

    // 1. Devotee submits Seva/Homa request -> PENDING until admin verifies amount at temple counter
    @Transactional
    public Receipt requestOffering(OfferingBookingDto dto) {
        TempleOffering offering = offeringRepo.findById(dto.offeringId())
                .filter(TempleOffering::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Selected Seva/Homa is unavailable"));

        return buildAndSaveReceipt(
                offering.getOfferingType(),
                offering.getName(),
                dto.devoteeName().trim(),
                dto.gotra() != null ? dto.gotra().trim() : "",
                dto.devoteePhone().trim(),
                dto.scheduledDate(),
                Math.max(offering.getAmountInr(), 1),
                "PENDING_COUNTER",
                null,
                "PENDING"
        );
    }

    // 2. Devotee submits Donation pledge -> PENDING until admin verifies amount at temple counter
    @Transactional
    public Receipt requestDonation(DonationDto dto) {
        return buildAndSaveReceipt(
                "DONATION",
                "e-Hundi: " + dto.purpose().trim(),
                dto.devoteeName().trim(),
                dto.gotra() != null ? dto.gotra().trim() : "",
                dto.devoteePhone().trim(),
                LocalDate.now(),
                dto.amountInr(),
                "PENDING_COUNTER",
                null,
                "PENDING"
        );
    }

    // 3. Devotee submits Room reservation request with pessimistic row lock
    @Transactional
    public Receipt requestRoom(RoomBookingDto dto) {
        if (!dto.checkOutDate().isAfter(dto.checkInDate())) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }
        RoomType room = roomTypeRepo.findActiveByIdForUpdate(dto.roomTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Room category unavailable"));

        int alreadyBooked = roomBookingRepo.countBookedRoomsForRange(
                room.getId(), dto.checkInDate(), dto.checkOutDate());
        if (alreadyBooked + dto.numRooms() > room.getTotalRooms()) {
            throw new IllegalArgumentException("Selected dates are fully booked for this room category.");
        }

        long days = ChronoUnit.DAYS.between(dto.checkInDate(), dto.checkOutDate());
        int totalAmount = Math.toIntExact(days * room.getTariffPerDayInr() * dto.numRooms());

        Receipt receipt = buildAndSaveReceipt(
                "ROOM",
                room.getRoomName() + " (" + dto.numRooms() + " Room x " + days + " Night)",
                dto.devoteeName().trim(),
                "",
                dto.devoteePhone().trim(),
                dto.checkInDate(),
                Math.max(totalAmount, 1),
                "PENDING_COUNTER",
                null,
                "PENDING"
        );

        RoomBooking booking = new RoomBooking();
        booking.setRoomType(room);
        booking.setDevoteeName(dto.devoteeName().trim());
        booking.setDevoteePhone(dto.devoteePhone().trim());
        booking.setCheckInDate(dto.checkInDate());
        booking.setCheckOutDate(dto.checkOutDate());
        booking.setNumRooms(dto.numRooms());
        booking.setTotalAmountInr(totalAmount);
        booking.setReceipt(receipt);
        roomBookingRepo.save(booking);

        return receipt;
    }

    // 4A. Admin enters received amount manually to confirm a devotee's pending request
    @Transactional
    public Receipt confirmPendingReceiptByAdmin(Long receiptId, int receivedAmountInr, String paymentMode, String paymentRef) {
        if (receivedAmountInr <= 0) {
            throw new IllegalArgumentException("Received amount must be greater than zero");
        }
        Receipt r = receiptRepo.findById(receiptId)
                .orElseThrow(() -> new IllegalArgumentException("Receipt not found"));
        r.setAmountInr(receivedAmountInr);
        r.setPaymentMode(paymentMode);
        r.setPaymentRef((paymentRef != null && !paymentRef.isBlank()) ? paymentRef.trim() : "COUNTER-" + randomHex(3).toUpperCase());
        r.setPaymentStatus("PAID");
        return receiptRepo.save(r);
    }

    // 4B. Admin creates a direct walk-in counter receipt manually
    @Transactional
    public Receipt createDirectAdminReceipt(AdminManualReceiptDto dto) {
        return buildAndSaveReceipt(
                dto.category(),
                dto.referenceItemName().trim(),
                dto.devoteeName().trim(),
                dto.gotra() != null ? dto.gotra().trim() : "",
                dto.devoteePhone().trim(),
                dto.scheduledDate() != null ? dto.scheduledDate() : LocalDate.now(),
                dto.amountInr(),
                dto.paymentMode(),
                (dto.paymentRef() != null && !dto.paymentRef().isBlank()) ? dto.paymentRef().trim() : "COUNTER-" + randomHex(3).toUpperCase(),
                "PAID"
        );
    }

    public List<DayAvailabilityDto> getMonthlyCalendar(YearMonth ym) {
        List<RoomType> activeRooms = roomTypeRepo.findByIsActiveTrueOrderByIdAsc();
        int totalInventory = activeRooms.stream().mapToInt(RoomType::getTotalRooms).sum();
        List<DayAvailabilityDto> days = new ArrayList<>();

        for (int day = 1; day <= ym.lengthOfMonth(); day++) {
            LocalDate date = ym.atDay(day);
            int bookedTotal = 0;
            for (RoomType r : activeRooms) {
                bookedTotal += roomBookingRepo.countBookedRoomsForRange(r.getId(), date, date.plusDays(1));
            }
            String status = "AVAILABLE";
            if (totalInventory > 0 && bookedTotal >= totalInventory) {
                status = "FULL";
            } else if (bookedTotal > 0) {
                status = "LIMITED";
            }
            days.add(new DayAvailabilityDto(date, day, bookedTotal, totalInventory, status));
        }
        return days;
    }

    private Receipt buildAndSaveReceipt(String category, String itemName, String name, String gotra,
                                        String phone, LocalDate date, int amountInr,
                                        String paymentMode, String paymentRef, String status) {
        Receipt r = new Receipt();
        r.setReceiptNumber("SVT-" + LocalDate.now().getYear() + "-" + randomHex(4).toUpperCase());
        r.setAccessToken(randomHex(24));
        r.setCategory(category);
        r.setReferenceItemName(itemName);
        r.setDevoteeName(name);
        r.setGotra(gotra);
        r.setDevoteePhone(phone);
        r.setScheduledDate(date);
        r.setAmountInr(amountInr);
        r.setPaymentMode(paymentMode);
        r.setPaymentRef(paymentRef);
        r.setPaymentStatus(status);
        return receiptRepo.save(r);
    }

    private String randomHex(int byteLen) {
        byte[] bytes = new byte[byteLen];
        secureRandom.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
