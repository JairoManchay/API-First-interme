package com.jairo.course.apifirst.domain.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class OpenLibraryAuthorDto {

    private String name;
    private String bio;
    private LocalDate birthDate;
    private LocalDate deathDate;



    public static Integer extractYear(LocalDate birthDate) {
        if (birthDate != null) {
            return birthDate.getYear();
        }
        return null;
    }
}
