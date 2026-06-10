package com.wildchain.dto;

import com.wildchain.enums.CaseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CaseInfoDTO {

    private Long id;

    @NotBlank(message = "案件编号不能为空")
    private String caseNumber;

    @NotBlank(message = "案件名称不能为空")
    private String caseName;

    private String caseDescription;

    @NotNull(message = "立案日期不能为空")
    private LocalDate filingDate;

    private LocalDate closingDate;

    @NotNull(message = "案件状态不能为空")
    private CaseStatus status;

    private String handlingUnit;

    private String caseHandler;

    private List<CaseSpeciesDTO> speciesList;

    private List<PersonDTO> persons;

    private List<ChainNodeDTO> chainNodes;

    private EcologicalCompensationDTO ecologicalCompensation;

    private List<ConfiscatedItemDTO> confiscatedItems;

    private LocalDate createdAt;

    private LocalDate updatedAt;
}
