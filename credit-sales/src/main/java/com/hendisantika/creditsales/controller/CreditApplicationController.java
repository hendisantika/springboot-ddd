package com.hendisantika.creditsales.controller;

import com.hendisantika.creditsales.model.applicant.Applicant;
import com.hendisantika.creditsales.model.financing.Financing;
import com.hendisantika.creditsales.model.household.Household;
import com.hendisantika.creditsales.model.realEstate.RealEstateProperty;
import com.hendisantika.creditsales.service.ApplicationOverview;
import com.hendisantika.creditsales.service.CreditApplicationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
@Controller
@RequestMapping("/application/{applicationNumber}")
public class CreditApplicationController {

    private static final String APPLICANT_NUMBER_PATTERN = "{applicantNumber:[12]}";

    private final CreditApplicationService creditApplicationService;

    public CreditApplicationController(CreditApplicationService creditApplicationService) {
        this.creditApplicationService = creditApplicationService;
    }

    @ModelAttribute("applicationNumber")
    public String applicationNumber(@PathVariable String applicationNumber) {
        return applicationNumber;
    }

    // ---------------------------------------------------------------- overview & submission

    @GetMapping
    public String overview(@PathVariable String applicationNumber, Model model) {
        ApplicationOverview overview = creditApplicationService.overview(applicationNumber);
        model.addAttribute("firstApplicant", overview.firstApplicant());
        model.addAttribute("secondApplicant", overview.secondApplicant());
        model.addAttribute("household", overview.household());
        model.addAttribute("realEstateProperty", overview.realEstateProperty());
        model.addAttribute("financing", overview.financing());
        model.addAttribute("firstApplicantValid", overview.firstApplicantValid());
        model.addAttribute("secondApplicantValid", overview.secondApplicantValid());
        model.addAttribute("householdValid", overview.householdValid());
        model.addAttribute("realEstatePropertyValid", overview.realEstatePropertyValid());
        model.addAttribute("financingValid", overview.financingValid());
        model.addAttribute("readForSubmission", overview.readyForSubmission());
        return "applicationOverview";
    }

    @PostMapping
    public String submit(@PathVariable String applicationNumber, RedirectAttributes redirectAttributes) {
        boolean submitted = creditApplicationService.submit(applicationNumber);
        redirectAttributes.addFlashAttribute(submitted ? "submitted" : "submissionFailed", true);
        return "redirect:/application/" + applicationNumber;
    }

    // ---------------------------------------------------------------- applicant

    @GetMapping("/applicant/" + APPLICANT_NUMBER_PATTERN)
    public String applicant(@PathVariable String applicationNumber, @PathVariable String applicantNumber,
                            Model model) {
        model.addAttribute("applicantNumber", applicantNumber);
        model.addAttribute("applicant",
                creditApplicationService.findOrCreateApplicant(applicationNumber, applicantNumber));
        return "applicant";
    }

    @PostMapping("/applicant/" + APPLICANT_NUMBER_PATTERN)
    public String saveApplicant(@PathVariable String applicationNumber, @PathVariable String applicantNumber,
                                @ModelAttribute("applicant") Applicant applicant) {
        creditApplicationService.saveApplicant(applicationNumber, applicantNumber, applicant);
        return "redirect:/application/" + applicationNumber;
    }

    // ---------------------------------------------------------------- household

    @GetMapping("/household")
    public String household(@PathVariable String applicationNumber, Model model) {
        model.addAttribute("household", creditApplicationService.findOrCreateHousehold(applicationNumber));
        return "household";
    }

    @PostMapping("/household")
    public String saveHousehold(@PathVariable String applicationNumber,
                                @ModelAttribute("household") Household household) {
        creditApplicationService.saveHousehold(applicationNumber, household);
        return "redirect:/application/" + applicationNumber;
    }

    // ---------------------------------------------------------------- real estate property

    @GetMapping("/realEstateProperty")
    public String realEstateProperty(@PathVariable String applicationNumber, Model model) {
        model.addAttribute("realEstateProperty",
                creditApplicationService.findOrCreateRealEstateProperty(applicationNumber));
        return "realEstateProperty";
    }

    @PostMapping("/realEstateProperty")
    public String saveRealEstateProperty(@PathVariable String applicationNumber,
                                         @ModelAttribute("realEstateProperty") RealEstateProperty property) {
        creditApplicationService.saveRealEstateProperty(applicationNumber, property);
        return "redirect:/application/" + applicationNumber;
    }

    // ---------------------------------------------------------------- financing

    @GetMapping("/financing")
    public String financing(@PathVariable String applicationNumber, Model model) {
        model.addAttribute("financing", creditApplicationService.findOrCreateFinancing(applicationNumber));
        return "financing";
    }

    @PostMapping("/financing")
    public String saveFinancing(@PathVariable String applicationNumber,
                                @ModelAttribute("financing") Financing financing) {
        creditApplicationService.saveFinancing(applicationNumber, financing);
        return "redirect:/application/" + applicationNumber;
    }
}
