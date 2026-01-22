package com.skarabeusz.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class RankingsController {

    @RequestMapping("rankings")
    public String rankings() {
        return "rankings";
    }
    
}
