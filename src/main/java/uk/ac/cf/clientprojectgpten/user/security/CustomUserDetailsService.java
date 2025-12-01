//package uk.ac.cf.clientprojectgpten.user.security;
//
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Service;
//import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
//import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;
//
//@Service
//// loads a user from the database for Spring Security (by email)
//public class CustomUserDetailsService implements UserDetailsService {
//
//    private final UserAccountRepository userAccountRepository;
//
//    public CustomUserDetailsService(UserAccountRepository userAccountRepository) {
//        this.userAccountRepository = userAccountRepository;
//    }
//
//    @Override
//    // looking up a user by email and wrapping it in CustomUserDetails
//    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
//        UserAccount user = userAccountRepository.findByEmail(email)
//                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));
//        return new CustomUserDetails(user);
//    }
//}
