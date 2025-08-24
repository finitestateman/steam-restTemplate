package com.example.demo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.example.demo.mapper.CsvRowMapper;
import com.example.demo.model.YourEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.scheduling.annotation.Async;

@Service
@RequiredArgsConstructor
public class CsvImportService {

    private final RestTemplate restTemplate;
    private final CsvRowMapper csvRowMapper;

private static final int MAX_CONCURRENCY = 3;
private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(MAX_CONCURRENCY);

@Async
public CompletableFuture<Void> importCsvStreamAndSaveToDb() {
    int sheetCount = 10;
    List<CompletableFuture<Void>> futures = new ArrayList<>();

    for (int i = 1; i <= sheetCount; i++) {
        final int sheetNo = i;
        futures.add(CompletableFuture.runAsync(() -> fetchAndInsertSheet(sheetNo), EXECUTOR));
    }

    return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
            .thenRun(() -> System.out.println("✅ 모든 시트 데이터 처리가 완료되었습니다."))
            .thenApply(v -> null);
}

    private void fetchAndInsertSheet(int sheetNo) {
        String url = String.format("http://localhost:5169/xlsx/stream?xlsxPath=/tmp/xl/MultiSheets.xlsx&csvPath=/tmp/xl/5000.csv&sheet=Sheet%d", sheetNo);
        org.springframework.web.client.ResponseExtractor<Void> extractor = response -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.getBody()))) {
                reader.readLine(); // Skip header
                String line;
                int count = 0;
                long totalBytes = 0;
                while ((line = reader.readLine()) != null) {
                    try {
                        totalBytes += line.getBytes().length;
                        YourEntity entity = parseLineToEntity(line, sheetNo);
                        csvRowMapper.insert(entity);
                        count++;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                System.out.println("Sheet " + sheetNo + ": Finished reading " + count + " lines.");
                if (count > 0) {
                    double avgBytes = (double) totalBytes / count;
                    System.out.printf("Sheet %d: Total bytes = %d, Average bytes per line = %.2f%n", sheetNo, totalBytes, avgBytes);
                }
            }
            return null;
        };
        restTemplate.execute(url, HttpMethod.GET, null, extractor);
    }

    private YourEntity parseLineToEntity(String line, int sheetNo) {
        String[] parts = line.split(",");
        return YourEntity.builder()
                .no((parts[0] == null || parts[0].isEmpty()) ? null : (int) Double.parseDouble(parts[0]))
                .firstName(parts[1])
                .lastName(parts[2])
                .gender(parts[3])
                .country(parts[4])
                .age((int) Double.parseDouble(parts[5]))
                .date(LocalDate.parse(parts[6], DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .id((int) Double.parseDouble(parts[7]))
                .sheetNo(sheetNo)
                .build();
    }
}