package edu.mlia.access;

import java.security.Principal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class Pages {
    private final boolean oidc;

    Pages(@Value("${lab.oidc.enabled:false}") boolean oidc) {
        this.oidc = oidc;
    }

    @GetMapping({"/", "/login"})
    String login(Model model) {
        model.addAttribute("oidc", oidc);
        return "login";
    }

    @GetMapping("/account")
    String account(Principal principal, Model model) {
        model.addAttribute("name", principal.getName());
        return "account";
    }

    @GetMapping("/admin")
    String admin(Principal principal, Model model) {
        model.addAttribute("name", principal.getName());
        model.addAttribute("admin", true);
        return "account";
    }
}
