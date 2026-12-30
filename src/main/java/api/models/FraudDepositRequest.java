package api.models;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FraudDepositRequest extends BaseModel {
    private final long accountId;
    private final double amount;
    private final String description;
}
