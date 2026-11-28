package com.ecomatrix.service;
import com.ecomatrix.entity.PlatformSettings;
import com.ecomatrix.repository.PlatformSettingsRepository;
import org.springframework.stereotype.Service;

@Service
public class PlatformSettingsService {
    private final PlatformSettingsRepository repository;
    public PlatformSettingsService(PlatformSettingsRepository repository) { this.repository = repository; }
    public PlatformSettings get() { return repository.findById(1L).orElseGet(() -> repository.save(new PlatformSettings())); }
    public PlatformSettings save(PlatformSettings settings) { settings.setId(1L); return repository.save(settings); }
}
