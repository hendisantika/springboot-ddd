package com.hendisantika.creditsales.service;

import com.hendisantika.creditsales.event.CreditApplicationSubmittedEvent;
import com.hendisantika.creditsales.event.CreditSalesFunnelChannels;
import com.hendisantika.creditsales.model.applicant.Address;
import com.hendisantika.creditsales.model.applicant.Applicant;
import com.hendisantika.creditsales.model.financing.Financing;
import com.hendisantika.creditsales.model.household.EarningCapacity;
import com.hendisantika.creditsales.model.household.Household;
import com.hendisantika.creditsales.model.household.MonthlyExpenses;
import com.hendisantika.creditsales.model.realEstate.ApartmentInformation;
import com.hendisantika.creditsales.model.realEstate.RealEstateProperty;
import com.hendisantika.creditsales.model.validation.ApplicationSubmissionGroup;
import com.hendisantika.creditsales.repository.ApplicantRepository;
import com.hendisantika.creditsales.repository.FinancingRepository;
import com.hendisantika.creditsales.repository.HouseholdRepository;
import com.hendisantika.creditsales.repository.RealEstatePropertyRepository;
import jakarta.validation.Validator;
import jakarta.validation.groups.Default;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Created by IntelliJ IDEA.
 * Project : springboot-ddd
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 29/11/26
 * Time: 16.03
 */
@Service
public class CreditApplicationService {

    public static final String FIRST_APPLICANT = "1";
    public static final String SECOND_APPLICANT = "2";

    private final ApplicantRepository applicantRepository;
    private final HouseholdRepository householdRepository;
    private final RealEstatePropertyRepository realEstatePropertyRepository;
    private final FinancingRepository financingRepository;
    private final Validator validator;
    private final StreamBridge streamBridge;

    public CreditApplicationService(ApplicantRepository applicantRepository,
                                    HouseholdRepository householdRepository,
                                    RealEstatePropertyRepository realEstatePropertyRepository,
                                    FinancingRepository financingRepository,
                                    Validator validator,
                                    StreamBridge streamBridge) {
        this.applicantRepository = applicantRepository;
        this.householdRepository = householdRepository;
        this.realEstatePropertyRepository = realEstatePropertyRepository;
        this.financingRepository = financingRepository;
        this.validator = validator;
        this.streamBridge = streamBridge;
    }

    public String newApplicationNumber() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // ---------------------------------------------------------------- applicant

    @Transactional(readOnly = true)
    public Applicant findApplicant(String applicationNumber, String applicantNumber) {
        Applicant applicant = applicantRepository.findByApplicationNumberAndApplicantNumber(applicationNumber,
                applicantNumber);
        if (applicant != null && applicant.getAddress() == null) {
            applicant.setAddress(new Address());
        }
        return applicant;
    }

    @Transactional(readOnly = true)
    public Applicant findOrCreateApplicant(String applicationNumber, String applicantNumber) {
        Applicant applicant = findApplicant(applicationNumber, applicantNumber);
        return applicant != null ? applicant : new Applicant(applicationNumber, applicantNumber);
    }

    @Transactional
    public Applicant saveApplicant(String applicationNumber, String applicantNumber, Applicant applicant) {
        Applicant existing = applicantRepository.findByApplicationNumberAndApplicantNumber(applicationNumber,
                applicantNumber);
        applicant.setDatabaseId(existing != null ? existing.getDatabaseId() : null);
        applicant.setApplicationNumber(applicationNumber);
        applicant.setApplicantNumber(applicantNumber);
        return applicantRepository.save(applicant);
    }

    // ---------------------------------------------------------------- household

    @Transactional(readOnly = true)
    public Household findHousehold(String applicationNumber) {
        Household household = householdRepository.findByApplicationNumber(applicationNumber);
        if (household != null) {
            if (household.getEarningCapacity() == null) {
                household.setEarningCapacity(new EarningCapacity());
            }
            if (household.getMonthlyExpenses() == null) {
                household.setMonthlyExpenses(new MonthlyExpenses());
            }
        }
        return household;
    }

    @Transactional(readOnly = true)
    public Household findOrCreateHousehold(String applicationNumber) {
        Household household = findHousehold(applicationNumber);
        return household != null ? household : new Household(applicationNumber);
    }

    @Transactional
    public Household saveHousehold(String applicationNumber, Household household) {
        Household existing = householdRepository.findByApplicationNumber(applicationNumber);
        household.setDatabaseId(existing != null ? existing.getDatabaseId() : null);
        household.setApplicationNumber(applicationNumber);
        return householdRepository.save(household);
    }

    // ---------------------------------------------------------------- real estate property

    @Transactional(readOnly = true)
    public RealEstateProperty findRealEstateProperty(String applicationNumber) {
        RealEstateProperty property = realEstatePropertyRepository.findByApplicationNumber(applicationNumber);
        if (property != null && property.getApartmentInformation() == null) {
            property.setApartmentInformation(new ApartmentInformation());
        }
        return property;
    }

    @Transactional(readOnly = true)
    public RealEstateProperty findOrCreateRealEstateProperty(String applicationNumber) {
        RealEstateProperty property = findRealEstateProperty(applicationNumber);
        return property != null ? property : new RealEstateProperty(applicationNumber);
    }

    @Transactional
    public RealEstateProperty saveRealEstateProperty(String applicationNumber, RealEstateProperty property) {
        RealEstateProperty existing = realEstatePropertyRepository.findByApplicationNumber(applicationNumber);
        property.setDatabaseId(existing != null ? existing.getDatabaseId() : null);
        property.setApplicationNumber(applicationNumber);
        return realEstatePropertyRepository.save(property);
    }

    // ---------------------------------------------------------------- financing

    @Transactional(readOnly = true)
    public Financing findFinancing(String applicationNumber) {
        Financing financing = financingRepository.findByApplicationNumber(applicationNumber);
        if (financing != null) {
            // initialize the lazy collection while the session is open
            financing.getLoans().size();
        }
        return financing;
    }

    @Transactional(readOnly = true)
    public Financing findOrCreateFinancing(String applicationNumber) {
        Financing financing = findFinancing(applicationNumber);
        return financing != null ? financing : new Financing(applicationNumber);
    }

    @Transactional
    public Financing saveFinancing(String applicationNumber, Financing financing) {
        Financing existing = financingRepository.findByApplicationNumber(applicationNumber);
        financing.setDatabaseId(existing != null ? existing.getDatabaseId() : null);
        financing.setApplicationNumber(applicationNumber);
        return financingRepository.save(financing);
    }

    // ---------------------------------------------------------------- validation & submission

    public boolean isValid(Object section) {
        return section != null
                && validator.validate(section, Default.class, ApplicationSubmissionGroup.class).isEmpty();
    }

    @Transactional(readOnly = true)
    public ApplicationOverview overview(String applicationNumber) {
        return new ApplicationOverview(
                applicationNumber,
                findApplicant(applicationNumber, FIRST_APPLICANT),
                findApplicant(applicationNumber, SECOND_APPLICANT),
                findHousehold(applicationNumber),
                findRealEstateProperty(applicationNumber),
                findFinancing(applicationNumber),
                this::isValid);
    }

    /**
     * Publishes a {@link CreditApplicationSubmittedEvent} when every required section is valid.
     *
     * @return {@code true} if the application was submitted
     */
    @Transactional(readOnly = true)
    public boolean submit(String applicationNumber) {
        ApplicationOverview overview = overview(applicationNumber);
        if (!overview.readyForSubmission()) {
            return false;
        }
        CreditApplicationSubmittedEvent event = new CreditApplicationSubmittedEvent();
        event.setApplicationNumber(applicationNumber);
        event.setFirstApplicant(overview.firstApplicant());
        event.setSecondApplicant(overview.secondApplicant());
        event.setHousehold(overview.household());
        event.setRealEstateProperty(overview.realEstateProperty());
        event.setFinancing(overview.financing());
        return streamBridge.send(CreditSalesFunnelChannels.CREDIT_APPLICATION_SUBMITTED_OUT, event);
    }
}
