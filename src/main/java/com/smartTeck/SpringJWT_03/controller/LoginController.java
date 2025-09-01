package com.smartTeck.SpringJWT_03.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
public class LoginController {

    @GetMapping
    public String login(){
        return "Welcome";
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String loginAdmin(){
        return "Welcome Admin";
    }


}
