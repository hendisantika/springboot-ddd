package com.hendisantika.springbootddd.creditagency.messaging;

/**
 * Created by IntelliJ IDEA.
 * Project : springboot-ddd
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Date: 2019-05-02
 * Time: 06:26
 */
public final class CreditAgencyChannels {
    /**
     * Name of the functional consumer bean. Spring Cloud Stream derives the binding
     * name {@code applicationSubmittedIn-in-0} from it.
     */
    public static final String APPLICATION_SUBMITTED = "applicationSubmittedIn";

    private CreditAgencyChannels() {
    }
}
