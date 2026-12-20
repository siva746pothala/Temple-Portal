package com.temple.web.controller;

import com.temple.web.dto.*;
import com.temple.web.entity.Receipt;
import com.temple.web.repository.*;
import com.temple.web.service.LocalMediaStorageService;
import com.temple.web.service.ReceiptPdfService;
import com.temple.web.service.TempleBookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import java.nio.file.Paths;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.Map;

@Controller
public class PublicPortalController {

    private final DarshanTimingRepository timingRepo;
    private final TempleOfferingRepository offeringRepo;
    private final RoomTypeRepository roomRepo;
    private final GalleryPhotoRepository galleryRepo;
    private final ReceiptRepository receiptRepo;
    private final TempleBookingService bookingService;
    private final ReceiptPdfService pdfService;
    private final LocalMediaStorageService mediaService;
    private final String uploadDir;

    public PublicPortalController(
            DarshanTimingRepository timingRepo,
            TempleOfferingRepository offeringRepo,
            RoomTypeRepository roomRepo,
            GalleryPhotoRepository galleryRepo,
            ReceiptRepository receiptRepo,
            TempleBookingService bookingService,
            ReceiptPdfService pdfService,
            LocalMediaStorageService mediaService,
            @Value("${app.upload.dir:./temple-uploads}") String uploadDir) {
        this.timingRepo = timingRepo;
        this.offeringRepo = offeringRepo;
        this.roomRepo = roomRepo;
        this.galleryRepo = galleryRepo;
        this.receiptRepo = receiptRepo;
        this.bookingService = bookingService;
        this.pdfService = pdfService;
        this.mediaService = mediaService;
        this.uploadDir = uploadDir;
    }

    private String viewOrFragment(String viewName, String partial) {
        return "true".equalsIgnoreCase(partial) ? viewName + " :: content" : viewName;
    }

    @GetMapping("/")
    public String home(@RequestHeader(value = "X-Partial", required = false) String partial, Model model) {
        model.addAttribute("activeTab", "home");
        model.addAttribute("timings", timingRepo.findAllByOrderByDisplayOrderAsc());
        model.addAttribute("sevas", offeringRepo.findByOfferingTypeAndIsActiveTrueOrderByIdAsc("SEVA"));
        model.addAttribute("homas", offeringRepo.findByOfferingTypeAndIsActiveTrueOrderByIdAsc("HOMA"));
        model.addAttribute("poojas", offeringRepo.findByOfferingTypeAndIsActiveTrueOrderByIdAsc("POOJA"));
        model.addAttribute("heroImages", mediaService.listFilenames("hero"));
        return viewOrFragment("pages/home", partial);
    }

    @GetMapping("/timings")
    public String timings(@RequestHeader(value = "X-Partial", required = false) String partial, Model model) {
        model.addAttribute("activeTab", "timings");
        model.addAttribute("timings", timingRepo.findAllByOrderByDisplayOrderAsc());
        return viewOrFragment("pages/timings", partial);
    }

    @GetMapping("/sevas")
    public String sevas(@RequestHeader(value = "X-Partial", required = false) String partial, Model model) {
        model.addAttribute("activeTab", "sevas");
        model.addAttribute("pageTitle", "Sevas & Daily Poojas");
        java.util.List<com.temple.web.entity.TempleOffering> list = new java.util.ArrayList<>();
        list.addAll(offeringRepo.findByOfferingTypeAndIsActiveTrueOrderByIdAsc("SEVA"));
        list.addAll(offeringRepo.findByOfferingTypeAndIsActiveTrueOrderByIdAsc("POOJA"));
        model.addAttribute("offerings", list);
        return viewOrFragment("pages/offerings", partial);
    }

    @GetMapping("/homas")
    public String homas(@RequestHeader(value = "X-Partial", required = false) String partial, Model model) {
        model.addAttribute("activeTab", "homas");
        model.addAttribute("pageTitle", "Sacred Homas & Havans");
        model.addAttribute("offerings", offeringRepo.findByOfferingTypeAndIsActiveTrueOrderByIdAsc("HOMA"));
        return viewOrFragment("pages/offerings", partial);
    }

    @PostMapping("/offerings/book")
    public String submitOfferingBooking(@Valid @ModelAttribute OfferingBookingDto dto, BindingResult result) {
        if (result.hasErrors()) {
            return "redirect:/sevas?error=invalid_input";
        }
        Receipt receipt = bookingService.requestOffering(dto);
        return "redirect:/receipts/view/" + receipt.getReceiptNumber() + "?token=" + receipt.getAccessToken();
    }

    @GetMapping("/rooms")
    public String rooms(
            @RequestHeader(value = "X-Partial", required = false) String partial,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model) {
        YearMonth ym = (year != null && month != null && month >= 1 && month <= 12)
                ? YearMonth.of(year, month)
                : YearMonth.now();
        model.addAttribute("activeTab", "rooms");
        model.addAttribute("rooms", roomRepo.findByIsActiveTrueOrderByIdAsc());
        model.addAttribute("currentMonth", ym);
        model.addAttribute("prevMonth", ym.minusMonths(1));
        model.addAttribute("nextMonth", ym.plusMonths(1));
        model.addAttribute("calendarDays", bookingService.getMonthlyCalendar(ym));
        return viewOrFragment("pages/rooms", partial);
    }

    @PostMapping("/rooms/book")
    public String submitRoomBooking(@Valid @ModelAttribute RoomBookingDto dto, BindingResult result) {
        if (result.hasErrors()) {
            return "redirect:/rooms?error=invalid_input";
        }
        Receipt receipt = bookingService.requestRoom(dto);
        return "redirect:/receipts/view/" + receipt.getReceiptNumber() + "?token=" + receipt.getAccessToken();
    }

    @GetMapping("/donations")
    public String donations(@RequestHeader(value = "X-Partial", required = false) String partial, Model model) {
        model.addAttribute("activeTab", "donations");
        return viewOrFragment("pages/donations", partial);
    }

    @PostMapping("/donations/submit")
    public String submitDonation(@Valid @ModelAttribute DonationDto dto, BindingResult result) {
        if (result.hasErrors()) {
            return "redirect:/donations?error=invalid_input";
        }
        Receipt receipt = bookingService.requestDonation(dto);
        return "redirect:/receipts/view/" + receipt.getReceiptNumber() + "?token=" + receipt.getAccessToken();
    }

    @GetMapping("/gallery")
    public String gallery(@RequestHeader(value = "X-Partial", required = false) String partial, Model model) {
        model.addAttribute("activeTab", "gallery");
        model.addAttribute("photos", galleryRepo.findAllByOrderByUploadedAtDesc());
        return viewOrFragment("pages/gallery", partial);
    }

    @GetMapping("/receipts/view/{receiptNo}")
    public String viewReceipt(@PathVariable String receiptNo, @RequestParam String token, Model model) {
        Receipt receipt = receiptRepo.findByReceiptNumberAndAccessToken(receiptNo, token)
                .orElseThrow(() -> new IllegalArgumentException("Receipt not found or invalid access token"));
        model.addAttribute("receipt", receipt);
        return "pages/receipt-view";
    }

    @GetMapping("/receipts/download/{receiptNo}")
    public ResponseEntity<byte[]> downloadReceiptPdf(
            @PathVariable String receiptNo,
            @RequestParam String token,
            @ModelAttribute("site") Map<String, String> site) {

        Receipt receipt = receiptRepo.findByReceiptNumberAndAccessToken(receiptNo, token)
                .orElseThrow(() -> new IllegalArgumentException("Receipt not found or invalid access token"));

        if (!"PAID".equalsIgnoreCase(receipt.getPaymentStatus())) {
            throw new IllegalArgumentException("Receipt PDF is available after temple counter payment verification.");
        }

        String logoFilename = site.getOrDefault("temple_logo_filename", "");
        String logoPath = (!logoFilename.isBlank())
                ? Paths.get(uploadDir, "logo", logoFilename).toAbsolutePath().normalize().toString()
                : null;

        byte[] pdfBytes = pdfService.generateReceiptPdf(
                receipt,
                site.getOrDefault("temple_name", "Sri Venkateswara Temple"),
                site.getOrDefault("temple_address", "Temple Road, Hyderabad"),
                logoPath
        );

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + receipt.getReceiptNumber() + ".pdf\"")
                .body(pdfBytes);
    }
}
