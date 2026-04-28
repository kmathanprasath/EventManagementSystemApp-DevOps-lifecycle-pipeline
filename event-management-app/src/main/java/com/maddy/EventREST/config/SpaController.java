package com.maddy.EventREST.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Forwards all non-API, non-static routes to index.html
 * so React Router can handle client-side navigation.
 */
@Controller
public class SpaController {

    @RequestMapping(value = {
        "/posts", "/create", "/edit", "/login",
        "/register", "/registration"
    })
    public String forward() {
        return "forward:/index.html";
    }
}
