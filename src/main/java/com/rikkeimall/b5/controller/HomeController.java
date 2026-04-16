package com.rikkeimall.b5.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @SuppressWarnings("SpringMVCViewInspection")
    @GetMapping({ "/", "/home" })
    public String index() {
        return "index";
    }
}


