package com.medicus.backend.dto;

import lombok.AllArgsConstructor;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.*;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
//@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PatientPublicProfileDTO {

    private Integer patientId;
    private String name;
    private String phoneNumber;
    private Integer age;
    private String gender;
    private String bloodGroup;
    private String address;
    
	public PatientPublicProfileDTO(Integer patientId, String name, String phoneNumber, Integer age, String gender,
			String bloodGroup, String address) {
		this.patientId = patientId;
		this.name = name;
		this.phoneNumber = phoneNumber;
		this.age = age;
		this.gender = gender;
		this.bloodGroup = bloodGroup;
		this.address = address;
	}
    
    
}
