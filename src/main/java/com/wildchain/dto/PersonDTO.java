package com.wildchain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;

@Data
public class PersonDTO {

    private Long id;

    private Long caseId;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "身份证号不能为空")
    private String idNumber;

    private String gender;

    private LocalDate birthDate;

    private String address;

    private String phone;

    private String criminalRecord;

    private String remark;
}
