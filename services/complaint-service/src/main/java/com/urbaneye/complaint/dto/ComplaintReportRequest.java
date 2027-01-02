package com.urbaneye.complaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ComplaintReportRequest {

    @NotBlank(message = "Report reason is required")
    @Size(max = 500)
    private String reason;
}