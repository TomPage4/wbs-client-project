package uk.ac.cf.clientprojectgpten.hospital.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NewHospitalForm {

    // hospital name shown in the WBS list
    @NotBlank
    private String name;

    // full hospital address entered by the WBS admin
    @NotBlank
    private String address;

    // first name for the main hospital admin account
    @NotBlank
    private String adminFirstName;

    // last name for the main hospital admin account
    @NotBlank
    private String adminLastName;

    // email used as the admin's login
    @NotBlank
    @Email
    private String adminEmail;

    // admin's password (must be at least 8 chars)
    @NotBlank
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String adminPassword;

    // confirm password field (must match in controller)
    @NotBlank
    private String adminPasswordConfirm;

    // Admin 2 (OPTIONAL – no @NotBlank)
    private String admin2FirstName;
    private String admin2LastName;
    private String admin2Email;
    private String admin2Password;
    private String admin2PasswordConfirm;
}
