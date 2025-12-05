//package uk.ac.cf.clientprojectgpten.user.web;
//
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//@Controller
//public class AuthController {
//
//    @GetMapping("/login")
//    // showing the login page and handling optional error/logout messages
//    public String login(Model model,
//                        @RequestParam(value = "error", required = false) String error,
//                        @RequestParam(value = "logout", required = false) String logout) {
//
//        if (error != null) {
//            // adding a generic login error to the model
//            model.addAttribute("loginError", "Invalid email or password.");
//        }
//
//        if (logout != null) {
//            // adding logout confirmation
//            model.addAttribute("logoutMessage", "You have been logged out.");
//        }
//
//        return "auth/login";
//    }
//}
