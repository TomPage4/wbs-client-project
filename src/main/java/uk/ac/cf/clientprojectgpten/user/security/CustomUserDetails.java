//package uk.ac.cf.clientprojectgpten.user.security;
//
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.UserDetails;
//import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
//import uk.ac.cf.clientprojectgpten.user.model.UserRole;
//
//import java.util.Collection;
//import java.util.List;
//
//// wrapping my UserAccount so Spring Security can use it
//public class CustomUserDetails implements UserDetails {
//
//    private final UserAccount user;
//
//    public CustomUserDetails(UserAccount user) {
//        this.user = user;
//    }
//
//    @Override
//    // giving Spring the user's role (as ROLE_X)
//    public Collection<? extends GrantedAuthority> getAuthorities() {
//        UserRole role = user.getUserRole();
//        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
//    }
//
//    @Override
//    // this returns the stored password hash
//    public String getPassword() {
//        return user.getPassword();
//    }
//
//    @Override
//    // using email as the login username
//    public String getUsername() {
//        return user.getEmail();
//    }
//
//    @Override
//    // all account status checks currently always true
//    public boolean isAccountNonExpired() {
//        return true;
//    }
//
//    @Override
//    public boolean isAccountNonLocked() {
//        return true;
//    }
//
//    @Override
//    public boolean isCredentialsNonExpired() {
//        return true;
//    }
//
//    @Override
//    public boolean isEnabled() {
//        return true;
//    }
//
//    // access to the underlying UserAccount when needed
//    public UserAccount getUser() {
//        return user;
//    }
//}
