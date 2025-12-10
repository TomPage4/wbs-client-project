package uk.ac.cf.clientprojectgpten.general.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/education")
public class EducationController {

    @GetMapping("/switch")
    public String switchToEducationMode(HttpSession session) {
        session.setAttribute("educationMode", true);
        return "redirect:/";
    }

    @GetMapping("/exit")
    public String exitEducationMode(HttpSession session) {
        session.removeAttribute("educationMode");
        return "redirect:/";
    }
}
