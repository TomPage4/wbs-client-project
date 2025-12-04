package uk.ac.cf.clientprojectgpten.general.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import uk.ac.cf.clientprojectgpten.user.security.CustomUserDetails;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final QuestionnaireSubmissionRepository submissionRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping({"/", "/UserLanding"})
    public String showDashboard(Model model, HttpSession session,
                                @AuthenticationPrincipal CustomUserDetails userDetails) { // <--- 關鍵：注入登入者資訊

        if (userDetails == null) {
            return "redirect:/login";
        }

        UserAccount currentUser = userDetails.getUser();
        model.addAttribute("user", currentUser);

        if (currentUser.getUserRole() == UserRole.WBS_ADMIN) {
            return "dashboard/wbs_landing";
        } else if (currentUser.getUserRole() == UserRole.HOSPITAL_ADMIN) {
            return "dashboard/hospital_landing";
        } else {
            return prepareUserDashboard(currentUser, model, session);
        }
    }

    private String prepareUserDashboard(UserAccount user, Model model, HttpSession session) {

        Boolean isEducationMode = (Boolean) session.getAttribute("educationMode");
        if (isEducationMode == null) {
            isEducationMode = false;
        }

        model.addAttribute("isEducationMode", isEducationMode);

        Optional<QuestionnaireSubmission> inProgress =
                submissionRepository.findFirstByUser_IdAndSubmissionStatusAndIsEducationOrderByCreatedAtDesc(
                        user.getId(),
                        SubmissionStatus.IN_PROGRESS,
                        isEducationMode
                );

        if (inProgress.isPresent()) {
            model.addAttribute("inProgressSubmission", inProgress.get());
        }

        model.addAttribute("categories", categoryRepository.findAll());

        return "dashboard/user_landing";
    }
}