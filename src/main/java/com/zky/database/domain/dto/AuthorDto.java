package com.zky.database.domain.dto;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthorDto {
    
    private Long id;
    private String name;
    private Integer age;
}
