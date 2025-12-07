package uk.ac.cf.clientprojectgpten.submission.service;

import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.submission.dto.PreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.security.CustomUserDetails;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
@AllArgsConstructor
public class PreviousSubmissionService {

    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    public List<PreviousSubmissionDTO> findPreviousSubmissions(
            String sortBy,
            String direction,
            String minDate,
            String maxDate,
            List<String> categories
    ) {
        Hospital hospital = getCurrentUserHospital();

        List<QuestionnaireSubmission> submissions = questionnaireSubmissionRepository.findBySubmissionStatusAndHospital(SubmissionStatus.COMPLETED, hospital);

        LocalDate min = null;
        LocalDate max = null;

        if (minDate != null && !minDate.isBlank()) {
            try {
                min = LocalDate.parse(minDate);
            } catch (DateTimeParseException ignored) {

            }
        }

        if (maxDate != null && !maxDate.isBlank()) {
            try {
                max = LocalDate.parse(maxDate);
            } catch (DateTimeParseException ignored) {

            }
        }

        Set<String> categoryFilter;
        if (categories == null || categories.isEmpty()) {
            categoryFilter = Collections.emptySet();
        } else {
            categoryFilter = new HashSet<>(categories);
        }

        List<QuestionnaireSubmission> filtered = new ArrayList<>();

        for (QuestionnaireSubmission submission : submissions) {
            if (submission == null) {
                continue;
            }

            LocalDateTime completedAt = submission.getCompletedAt();
            if (completedAt == null) {
                continue;
            }

            LocalDate completedDate = completedAt.toLocalDate();

            if (min != null && completedDate.isBefore(min)) {
                continue;
            }

            if (max != null && completedDate.isAfter(max)) {
                continue;
            }

            Category category = submission.getCategory();
            String categoryName = (category != null ? category.getName() : null);

            if (!categoryFilter.isEmpty()) {
                if (categoryName == null || !categoryFilter.contains(categoryName)) {
                    continue;
                }
            }

             if (submission.isEducation()) {
                 continue;
             }

            filtered.add(submission);
        }

        Comparator<QuestionnaireSubmission> comparator;

        if ("category".equalsIgnoreCase(sortBy)) {

            comparator = Comparator.comparing(
                    (QuestionnaireSubmission submission) -> {
                        Category category = submission.getCategory();
                        return (category != null ? category.getName() : null);
                    },
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
            );

        } else if ("completionDate".equalsIgnoreCase(sortBy) || "date".equalsIgnoreCase(sortBy)) {

            comparator = Comparator.comparing(
                    QuestionnaireSubmission::getCompletedAt,
                    Comparator.nullsLast(LocalDateTime::compareTo)
            );

        } else {
            comparator = Comparator.comparing(
                    QuestionnaireSubmission::getId,
                    Comparator.nullsLast(Long::compareTo)
            );
        }

        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        }

        filtered.sort(comparator);

        List<PreviousSubmissionDTO> result = new ArrayList<>();

        for (QuestionnaireSubmission submission : filtered) {
            PreviousSubmissionDTO dto = new PreviousSubmissionDTO();

            dto.setSubmissionId(submission.getId());

            Category category = submission.getCategory();
            if (category != null) {
                dto.setCategory(category.getName());
            } else {
                dto.setCategory(null);
            }

            LocalDateTime completedAt = submission.getCompletedAt();
            if (completedAt != null) {
                LocalDate completedDate = completedAt.toLocalDate();
                dto.setCompletionDate(completedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            } else {
                dto.setCompletionDate(null);
            }

            result.add(dto);
        }

        return result;
    }

    public List<String> getAvailablePreviousSubmissionCategories(
            List<PreviousSubmissionDTO> previousSubmissions
    ) {
        List<String> available = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        if (previousSubmissions == null) {
            return available;
        }

        for (PreviousSubmissionDTO dto : previousSubmissions) {
            if (dto == null) {
                continue;
            }

            String category = dto.getCategory();
            if (category != null && !seen.contains(category)) {
                seen.add(category);
                available.add(category);
            }
        }

        return available;
    }

    public Hospital getCurrentUserHospital() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }

        Object principal = auth.getPrincipal();

        if (principal instanceof CustomUserDetails customerUserDetails) {
            UserAccount user = customerUserDetails.getUser();
            if (user != null) {
                return user.getHospital();
            }
        }

        return null;
    }
}