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

@Service
@RequiredArgsConstructor
public class CsvImportService {

    private final RestTemplate restTemplate;
    private final CsvRowMapper csvRowMapper;

    @Transactional
    public void importCsvStreamAndSaveToDb() {
        String url = "http://localhost:5169/xlsx/stream?xlsxPath=/tmp/xl/5000.xlsx&csvPath=/tmp/xl/5000.csv&sheet=Sheet1";

        ResponseExtractor<Void> extractor = response -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.getBody()))) {
                reader.readLine(); // Skip header
                String line;
                while ((line = reader.readLine()) != null) {
                    YourEntity entity = parseLineToEntity(line);
                    csvRowMapper.insert(entity);  // MyBatis 매퍼 사용
                }
            }
            return null;
        };

        restTemplate.execute(url, HttpMethod.GET, null, extractor);
    }

    private YourEntity parseLineToEntity(String line) {
        String[] parts = line.split(",");
        return YourEntity.builder()
                .no((parts[0] == null || parts[0].isEmpty()) ? null : Integer.valueOf(parts[0]))
                .firstName(parts[1])
                .lastName(parts[2])
                .gender(parts[3])
                .country(parts[4])
                .age(Integer.valueOf(parts[5]))
                .date(LocalDate.parse(parts[6], DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .id(Integer.valueOf(parts[7]))
                .build();
    }
}