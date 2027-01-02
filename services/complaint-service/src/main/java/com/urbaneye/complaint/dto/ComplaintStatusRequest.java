package com.urbaneye.complaint.dto;

import org.springframework.web.multipart.MultipartFile;

import com.urbaneye.complaint.enums.ComplaintStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ComplaintStatusRequest {

    @NotNull(message = "Status is required")
    private ComplaintStatus status;

    @Size(max = 500)
    private String reason;

    @Size(max = 1000)
    private String resolutionDescription;

    private MultipartFile resolutionImage;
}