package com.korit.perfume.dto.preference;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddPreferenceReqDto {
    private Integer userId;
    private String gender;
    private Integer age;
    private String favoriteNotes;
    private String usePurpose;
    private Integer expectedPrice; 
}
