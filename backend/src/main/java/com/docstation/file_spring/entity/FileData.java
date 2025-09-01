package com.docstation.file_spring.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class FileData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String fileName;
    private String fileType;

    @Column(columnDefinition = "TEXT")
    private String extractedData;

    private LocalDateTime uploadedAt;
}
