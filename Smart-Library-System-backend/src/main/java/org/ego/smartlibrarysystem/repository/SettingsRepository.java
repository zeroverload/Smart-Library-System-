package org.ego.smartlibrarysystem.repository;

import org.ego.smartlibrarysystem.model.SystemSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettingsRepository extends JpaRepository<SystemSettings, Long> {
}
