package com.example.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CsvController {

    private final CsvImportService csvImportService;

    @GetMapping("/import-csv")
    public String importCsv() {
        csvImportService.importCsvStreamAndSaveToDb();
        return "CSV import started.";
    }
}