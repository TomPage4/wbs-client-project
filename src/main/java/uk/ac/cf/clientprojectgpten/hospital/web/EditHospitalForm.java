package uk.ac.cf.clientprojectgpten.hospital.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EditHospitalForm {

    // updated hospital name entered in the edit form
    @NotBlank
    private String name;

    // updated hospital address entered in the edit form
    @NotBlank
    private String address;

    // admin's first name (pre-filled and editable)
    @NotBlank
    private String adminFirstName;

    // admin's last name (pre-filled and editable)
    @NotBlank
    private String adminLastName;

    // admin's email used for login
    @NotBlank
    @Email
    private String adminEmail;

    // optional new password (leave blank to keep old one)
    private String adminPassword;

    // confirm password only if changing it
    private String adminPasswordConfirm;

    // Admin 2 (all optional)
    private String admin2FirstName;
    private String admin2LastName;
    private String admin2Email;
    private String admin2Password;
    private String admin2PasswordConfirm;
}
