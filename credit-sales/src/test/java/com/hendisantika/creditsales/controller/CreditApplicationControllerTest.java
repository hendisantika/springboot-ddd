package com.hendisantika.creditsales.controller;

import com.hendisantika.creditsales.event.CreditApplicationSubmittedEvent;
import com.hendisantika.creditsales.event.CreditSalesFunnelChannels;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
@SpringBootTest
@AutoConfigureMockMvc
class CreditApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StreamBridge streamBridge;

    @Test
    void startingAnApplicationRedirectsToItsOverview() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Yes, I want to apply")));

        mockMvc.perform(post("/application"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/application/*"));
    }

    @Test
    void everyFormRendersForANewApplication() throws Exception {
        String base = "/application/RENDER01";
        mockMvc.perform(get(base)).andExpect(status().isOk())
                .andExpect(content().string(containsString("First Applicant")))
                .andExpect(content().string(not(containsString("Submit Application Form"))));
        mockMvc.perform(get(base + "/applicant/1")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Married")));
        mockMvc.perform(get(base + "/applicant/2")).andExpect(status().isOk());
        mockMvc.perform(get(base + "/household")).andExpect(status().isOk());
        mockMvc.perform(get(base + "/realEstateProperty")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Solar")));
        mockMvc.perform(get(base + "/financing")).andExpect(status().isOk());
        mockMvc.perform(get(base + "/applicant/3")).andExpect(status().isNotFound());
    }

    @Test
    void incompleteApplicationIsNotSubmitted() throws Exception {
        mockMvc.perform(post("/application/INCOMPL1"))
                .andExpect(redirectedUrl("/application/INCOMPL1"))
                .andExpect(flash().attribute("submissionFailed", true));

        verify(streamBridge, never()).send(any(), any());
    }

    @Test
    void completeApplicationIsSubmittedAsEvent() throws Exception {
        String applicationNumber = "COMPLETE";
        String base = "/application/" + applicationNumber;
        when(streamBridge.send(eq(CreditSalesFunnelChannels.CREDIT_APPLICATION_SUBMITTED_OUT), any()))
                .thenReturn(true);

        mockMvc.perform(post(base + "/applicant/1")
                        .param("firstName", "Hendi")
                        .param("lastName", "Santika")
                        .param("address.street", "Jl. Asia Afrika 1")
                        .param("address.postCode", "40111")
                        .param("address.city", "Bandung")
                        .param("maritalStatus", "SINGLE")
                        .param("birthday", "1985-01-17")
                        .param("business", "BANKING")
                        .param("employment", "EMPLOYEE"))
                .andExpect(redirectedUrl(base));

        mockMvc.perform(post(base + "/household")
                        .param("adultsInHousehold", "1")
                        .param("childrenInHousehold", "0")
                        .param("iban", "ID00BANK1234567890")
                        .param("earningCapacity.salaryFirstApplicant", "5000")
                        .param("monthlyExpenses.costOfLiving", "1000"))
                .andExpect(redirectedUrl(base));

        mockMvc.perform(post(base + "/realEstateProperty")
                        .param("street", "Jl. Braga")
                        .param("houseNumber", "10")
                        .param("postCode", "40111")
                        .param("city", "Bandung")
                        .param("typeOfUse", "FOR_LEASE")
                        .param("objectType", "SEMI_DETACHED_HOUSE")
                        .param("usageOfLoan", "PURCHASE")
                        .param("construction", "PREFABRICATED_HOUSE")
                        .param("interior", "STANDARD")
                        .param("attic", "NOT_PRESENT")
                        .param("basement", "NOT_PRESENT")
                        .param("features", "SOLAR_COLLECTORS")
                        .param("apartmentInformation.numberOfApartmentsInHouse", "1")
                        .param("apartmentInformation.nameOfApartment", "A1")
                        .param("apartmentInformation.apartmentLocation", "BASEMENT_FLOOR"))
                .andExpect(redirectedUrl(base));

        mockMvc.perform(post(base + "/financing")
                        .param("financingNeeds", "200000")
                        .param("ownResources.liquidAssets", "50000")
                        .param("purchaseCosts.purchasePrice", "250000")
                        .param("loans[0].loanAmount", "200000")
                        .param("loans[0].repaymentInPercent", "2")
                        .param("loans[0].fixedInterestRateInYears", "10"))
                .andExpect(redirectedUrl(base));

        // saved values are shown again when the form is re-opened
        mockMvc.perform(get(base + "/applicant/1"))
                .andExpect(content().string(containsString("Santika")));

        mockMvc.perform(get(base))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Submit Application Form")));

        mockMvc.perform(post(base))
                .andExpect(redirectedUrl(base))
                .andExpect(flash().attribute("submitted", true));

        ArgumentCaptor<Object> event = ArgumentCaptor.forClass(Object.class);
        verify(streamBridge).send(eq(CreditSalesFunnelChannels.CREDIT_APPLICATION_SUBMITTED_OUT), event.capture());
        CreditApplicationSubmittedEvent submitted = (CreditApplicationSubmittedEvent) event.getValue();
        assertThat(submitted.getApplicationNumber()).isEqualTo(applicationNumber);
        assertThat(submitted.getFirstApplicant().getLastName()).isEqualTo("Santika");
        assertThat(submitted.getSecondApplicant()).isNull();
        assertThat(submitted.getFinancing().getLoans()).hasSize(4);
    }
}
