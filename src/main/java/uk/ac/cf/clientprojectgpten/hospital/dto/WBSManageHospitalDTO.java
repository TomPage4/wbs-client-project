package uk.ac.cf.clientprojectgpten.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WBSManageHospitalDTO {

    private String hospitalName;
    private String hospitalAddress;

    private Long adminOneId;
    private String adminOneFirstName;
    private String adminOneLastName;
    private String adminOneEmail;
    private String adminOneConfirmEmail;

    private Long adminTwoId;
    private String adminTwoFirstName;
    private String adminTwoLastName;
    private String adminTwoEmail;
    private String adminTwoConfirmEmail;
}
