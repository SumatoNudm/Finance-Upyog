<%--
  ~    eGov  SmartCity eGovernance suite aims to improve the internal efficiency,transparency,
  ~    accountability and the service delivery of the government  organizations.
  ~
  ~     Copyright (C) 2017  eGovernments Foundation
  ~
  ~     The updated version of eGov suite of products as by eGovernments Foundation
  ~     is available at http://www.egovernments.org
  ~
  ~     This program is free software: you can redistribute it and/or modify
  ~     it under the terms of the GNU General Public License as published by
  ~     the Free Software Foundation, either version 3 of the License, or
  ~     any later version.
  ~
  ~     This program is distributed in the hope that it will be useful,
  ~     but WITHOUT ANY WARRANTY; without even the implied warranty of
  ~     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
  ~     GNU General Public License for more details.
  ~
  ~     You should have received a copy of the GNU General Public License
  ~     along with this program. If not, see http://www.gnu.org/licenses/ or
  ~     http://www.gnu.org/licenses/gpl.html .
  ~
  ~     In addition to the terms of the GPL license to be adhered to in using this
  ~     program, the following additional terms are to be complied with:
  ~
  ~         1) All versions of this program, verbatim or modified must carry this
  ~            Legal Notice.
  ~            Further, all user interfaces, including but not limited to citizen facing interfaces,
  ~            Urban Local Bodies interfaces, dashboards, mobile applications, of the program and any
  ~            derived works should carry eGovernments Foundation logo on the top right corner.
  ~
  ~            For the logo, please refer http://egovernments.org/html/logo/egov_logo.png.
  ~            For any further queries on attribution, including queries on brand guidelines,
  ~            please contact contact@egovernments.org
  ~
  ~         2) Any misrepresentation of the origin of the material is prohibited. It
  ~            is required that all modified versions of this material be marked in
  ~            reasonable ways as different from the original version.
  ~
  ~         3) This license does not grant any rights to any user of the program
  ~            with regards to rights under trademark law for use of the trade names
  ~            or trademarks of eGovernments Foundation.
  ~
  ~   In case of any queries, you can reach eGovernments Foundation at contact@egovernments.org.
  ~
  --%>

<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib uri="/WEB-INF/tags/cdn.tld" prefix="cdn" %>
<style>
  span { cursor: pointer; }
  :focus { outline: 1px dashed green; }
</style>
<div class="panel-heading">
	<div class="panel-title">
		<spring:message code="lbl.debit.details" text="Debit details"/>
	</div>
</div>
<div class="panel-body">
	<table class="table table-bordered" id="tbldebitdetails">
		<thead>
			<tr>
				<th><spring:message code="lbl.account.code" text="Account Code"/></th>
				<th><spring:message code="lbl.account.head" text="Account Head"/></th>
				<th><spring:message code="lbl.debit.amount" text="Debit Amount"/></th>
				<th><spring:message code="lbl.action" text="Action"/></th>
			</tr>
		</thead>
		<tbody>
          <c:set var="rowCount" value="${empty copiedDebitLines ? 1 : fn:length(copiedDebitLines)}"/>
          <c:forEach begin="0" end="${rowCount - 1}" var="i">
            <c:set var="d" value="${copiedDebitLines[i]}"/>
            <c:set var="p" value="tempDebitDetails[${i}]"/>
            <tr id="debitdetailsrow">
              <td>
                <input type="text" id="${p}.debitGlcode" name="${p}.debitGlcode" value="${fn:escapeXml(d.chartOfAccounts.glcode)}" class="form-control table-input debitDetailGlcode debitGlcode" data-errormsg="Account Code is mandatory!" data-idx="${i}" data-optional="0" placeholder="Type first 3 letters of Account code">
                <input type="hidden" id="${p}.glcode" name="${p}.glcode" value="${fn:escapeXml(d.chartOfAccounts.glcode)}" class="form-control table-input hidden-input debitaccountcode">
                <input type="hidden" id="${p}.glcodeid" name="${p}.glcodeid" value="${d.glcodeid}" class="form-control table-input hidden-input debitdetailid">
                <input type="hidden" id="${p}.isSubLedger" name="${p}.isSubLedger" class="form-control table-input hidden-input debitIsSubLedger">
                <input type="hidden" id="${p}.detailTypeId" name="${p}.detailTypeId" class="form-control table-input hidden-input debitDetailTypeId">
                <input type="hidden" id="${p}.detailKeyId" name="${p}.detailKeyId" class="form-control table-input hidden-input debitDetailKeyId">
                <input type="hidden" id="${p}.detailTypeName" name="${p}.detailTypeName" class="form-control table-input hidden-input debitDetailTypeName">
                <input type="hidden" id="${p}.detailKeyName" name="${p}.detailKeyName" class="form-control table-input hidden-input debitDetailKeyName">
              </td>
              <td>
                <input type="text" id="${p}.debitAccountHead" name="${p}.debitAccountHead" value="${fn:escapeXml(d.chartOfAccounts.name)}" class="form-control debitdetailname" disabled>
              </td>
              <td>
                <input type="text" id="${p}.debitamount" name="${p}.debitamount" value="" data-errormsg="Debit Amount is mandatory!" onkeyup="decimalvalue(this);" onblur="calcualteNetpaybleAmount();" data-pattern="decimalvalue" data-idx="${i}" data-optional="0" class="form-control table-input text-right debitAmount" maxlength="12">
              </td>
              <td class="text-center">
                <span onclick="addDebitDetailsRow();" tabindex="0" id="${p}.addButton" data-toggle="tooltip" title="press SPACE to Add!"><i class="fa fa-plus"></i></span>
                <span class="add-padding debit-delete-row" onclick="deleteDebitDetailsRow(this);"><i class="fa fa-trash" data-toggle="tooltip" title="Delete!"></i></span>
              </td>
            </tr>
          </c:forEach>
        </tbody>
	</table>
</div>


<c:if test="${not empty copiedDebitLines}">
<script>
    window.addEventListener('load', function () {
        setTimeout(function () {
            debitAmountrowcount = ${fn:length(copiedDebitLines) - 1};
            calcualteNetpaybleAmount();
        }, 500);
    });
</script>
</c:if>