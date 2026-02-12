package org.ego.smartlibrarysystem.model;

import jakarta.persistence.*;
        import lombok.Data;

@Data
@Entity
public class SystemSettings {
    @Id private Long id = 1L; // 单例
    private Double dailyFine;
    private Integer maxBorrowLimit;
    private String libraryAnnouncement;
    private Boolean maintenanceMode;
}