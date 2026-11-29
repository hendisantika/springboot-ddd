package com.hendisantika.creditsales.service;

import com.hendisantika.creditsales.model.applicant.Applicant;
import com.hendisantika.creditsales.model.financing.Financing;
import com.hendisantika.creditsales.model.household.Household;
import com.hendisantika.creditsales.model.realEstate.RealEstateProperty;

import java.util.function.Predicate;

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
public record ApplicationOverview(String applicationNumber,
                                  Applicant firstApplicant,
                                  Applicant secondApplicant,
                                  Household household,
                                  RealEstateProperty realEstateProperty,
                                  Financing financing,
                                  boolean firstApplicantValid,
                                  boolean secondApplicantValid,
                                  boolean householdValid,
                                  boolean realEstatePropertyValid,
                                  boolean financingValid) {

    public ApplicationOverview(String applicationNumber,
                               Applicant firstApplicant,
                               Applicant secondApplicant,
                               Household household,
                               RealEstateProperty realEstateProperty,
                               Financing financing,
                               Predicate<Object> validator) {
        this(applicationNumber, firstApplicant, secondApplicant, household, realEstateProperty, financing,
                validator.test(firstApplicant),
                validator.test(secondApplicant),
                validator.test(household),
                validator.test(realEstateProperty),
                validator.test(financing));
    }

    /**
     * The second applicant is optional, every other section must be present and valid.
     */
    public boolean readyForSubmission() {
        return firstApplicantValid
                && (secondApplicant == null || secondApplicantValid)
                && householdValid
                && realEstatePropertyValid
                && financingValid;
    }
}
