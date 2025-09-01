package com.docstation.file_spring.controller;

import com.docstation.file_spring.entity.FileData;
import com.docstation.file_spring.service.FileProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/files")
@CrossOrigin("*")
public class FileUploadController {
    private final FileProcessingService fileProcessingService;

    @PostMapping("/upload")
    public ResponseEntity<List<FileData>> uploadMultipleFile(@RequestParam("files")MultipartFile[] files){
        List<FileData> processedFiles = new ArrayList<>();
        for(MultipartFile file: files){
            try{
                FileData filedata = fileProcessingService.processFile(file);
                processedFiles.add(filedata);
            }catch (Exception e){
                System.out.println("Error processing file: " + file.getOriginalFilename() + " - " + e.getMessage());
            }
        }
        return ResponseEntity.ok(processedFiles);
    }
}
