package uk.ac.cf.clientprojectgpten.submission.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.submission.dto.AdminPreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.user.dto.UserAccountDTO;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
@AllArgsConstructor
public class AdminPreviousSubmissionService {

    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;
    private final PreviousSubmissionService previousSubmissionService;

    public List<AdminPreviousSubmissionDTO> findPreviousSubmissions(
            String sortBy,
            String direction,
            String minDate,
            String maxDate,
            List<String> categories,
            List<Long> userIds
    ) {
        Hospital hospital = previousSubmissionService.getCurrentUserHospital();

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

        Set<Long> userFilter;
        if (userIds == null || userIds.isEmpty()) {
            userFilter = Collections.emptySet();
        } else {
            userFilter = new HashSet<>(userIds);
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

            if (!userFilter.isEmpty()) {
                UserAccount user = submission.getUser();
                if (user == null || !userFilter.contains(user.getId())) {
                    continue;
                }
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

        List<AdminPreviousSubmissionDTO> result = new ArrayList<>();

        for (QuestionnaireSubmission submission : filtered) {
            AdminPreviousSubmissionDTO dto = new AdminPreviousSubmissionDTO();

            dto.setSubmissionId(submission.getId());

            UserAccount user = submission.getUser();

            dto.setUserId(user.getId());
            String firstName = user.getFirstName();
            String lastName = user.getLastName();
            dto.setUserName(firstName + " " + lastName);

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

    public List<String> getAvailablePreviousSubmissionCategories() {
        List<QuestionnaireSubmission> submissions =
                questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED);

        List<String> available = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (QuestionnaireSubmission submission : submissions) {
            if (submission == null) continue;

            Category category = submission.getCategory();
            if (category == null) continue;

            String categoryName = category.getName();
            if (categoryName != null && !seen.contains(categoryName)) {
                seen.add(categoryName);
                available.add(categoryName);
            }
        }

        return available;
    }

    public List<UserAccountDTO> getAvailablePreviousSubmissionUsers(Hospital currentUserHospital) {

        List<QuestionnaireSubmission> submissions =
                questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED);

        List<UserAccountDTO> available = new ArrayList<>();
        Set<Long> seen = new HashSet<>();

        if (currentUserHospital == null) {
            return available; // safety
        }

        Long hospitalId = currentUserHospital.getId();

        for (QuestionnaireSubmission submission : submissions) {
            if (submission == null) continue;

            Hospital submissionHospital = submission.getHospital();
            if (submissionHospital == null || !submissionHospital.getId().equals(hospitalId)) {
                continue;
            }

            UserAccount user = submission.getUser();
            if (user == null) continue;

            Long userId = user.getId();

            if (userId != null && !seen.contains(userId)) {
                seen.add(userId);

                String userName = user.getFirstName() + " " + user.getLastName();
                available.add(new UserAccountDTO(userId, userName));
            }
        }

        return available;
    }
}