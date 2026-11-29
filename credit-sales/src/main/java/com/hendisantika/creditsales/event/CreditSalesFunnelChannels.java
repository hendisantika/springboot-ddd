package com.hendisantika.creditsales.event;

/**
 * Created by IntelliJ IDEA.
 * Project : springboot-ddd
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Date: 2019-05-01
 * Time: 18:26
 */
public final class CreditSalesFunnelChannels {

    /**
     * Output binding name, used with {@code StreamBridge#send(String, Object)}.
     */
    public static final String CREDIT_APPLICATION_SUBMITTED_OUT = "creditApplicationSubmittedOut";

    private CreditSalesFunnelChannels() {
    }
}
