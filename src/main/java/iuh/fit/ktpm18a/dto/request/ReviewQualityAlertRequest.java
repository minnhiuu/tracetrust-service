package iuh.fit.ktpm18a.dto.request;

import iuh.fit.ktpm18a.entity.QualityAlertStatus;
import lombok.Data;

@Data
public class ReviewQualityAlertRequest {
    private QualityAlertStatus alertStatus;
    private String regulatorNote;
}
