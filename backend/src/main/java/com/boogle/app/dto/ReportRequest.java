package com.boogle.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ReportRequest {
    @NotBlank(message = "신고 사유를 골라 주세요.")
    @Pattern(regexp = "SPAM|ABUSE|OBSCENE|PRIVACY|ETC", message = "신고 사유를 다시 골라 주세요.")
    private String reason;

    @Size(max = 300, message = "자세한 내용은 300자 이하로 적어 주세요.")
    private String detail;
}
