package com.wildchain.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "person")
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private CaseInfo caseInfo;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String idNumber;

    private String gender;

    private LocalDate birthDate;

    private String address;

    private String phone;

    @Column(length = 500)
    private String criminalRecord;

    @Column(length = 1000)
    private String remark;
}
