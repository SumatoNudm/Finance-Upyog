package org.egov.model.budget.register.action;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.egov.egf.statefinance.model.BudgetRegisterWrapper;
import org.egov.eis.contract.ResponseInfo;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetActionResponseDTO {

    @JsonProperty("ResponseInfo")
    private ResponseInfo responseInfo;

    @JsonProperty("message")
    private String message;

    @JsonProperty("budgetRegister")
    private BudgetRegisterWrapper budgetRegisterWrapper;

}
