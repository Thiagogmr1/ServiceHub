package com.servicehub.controller;

import com.servicehub.dto.StatusResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "ServiceHub API funcionando!";
    }

    @GetMapping("/status")
    public String status() {
        return "OK - v1.0";
    }

    @GetMapping("/info")
    public StatusResponse info() {
        return new StatusResponse("OK", "1.0.0", "ServiceHub API operacional");
    }
}
