package com.wildchain.dto;

import com.wildchain.enums.DisposalType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class SpeciesDisposalDTO {

    private Long id;

    private Long speciesId;

    @NotNull(message = "处置类型不能为空")
    private DisposalType disposalType;

    @NotNull(message = "处置数量不能为空")
    private Integer quantity;

    @NotNull(message = "处置日期不能为空")
    private LocalDate disposalDate;

    private String disposalLocation;

    private LocalDate releaseDate;

    private String handler;

    @NotBlank(message = "去向凭证不能为空")
    private String voucherNumber;

    private String deathReason;

    private String receivingUnit;

    private String remark;
}
