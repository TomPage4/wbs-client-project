package uk.ac.cf.clientprojectgpten.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserForm {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String confirmPassword;
}
