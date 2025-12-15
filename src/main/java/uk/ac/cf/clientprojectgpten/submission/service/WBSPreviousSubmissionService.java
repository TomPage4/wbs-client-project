package uk.ac.cf.clientprojectgpten.submission.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.hospital.dto.HospitalAccountDTO;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.submission.dto.WBSPreviousSubmissionDTO;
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
public class WBSPreviousSubmissionService {

    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    public List<WBSPreviousSubmissionDTO> findPreviousSubmissions(
            String sortBy,
            String direction,
            String minDate,
            String maxDate,
            List<String> categories,
            List<Long> userIds,
            List<Long> hospitalIds
    ) {

        List<QuestionnaireSubmission> submissions = questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED);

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

        Set<Long> hospitalFilter;
        if (hospitalIds == null || hospitalIds.isEmpty()) {
            hospitalFilter = Collections.emptySet();
        } else {
            hospitalFilter = new HashSet<>(hospitalIds);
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

            if (!hospitalFilter.isEmpty()) {
                Hospital hospital = submission.getHospital();
                if (hospital == null || !hospitalFilter.contains(hospital.getId())) {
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

        List<WBSPreviousSubmissionDTO> result = new ArrayList<>();

        for (QuestionnaireSubmission submission : filtered) {
            WBSPreviousSubmissionDTO dto = new WBSPreviousSubmissionDTO();

            dto.setSubmissionId(submission.getId());

            UserAccount user = submission.getUser();

            dto.setUserId(user.getId());
            String firstName = user.getFirstName();
            String lastName = user.getLastName();
            dto.setUserName(firstName + " " + lastName);

            Hospital hospital = submission.getHospital();
            if (hospital != null) {
                dto.setHospitalId(hospital.getId());
                dto.setHospitalName(hospital.getName());
            } else {
                dto.setHospitalId(null);
                dto.setHospitalName(null);
            }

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

    public List<UserAccountDTO> getAvailablePreviousSubmissionUsers() {
        List<QuestionnaireSubmission> submissions =
                questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED);

        List<UserAccountDTO> available = new ArrayList<>();
        Set<Long> seen = new HashSet<>();

        for (QuestionnaireSubmission submission : submissions) {
            if (submission == null) continue;

            UserAccount user = submission.getUser();
            if (user == null) continue;

            Long userId = user.getId();
            String userName = user.getFirstName() + " " + user.getLastName();

            if (userId != null && !seen.contains(userId)) {
                seen.add(userId);
                available.add(new UserAccountDTO(userId, userName));
            }
        }

        return available;
    }

    public List<HospitalAccountDTO> getAvailablePreviousSubmissionHospitals() {
        List<QuestionnaireSubmission> submissions =
                questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED);

        List<HospitalAccountDTO> available = new ArrayList<>();
        Set<Long> seen = new HashSet<>();

        for (QuestionnaireSubmission submission : submissions) {
            if (submission == null) continue;

            Hospital hospital = submission.getHospital();
            if (hospital == null) continue;

            Long hospitalId = hospital.getId();
            String hospitalName = hospital.getName();

            if (hospitalId != null && !seen.contains(hospitalId)) {
                seen.add(hospitalId);
                available.add(new HospitalAccountDTO(hospitalId, hospitalName));
            }
        }

        return available;
    }
}
