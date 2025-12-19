package uk.ac.cf.clientprojectgpten.general.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HeatmapDTO {

    private Double latitude;
    private Double longitude;
    private Long count;
}
