package com.temple.web.config;

import com.temple.web.entity.TempleSetting;
import com.temple.web.repository.NotificationRepository;
import com.temple.web.repository.TempleSettingRepository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalModelAdvice {

    private final TempleSettingRepository settingRepo;
    private final NotificationRepository notificationRepo;

    public GlobalModelAdvice(TempleSettingRepository settingRepo, NotificationRepository notificationRepo) {
        this.settingRepo = settingRepo;
        this.notificationRepo = notificationRepo;
    }

    @ModelAttribute
    public void populateCommonData(Model model) {
        Map<String, String> settings = settingRepo.findAll().stream()
                .collect(Collectors.toMap(TempleSetting::getSettingKey, TempleSetting::getSettingValue));
        model.addAttribute("site", settings);
        model.addAttribute("activeNotifications", notificationRepo.findByIsActiveTrueOrderByCreatedAtDesc());
    }
}
