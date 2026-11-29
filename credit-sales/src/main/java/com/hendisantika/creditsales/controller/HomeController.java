package com.hendisantika.creditsales.controller;

import com.hendisantika.creditsales.service.CreditApplicationService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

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
public class HomeController {

    private final CreditApplicationService creditApplicationService;

    public HomeController(CreditApplicationService creditApplicationService) {
        this.creditApplicationService = creditApplicationService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * Starts a new credit application and forwards the customer to its overview.
     */
    @PostMapping({"/", "/application"})
    public String startApplication() {
        return "redirect:/application/" + creditApplicationService.newApplicationNumber();
    }
}
