package com.cpan228.World.Cup.Event.Hub.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AboutController {

  @GetMapping("/about")
  public String displayAbout(Model model) {
    model.addAttribute("pageTitle", "About - World Cup Hub");
    return "about";
  }
}
