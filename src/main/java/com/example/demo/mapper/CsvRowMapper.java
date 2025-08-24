package com.example.demo.mapper;

import com.example.demo.model.YourEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CsvRowMapper {
    void insert(YourEntity entity);
}
