package org.egov.model.budget.register.action;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import org.egov.infra.microservice.contract.RequestInfoWrapper;



@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BudgetActionDTO extends RequestInfoWrapper {

    @JsonProperty("budgetAction")
    private BudgetAction budgetAction;

    @JsonProperty("remarks")
    private String remarks;

    @JsonProperty("tenantId")
    private String tenantId;

    @JsonProperty("budgetRegisterNumber")
    private String budgetRegisterNumber;



}


