package api.models;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransferResponse extends BaseModel {
    private String status;
    private Long senderAccountId;
    private Long receiverAccountId;
    private Double amount;
}
