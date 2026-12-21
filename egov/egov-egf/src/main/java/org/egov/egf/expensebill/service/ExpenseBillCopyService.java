package org.egov.egf.expensebill.service;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import lombok.extern.slf4j.Slf4j;
import org.egov.commons.CChartOfAccounts;
import org.egov.model.bills.EgBillPayeedetails;
import org.egov.model.bills.EgBilldetails;
import org.egov.model.bills.EgBillregister;
import org.egov.model.bills.EgBillregistermis;
import org.egov.utils.FinancialConstants;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Builds a NEW, unsaved bill from the last expense bill.
 * The loaded entity is never handed to the form, so it cannot be overwritten.
 */
@Service
@Transactional(readOnly = true)
@Slf4j
public class ExpenseBillCopyService {

    // Identity, numbering, workflow, audit and child objects are never copied as they are
    private static final String[] BILL_IGNORE = { "id", "version", "billnumber", "status", "billstatus",
            "billapprovalstatus", "state", "stateHistory", "billpasseddate", "passedamount", "createdBy",
            "createdDate", "lastModifiedBy", "lastModifiedDate", "egBilldetailes", "egBillregistermis",
            "billDetails", "debitDetails", "creditDetails", "netPayableDetails", "billPayeedetails",
            "documentDetail", "checkLists" };

    private static final String[] MIS_IGNORE = { "id", "egBillregister", "voucherHeader", "budgetaryAppnumber",
            "sourcePath", "lastupdatedtime" };

    private static final String[] DETAIL_IGNORE = { "id", "egBillregister", "egBillPaydetailes" };

    private static final String[] PAYEE_IGNORE = { "id", "egBilldetailsId", "lastUpdatedTime" };

    @PersistenceContext
    private EntityManager entityManager;


    public Long findLastExpenseBillId() {
        final List<Long> ids = entityManager
                .createQuery("select b.id from EgBillregister b "
                        + "where b.expendituretype = :type and b.createdDate is not null "
                        + "order by b.createdDate desc, b.id desc", Long.class)
                .setParameter("type", FinancialConstants.STANDARD_EXPENDITURETYPE_CONTINGENT)
                .setMaxResults(1)
                .getResultList();
        return ids.isEmpty() ? null : ids.get(0);
    }



    public EgBillregister copyOf(final Long sourceId) {
        final EgBillregister source = entityManager.find(EgBillregister.class, sourceId);
        final EgBillregister copy = new EgBillregister();
        BeanUtils.copyProperties(source, copy, BILL_IGNORE);

        if (source.getEgBillregistermis() != null) {
            final EgBillregistermis mis = new EgBillregistermis();
            BeanUtils.copyProperties(source.getEgBillregistermis(), mis, MIS_IGNORE);
            mis.setEgBillregister(copy);
            copy.setEgBillregistermis(mis);
        }

        // Debit, credit (deductions/tax) and net payable lines, in their original order
        final Set<EgBilldetails> details = new LinkedHashSet<>();
        for (final EgBilldetails oldDetail : source.getEgBilldetailes().stream()
                .sorted(Comparator.comparing(EgBilldetails::getId)).collect(Collectors.toList())) {
            final EgBilldetails detail = new EgBilldetails();
            BeanUtils.copyProperties(oldDetail, detail, DETAIL_IGNORE);
            detail.setEgBillregister(copy);

            // load account code and name; this must stay inside the loop
            if (oldDetail.getGlcodeid() != null) {
                detail.setChartOfAccounts(entityManager.find(CChartOfAccounts.class,
                        oldDetail.getGlcodeid().longValue()));
            }

            final Set<EgBillPayeedetails> payees = new LinkedHashSet<>();
            for (final EgBillPayeedetails oldPayee : oldDetail.getEgBillPaydetailes()) {
                final EgBillPayeedetails payee = new EgBillPayeedetails();
                BeanUtils.copyProperties(oldPayee, payee, PAYEE_IGNORE);
                payee.setEgBilldetailsId(detail);
                payees.add(payee);
            }
            detail.setEgBillPaydetailes(payees);
            details.add(detail);
        }
        copy.setEgBilldetailes(details);



        return copy;
    }
}