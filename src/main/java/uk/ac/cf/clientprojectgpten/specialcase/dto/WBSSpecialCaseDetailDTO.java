package uk.ac.cf.clientprojectgpten.specialcase.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WBSSpecialCaseDetailDTO {

    private Long outcomeId;
    private String categoryName;
    private List<WBSQuestionRouteViewDTO> routes;
}
