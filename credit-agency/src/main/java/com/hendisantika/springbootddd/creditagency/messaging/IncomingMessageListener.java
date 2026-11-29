package com.hendisantika.springbootddd.creditagency.messaging;

import com.hendisantika.springbootddd.creditagency.events.ApplicationSubmittedEvent;
import com.hendisantika.springbootddd.creditagency.events.incoming.Applicant;
import com.hendisantika.springbootddd.creditagency.service.PersonRatingQueryService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

/**
 * Created by IntelliJ IDEA.
 * Project : springboot-ddd
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Date: 2019-05-03
 * Time: 06:51
 */
@Configuration
public class IncomingMessageListener {

    private final PersonRatingQueryService personRatingQueryService;

    public IncomingMessageListener(PersonRatingQueryService personRatingQueryService) {
        this.personRatingQueryService = personRatingQueryService;
    }

    @Bean(CreditAgencyChannels.APPLICATION_SUBMITTED)
    public Consumer<ApplicationSubmittedEvent> applicationSubmittedIn() {
        return this::receiveApplicationSubmission;
    }

    public void receiveApplicationSubmission(ApplicationSubmittedEvent applicationSubmittedEvent) {
        System.out.println("received " + applicationSubmittedEvent.getFirstApplicant().toString());
        Applicant applicant = applicationSubmittedEvent.getFirstApplicant();
        personRatingQueryService.ratePerson(applicant.getFirstName(),
                applicant.getLastName(),
                applicant.getAddress().getStreet(),
                applicant.getAddress().getPostCode(),
                applicant.getAddress().getCity());
    }
}
