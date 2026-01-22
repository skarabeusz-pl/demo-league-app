package com.skarabeusz.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class TheMainPageController {

    @RequestMapping("main")
    public String main() {
        return "main";
    }
    
}
