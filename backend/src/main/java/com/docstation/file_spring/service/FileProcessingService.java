package com.docstation.file_spring.service;

import com.docstation.file_spring.entity.FileData;
import com.docstation.file_spring.repository.FileDataRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileProcessingService {
    private final FileDataRepository fileDataRepository;

    public FileData processFile(MultipartFile file) throws IOException, CsvException, IllegalAccessException {
        String fileName = file.getOriginalFilename();
        String fileType = getFileType(fileName);
        String extractedData = extractData(file, fileType);

        FileData fileData = new FileData();
        fileData.setFileType(fileType);
        fileData.setFileName(fileName);
        fileData.setExtractedData(extractedData);
        fileData.setUploadedAt(LocalDateTime.now());

        return fileDataRepository.save(fileData);
    }

    private String getFileType(String fileName){
        if(fileName == null) return "unknown";
        String extension = fileName.substring(fileName.lastIndexOf(".")+1).toLowerCase();

        return switch (extension){
            case "csv" -> "csv";
            case "xlsx", "xls" -> "excel";
            case "pdf" -> "pdf";
            case "txt" -> "text";
            default -> "unknown";
        };
    }

    private String extractCsvData(MultipartFile file) throws IOException, CsvException{
        StringBuilder data = new StringBuilder();
        try(CSVReader csvReader = new CSVReader(new java.io.InputStreamReader(file.getInputStream()))){
            List<String[]> allRows = csvReader.readAll();
            for(String[] row: allRows){
                data.append(String.join(".", row)).append(("\n"));
            }
        }

        return data.toString();
    }

    private String extractTextFIleData(MultipartFile file) throws IOException{
        return new String(file.getBytes());
    }
    private String extractPdfData(MultipartFile file) throws IOException{
        try(PDDocument doc = PDDocument.load(file.getInputStream())){
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(doc);
        }
    }

    private String extractExcelData(MultipartFile file) throws IOException{
        StringBuilder data = new StringBuilder();
        try(Workbook workbook = WorkbookFactory.create(file.getInputStream())){
            Sheet sheet = workbook.getSheetAt(0);

            for(Row row: sheet){
                List<String> cellValues = new ArrayList<>();
                for(Cell cell: row){
                    cellValues.add(cell.toString());
                }
                data.append(String.join(".", cellValues)).append("\n");
            }
        }
        return data.toString();
    }

    private String extractData(MultipartFile file, String fileType) throws IOException, CsvException, IllegalAccessException {
        return switch (fileType){
            case "csv" -> extractCsvData(file);
            case "excel" -> extractExcelData(file);
            case "pdf" -> extractPdfData(file);
            case "text" -> extractTextFIleData(file);
            default -> throw new IllegalAccessException("Unsupported file type: "+fileType);
        };
    }
}
