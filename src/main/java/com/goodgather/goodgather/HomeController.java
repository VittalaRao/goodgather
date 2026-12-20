package com.goodgather.goodgather; // Change this to match GoodgatherApplication.java

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("appName", "GoodGather");
        return "home";
    }
}