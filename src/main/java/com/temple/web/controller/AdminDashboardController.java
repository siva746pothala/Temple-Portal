package com.temple.web.controller;

import com.temple.web.dto.*;
import com.temple.web.entity.*;
import com.temple.web.repository.*;
import com.temple.web.service.LocalMediaStorageService;
import com.temple.web.service.TempleBookingService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.OffsetDateTime;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final DarshanTimingRepository timingRepo;
    private final TempleOfferingRepository offeringRepo;
    private final NotificationRepository notificationRepo;
    private final RoomTypeRepository roomRepo;
    private final GalleryPhotoRepository galleryRepo;
    private final TempleSettingRepository settingRepo;
    private final ReceiptRepository receiptRepo;
    private final FieldDefinitionRepository fieldDefRepo;
    private final LocalMediaStorageService mediaService;
    private final TempleBookingService bookingService;

    public AdminDashboardController(
            DarshanTimingRepository timingRepo,
            TempleOfferingRepository offeringRepo,
            NotificationRepository notificationRepo,
            RoomTypeRepository roomRepo,
            GalleryPhotoRepository galleryRepo,
            TempleSettingRepository settingRepo,
            ReceiptRepository receiptRepo,
            FieldDefinitionRepository fieldDefRepo,
            LocalMediaStorageService mediaService,
            TempleBookingService bookingService) {
        this.timingRepo = timingRepo;
        this.offeringRepo = offeringRepo;
        this.notificationRepo = notificationRepo;
        this.roomRepo = roomRepo;
        this.galleryRepo = galleryRepo;
        this.settingRepo = settingRepo;
        this.receiptRepo = receiptRepo;
        this.fieldDefRepo = fieldDefRepo;
        this.mediaService = mediaService;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("timings", timingRepo.findAllByOrderByDisplayOrderAsc());
        model.addAttribute("sevas", offeringRepo.findByOfferingTypeAndIsActiveTrueOrderByIdAsc("SEVA"));
        model.addAttribute("homas", offeringRepo.findByOfferingTypeAndIsActiveTrueOrderByIdAsc("HOMA"));
        model.addAttribute("poojas", offeringRepo.findByOfferingTypeAndIsActiveTrueOrderByIdAsc("POOJA"));
        model.addAttribute("notifications", notificationRepo.findByIsActiveTrueOrderByCreatedAtDesc());
        model.addAttribute("rooms", roomRepo.findByIsActiveTrueOrderByIdAsc());
        model.addAttribute("photos", galleryRepo.findAllByOrderByUploadedAtDesc());
        model.addAttribute("recentReceipts", receiptRepo.findTop30ByOrderByCreatedAtDesc().stream().limit(5).toList());
        model.addAttribute("customFields", fieldDefRepo.findAll());
        model.addAttribute("heroImages", mediaService.listFilenames("hero"));
        return "admin/dashboard";
    }

    // 1A. Admin manually enters received amount & mode to approve a devotee's pending request
    @PostMapping("/receipts/{id}/confirm")
    public String confirmPendingReceipt(
            @PathVariable Long id,
            @RequestParam("receivedAmountInr") int receivedAmountInr,
            @RequestParam("paymentMode") String paymentMode,
            @RequestParam(value = "paymentRef", required = false) String paymentRef) {
        String safeMode = paymentMode.matches("^(COUNTER_CASH|COUNTER_UPI|CHEQUE)$") ? paymentMode : "COUNTER_CASH";
        Receipt r = bookingService.confirmPendingReceiptByAdmin(id, receivedAmountInr, safeMode, paymentRef);
        return "redirect:/receipts/view/" + r.getReceiptNumber() + "?token=" + r.getAccessToken();
    }

    // 1B. Admin generates a walk-in counter receipt directly
    @PostMapping("/receipts/create-manual")
    public String createManualCounterReceipt(@Valid @ModelAttribute AdminManualReceiptDto dto) {
        Receipt r = bookingService.createDirectAdminReceipt(dto);
        return "redirect:/receipts/view/" + r.getReceiptNumber() + "?token=" + r.getAccessToken();
    }

    @PostMapping("/hero-background")
    public String updateHeroBackground(@RequestParam("heroFile") MultipartFile heroFile) throws IOException {
        if (mediaService.countFiles("hero") >= 8) {
            return "redirect:/admin/dashboard?error=hero_limit";
        }
        String filename = mediaService.storeImage(heroFile, "hero");
        TempleSetting setting = settingRepo.findById("hero_bg_filename").orElseGet(TempleSetting::new);
        setting.setSettingKey("hero_bg_filename");
        setting.setSettingValue(filename);
        setting.setUpdatedAt(OffsetDateTime.now());
        settingRepo.save(setting);
        return "redirect:/admin/dashboard?updated=hero";
    }

    @PostMapping("/hero-background/delete/{filename}")
    public String deleteHeroImage(@PathVariable String filename) {
        mediaService.deleteFile("hero", filename);
        java.util.List<String> remaining = mediaService.listFilenames("hero");
        if (remaining.isEmpty()) {
            settingRepo.deleteById("hero_bg_filename");
        } else {
            saveSetting("hero_bg_filename", remaining.get(0));
        }
        return "redirect:/admin/dashboard?deleted=hero";
    }

    @PostMapping("/hero-background/delete")
    public String deleteHeroBackground() {
        settingRepo.findById("hero_bg_filename").ifPresent(setting -> {
            mediaService.deleteFile("hero", setting.getSettingValue());
            settingRepo.delete(setting);
        });
        return "redirect:/admin/dashboard?deleted=hero";
    }

    @PostMapping("/logo")
    public String updateTempleLogo(@RequestParam("logoFile") MultipartFile logoFile) throws IOException {
        String oldFilename = settingRepo.findById("temple_logo_filename")
                .map(TempleSetting::getSettingValue)
                .orElse(null);
        String filename = mediaService.storeImage(logoFile, "logo");
        if (oldFilename != null && !oldFilename.equals(filename)) {
            mediaService.deleteFile("logo", oldFilename);
        }
        TempleSetting setting = settingRepo.findById("temple_logo_filename").orElseGet(TempleSetting::new);
        setting.setSettingKey("temple_logo_filename");
        setting.setSettingValue(filename);
        setting.setUpdatedAt(OffsetDateTime.now());
        settingRepo.save(setting);
        return "redirect:/admin/dashboard?updated=logo";
    }

    @PostMapping("/settings")
    public String updateTempleSettings(
            @RequestParam("templeName") String templeName,
            @RequestParam(value = "templeTagline", required = false) String templeTagline,
            @RequestParam(value = "templeAddress", required = false) String templeAddress,
            @RequestParam(value = "templePhone", required = false) String templePhone) {
        saveSetting("temple_name", templeName);
        saveSetting("temple_tagline", templeTagline);
        saveSetting("temple_address", templeAddress);
        saveSetting("temple_phone", templePhone);
        return "redirect:/admin/dashboard?updated=settings";
    }

    private void saveSetting(String key, String value) {
        if (value == null) return;
        TempleSetting setting = settingRepo.findById(key).orElseGet(TempleSetting::new);
        setting.setSettingKey(key);
        setting.setSettingValue(value.trim());
        setting.setUpdatedAt(OffsetDateTime.now());
        settingRepo.save(setting);
    }

    @PostMapping("/offerings/add")
    public String addOffering(
            @Valid @ModelAttribute AdminOfferingDto dto,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) throws IOException {
        TempleOffering o = new TempleOffering();
        o.setOfferingType(dto.offeringType());
        o.setName(dto.name().trim());
        o.setDescription(dto.description());
        o.setScheduleTime(dto.scheduleTime().trim());
        o.setAmountInr(dto.amountInr());
        if (imageFile != null && !imageFile.isEmpty()) {
            o.setImageFilename(mediaService.storeImage(imageFile, "offerings"));
        }
        offeringRepo.save(o);
        return "redirect:/admin/dashboard?updated=offering";
    }

    @PostMapping("/timings/add")
    public String addTiming(@Valid @ModelAttribute AdminTimingDto dto) {
        DarshanTiming t = new DarshanTiming();
        t.setTitle(dto.title().trim());
        t.setScheduleText(dto.scheduleText().trim());
        t.setStatusLabel(dto.statusLabel());
        t.setDisplayOrder(dto.displayOrder());
        timingRepo.save(t);
        return "redirect:/admin/dashboard?updated=timing";
    }

    @PostMapping("/notifications/add")
    public String addNotification(@Valid @ModelAttribute AdminNotificationDto dto) {
        NotificationItem n = new NotificationItem();
        n.setTitle(dto.title().trim());
        n.setMessage(dto.message().trim());
        n.setPriority(dto.priority());
        notificationRepo.save(n);
        return "redirect:/admin/dashboard?updated=notification";
    }

    @PostMapping("/rooms/add")
    public String addRoomType(
            @Valid @ModelAttribute AdminRoomTypeDto dto,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) throws IOException {
        RoomType r = new RoomType();
        r.setRoomName(dto.roomName().trim());
        r.setDescription(dto.description());
        r.setCapacity(dto.capacity());
        r.setTariffPerDayInr(dto.tariffPerDayInr());
        r.setTotalRooms(dto.totalRooms());
        if (imageFile != null && !imageFile.isEmpty()) {
            r.setImageFilename(mediaService.storeImage(imageFile, "rooms"));
        }
        roomRepo.save(r);
        return "redirect:/admin/dashboard?updated=room";
    }

    @PostMapping("/gallery/upload")
    public String uploadGalleryPhoto(
            @RequestParam("title") String title,
            @RequestParam("category") String category,
            @RequestParam("photoFile") MultipartFile photoFile) throws IOException {
        if (galleryRepo.count() >= 8) {
            return "redirect:/admin/dashboard?error=gallery_limit";
        }
        String safeTitle = (title == null || title.isBlank()) ? "Temple Photo" : title.trim().substring(0, Math.min(title.trim().length(), 120));
        String safeCat = category.matches("^(TEMPLE|UTSAVAM|HOMA|DEITY)$") ? category : "TEMPLE";
        String filename = mediaService.storeImage(photoFile, "gallery");

        GalleryPhoto photo = new GalleryPhoto();
        photo.setTitle(safeTitle);
        photo.setCategory(safeCat);
        photo.setImageFilename(filename);
        galleryRepo.save(photo);
        return "redirect:/admin/dashboard?updated=gallery";
    }

    @PostMapping("/fields/add")
    public String addCustomField(
            @RequestParam("entityType") String entityType,
            @RequestParam("fieldKey") String fieldKey,
            @RequestParam("label") String label,
            @RequestParam("dataType") String dataType,
            @RequestParam(value = "isRequired", defaultValue = "false") boolean isRequired,
            @RequestParam(value = "options", required = false) String options,
            @RequestParam(value = "sortOrder", defaultValue = "0") int sortOrder) {
        String safeEntity = entityType.matches("^(SEVA|HOMA|DONATION|ROOM|RECEIPT)$") ? entityType : "RECEIPT";
        String safeKey = fieldKey.trim().toLowerCase().replaceAll("[^a-z0-9_]", "_");
        String safeType = dataType.matches("^(TEXT|NUMBER|DATE|SELECT|BOOLEAN)$") ? dataType : "TEXT";

        if (safeKey.isEmpty()) {
            return "redirect:/admin/dashboard?error=invalid_field_key";
        }

        FieldDefinition fd = fieldDefRepo.findByEntityTypeAndFieldKey(safeEntity, safeKey)
                .orElseGet(FieldDefinition::new);
        fd.setEntityType(safeEntity);
        fd.setFieldKey(safeKey);
        fd.setLabel(label.trim().substring(0, Math.min(label.trim().length(), 120)));
        fd.setDataType(safeType);
        fd.setRequired(isRequired);
        fd.setOptions((options != null && !options.isBlank()) ? options.trim() : null);
        fd.setSortOrder(sortOrder);
        fd.setActive(true);
        fieldDefRepo.save(fd);
        return "redirect:/admin/dashboard?updated=custom_field";
    }

    @PostMapping("/fields/{id}/toggle")
    public String toggleCustomField(@PathVariable Long id) {
        fieldDefRepo.findById(id).ifPresent(fd -> {
            fd.setActive(!fd.isActive());
            fieldDefRepo.save(fd);
        });
        return "redirect:/admin/dashboard?updated=custom_field";
    }

    @PostMapping("/offerings/{id}/delete")
    public String deleteOffering(@PathVariable Long id) {
        offeringRepo.deleteById(id);
        return "redirect:/admin/dashboard?deleted=offering";
    }

    @PostMapping("/offerings/{id}/edit")
    public String editOffering(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("scheduleTime") String scheduleTime,
            @RequestParam("amountInr") int amountInr) {
        offeringRepo.findById(id).ifPresent(o -> {
            o.setName(name.trim());
            o.setScheduleTime(scheduleTime.trim());
            o.setAmountInr(Math.max(0, amountInr));
            offeringRepo.save(o);
        });
        return "redirect:/admin/dashboard?updated=offering";
    }

    @PostMapping("/timings/{id}/delete")
    public String deleteTiming(@PathVariable Long id) {
        timingRepo.deleteById(id);
        return "redirect:/admin/dashboard?deleted=timing";
    }

    @PostMapping("/timings/{id}/edit")
    public String editTiming(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam("scheduleText") String scheduleText,
            @RequestParam("statusLabel") String statusLabel) {
        timingRepo.findById(id).ifPresent(t -> {
            t.setTitle(title.trim());
            t.setScheduleText(scheduleText.trim());
            t.setStatusLabel(statusLabel);
            timingRepo.save(t);
        });
        return "redirect:/admin/dashboard?updated=timing";
    }

    @PostMapping("/notifications/{id}/delete")
    public String deleteNotification(@PathVariable Long id) {
        notificationRepo.deleteById(id);
        return "redirect:/admin/dashboard?deleted=notification";
    }

    @PostMapping("/rooms/{id}/delete")
    public String deleteRoom(@PathVariable Long id) {
        roomRepo.deleteById(id);
        return "redirect:/admin/dashboard?deleted=room";
    }

    @PostMapping("/gallery/{id}/delete")
    public String deleteGalleryPhoto(@PathVariable Long id) {
        galleryRepo.findById(id).ifPresent(photo -> {
            mediaService.deleteFile("gallery", photo.getImageFilename());
            galleryRepo.delete(photo);
        });
        return "redirect:/admin/dashboard?deleted=gallery";
    }
}
