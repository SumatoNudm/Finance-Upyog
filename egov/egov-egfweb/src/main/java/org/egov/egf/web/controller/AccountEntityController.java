/*
 *    eGov  SmartCity eGovernance suite aims to improve the internal efficiency,transparency,
 *    accountability and the service delivery of the government  organizations.
 *
 *     Copyright (C) 2017  eGovernments Foundation
 *
 *     The updated version of eGov suite of products as by eGovernments Foundation
 *     is available at http://www.egovernments.org
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program. If not, see http://www.gnu.org/licenses/ or
 *     http://www.gnu.org/licenses/gpl.html .
 *
 *     In addition to the terms of the GPL license to be adhered to in using this
 *     program, the following additional terms are to be complied with:
 *
 *         1) All versions of this program, verbatim or modified must carry this
 *            Legal Notice.
 *            Further, all user interfaces, including but not limited to citizen facing interfaces,
 *            Urban Local Bodies interfaces, dashboards, mobile applications, of the program and any
 *            derived works should carry eGovernments Foundation logo on the top right corner.
 *
 *            For the logo, please refer http://egovernments.org/html/logo/egov_logo.png.
 *            For any further queries on attribution, including queries on brand guidelines,
 *            please contact contact@egovernments.org
 *
 *         2) Any misrepresentation of the origin of the material is prohibited. It
 *            is required that all modified versions of this material be marked in
 *            reasonable ways as different from the original version.
 *
 *         3) This license does not grant any rights to any user of the program
 *            with regards to rights under trademark law for use of the trade names
 *            or trademarks of eGovernments Foundation.
 *
 *   In case of any queries, you can reach eGovernments Foundation at contact@egovernments.org.
 *
 */

package org.egov.egf.web.controller;

import java.util.*;
import java.util.stream.Collectors;

import javax.validation.Valid;

import com.google.gson.*;
import org.egov.commons.dao.AccountEntityUploadResult;
import org.egov.infra.validation.exception.ValidationException;

import com.google.gson.reflect.TypeToken;
import org.apache.poi.ss.usermodel.*;
import org.egov.commons.contracts.AccountEntitySearchRequest;
import org.egov.commons.dao.AccountEntityUploadRow;
import org.egov.commons.service.AccountEntityService;
import org.egov.commons.service.AccountdetailtypeService;
import org.egov.egf.web.adaptor.AccountEntityJsonAdaptor;
import org.egov.infra.microservice.utils.MicroserviceUtils;
import org.egov.masters.model.AccountEntity;
import org.hibernate.validator.constraints.SafeHtml;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accountentity")
public class AccountEntityController {
	private static final String ACCOUNT_ENTITY = "accountEntity";
	private static final String ACCOUNT_ENTITY_SEARCH_REQUEST = "accountEntitySearchRequest";
	private static final String ACCOUNTENTITY_NEW = "accountentity-new";
	private static final String ACCOUNTENTITY_RESULT = "accountentity-result";
	private static final String ACCOUNTENTITY_EDIT = "accountentity-edit";
	private static final String ACCOUNTENTITY_VIEW = "accountentity-view";
	private static final String ACCOUNTENTITY_SEARCH = "accountentity-search";

	private static final List<String> REQUIRED_HEADERS = Arrays.asList("Name*", "Code*");
	private static final List<String> ALLOWED_HEADERS =
			Arrays.asList("Sr No", "Name*", "Code*", "Narration", "Amount", "Active");

	private final Logger LOGGER = LoggerFactory.getLogger(AccountEntityController.class);

	@Autowired
	private AccountEntityService accountEntityService;
	@Autowired
	private MessageSource messageSource;
	@Autowired
	private AccountdetailtypeService accountdetailtypeService;

	@Autowired
	private MicroserviceUtils microserviceUtils;


	private void prepareNewForm(Model model) {
		model.addAttribute("accountdetailtypes",
				accountdetailtypeService.findByFullQualifiedName("org.egov.masters.model.AccountEntity"));
		model.addAttribute("tutorial", microserviceUtils.getTutorial("master.subLedger.create"));
	}

	@PostMapping(value = "/new")
	public String newForm(final Model model) {
		prepareNewForm(model);
		model.addAttribute(ACCOUNT_ENTITY, new AccountEntity());
		return ACCOUNTENTITY_NEW;
	}

	@PostMapping(value = "/create")
	public String create(@Valid @ModelAttribute final AccountEntity accountEntity, final BindingResult errors,
			final Model model, final RedirectAttributes redirectAttrs) {
		if (errors.hasErrors()) {
			prepareNewForm(model);
			return ACCOUNTENTITY_NEW;
		}
		accountEntityService.create(accountEntity);
		redirectAttrs.addFlashAttribute("message", messageSource.getMessage("msg.accountentity.success", null, null));
		return "redirect:/accountentity/result/" + accountEntity.getId() + "/create";
	}

	@GetMapping(value = "/edit/{id}")
	public String edit(@PathVariable("id") final Integer id, Model model) {
		AccountEntity accountEntity = accountEntityService.findOne(id);
		prepareNewForm(model);
		model.addAttribute(ACCOUNT_ENTITY, accountEntity);
		return ACCOUNTENTITY_EDIT;
	}

	@PostMapping(value = "/update")
	public String update(@Valid @ModelAttribute final AccountEntity accountEntity, final BindingResult errors,
			final Model model, final RedirectAttributes redirectAttrs) {
		if (errors.hasErrors()) {
			prepareNewForm(model);
			return ACCOUNTENTITY_EDIT;
		}

		accountEntityService.update(accountEntity);
		redirectAttrs.addFlashAttribute("message", messageSource.getMessage("msg.accountentity.success", null, null));
		return "redirect:/accountentity/result/" + accountEntity.getId() + "/view";
	}

	@GetMapping(value = "/view/{id}")
	public String view(@PathVariable("id") final Integer id, Model model) {
		AccountEntity accountEntity = accountEntityService.findOne(id);
		prepareNewForm(model);
		model.addAttribute(ACCOUNT_ENTITY, accountEntity);
		model.addAttribute("mode", "view");
		return ACCOUNTENTITY_VIEW;
	}

	@GetMapping(value = "/result/{id}/{mode}")
	public String result(@PathVariable("id") final Integer id, @PathVariable("mode") @SafeHtml final String mode,
			Model model) {
		AccountEntity accountEntity = accountEntityService.findOne(id);
		model.addAttribute(ACCOUNT_ENTITY, accountEntity);
		model.addAttribute("mode", mode);
		return ACCOUNTENTITY_RESULT;
	}

	@PostMapping(value = "/search/{mode}")
	public String search(@PathVariable("mode") @SafeHtml final String mode, Model model) {
		AccountEntitySearchRequest accountEntitySearchRequest = new AccountEntitySearchRequest();
		prepareNewForm(model);
		model.addAttribute(ACCOUNT_ENTITY_SEARCH_REQUEST, accountEntitySearchRequest);
		return ACCOUNTENTITY_SEARCH;

	}

	@PostMapping(value = "/ajaxsearch/{mode}", produces = MediaType.TEXT_PLAIN_VALUE)
	public @ResponseBody String ajaxsearch(@PathVariable("mode") @SafeHtml final String mode, Model model,
			@Valid @ModelAttribute final AccountEntitySearchRequest accountEntitySearchRequest) {
		List<AccountEntity> searchResultList = accountEntityService.search(accountEntitySearchRequest);
		return new StringBuilder("{ \"data\":").append(toSearchResultJson(searchResultList)).append("}").toString();
	}

	public Object toSearchResultJson(final Object object) {
		final GsonBuilder gsonBuilder = new GsonBuilder();
		final Gson gson = gsonBuilder.registerTypeAdapter(AccountEntity.class, new AccountEntityJsonAdaptor()).create();
		return gson.toJson(object);
	}


	@PostMapping(value = "/uploadAccountEntity")
	public String uploadAccountEntity(final Model model) {
		model.addAttribute("accountdetailtypes",
				accountdetailtypeService.findAll());
		model.addAttribute(ACCOUNT_ENTITY, new AccountEntity());
		return "accountentity-uploadAccountEntity";
	}

	/*@PostMapping(value = "/createFromUpload")
	public String createFromUpload(final Model model) {

//		LOGGER.info("entities" + accountEntitiesJson);
//		LOGGER.info("detail type" + accountEntityType);

		model.addAttribute("accountdetailtypes",
				accountdetailtypeService.findAll());
		model.addAttribute(ACCOUNT_ENTITY, new AccountEntity());
		return "accountentity-uploadAccountEntity";
	}
*/



	/*@PostMapping(value = "/createFromUpload/new")
	public String createFromUploadForm(final Model model) {
		model.addAttribute("accountdetailtypes",
				accountdetailtypeService.findAll());
		model.addAttribute(ACCOUNT_ENTITY, new AccountEntity());
		return "accountentity-uploadAccountEntity";
	}*/


	@PostMapping(value = "/createFromUpload")
	public String createFromUpload(
			@RequestParam(value = "accountdetailtype", required = false) final Integer accountdetailtypeId,
			@RequestParam(value = "accountEntities", required = false) final String accountEntitiesJson,
			final Model model) {
		if (accountdetailtypeId == null || accountEntitiesJson == null || accountEntitiesJson.trim().isEmpty()) {
			model.addAttribute("errorMessage", "Select an account detail type and upload a valid file");
		} else {
			try {
				validateHeaders(accountEntitiesJson);
				List<AccountEntityUploadRow> rows = new Gson().fromJson(accountEntitiesJson,
						new TypeToken<List<AccountEntityUploadRow>>() {}.getType());

				AccountEntityUploadResult result = accountEntityService.createFromUpload(accountdetailtypeId, rows);
				model.addAttribute("message", result.getSaved() + " account entities created successfully");
				if (!result.getSkipped().isEmpty())
					model.addAttribute("skippedMessages", result.getSkipped());
			}
			catch (ValidationException e) {
				String msg = e.getMessage();
				if (msg == null || msg.trim().isEmpty()) {
					msg = e.getErrors().stream()
							.map(err -> err.getMessage() != null ? err.getMessage() : err.getKey())
							.filter(Objects::nonNull)
							.collect(Collectors.joining("; "));
				}
				model.addAttribute("errorMessage", msg);
			}
			catch (Exception e) {
				LOGGER.error("Account entity upload failed", e);
				model.addAttribute("errorMessage", "Upload failed: " + e.getMessage());
			}
		}
		model.addAttribute("accountdetailtypes",
				accountdetailtypeService.findAll());
		model.addAttribute(ACCOUNT_ENTITY, new AccountEntity());
		return "accountentity-uploadAccountEntity";
	}



	private void validateHeaders(String json) {
		JsonArray array;
		try {
			array = new JsonParser().parse(json).getAsJsonArray();
		} catch (Exception e) {
			throw new ValidationException("Invalid file format", "Invalid file format");
		}
		if (array.size() == 0)
			throw new ValidationException("File has no data rows", "File has no data rows");

		// Union of keys across all rows (empty cells/columns may be omitted from some rows)
		Set<String> headers = new LinkedHashSet<>();
		for (JsonElement el : array) {
			if (el.isJsonObject())
				headers.addAll(el.getAsJsonObject().keySet());
		}

		List<String> missing = REQUIRED_HEADERS.stream()
				.filter(h -> !headers.contains(h))
				.collect(Collectors.toList());
		List<String> unknown = headers.stream()
				.filter(h -> !ALLOWED_HEADERS.contains(h))
				.collect(Collectors.toList());

		if (!missing.isEmpty() || !unknown.isEmpty()) {
			StringBuilder msg = new StringBuilder("Invalid file headers.");
			if (!missing.isEmpty()) msg.append(" Missing: ").append(String.join(", ", missing)).append(".");
			if (!unknown.isEmpty()) msg.append(" Unexpected: ").append(String.join(", ", unknown)).append(".");
			msg.append(" Expected headers: ").append(String.join(", ", ALLOWED_HEADERS))
					.append(". Please use the provided template.");
			String m = msg.toString();
			throw new ValidationException(m, m);
		}
	}

}