package com.snackmall.controller;

import com.snackmall.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    @GetMapping("/api/ping")
    public Result<String> ping() {
        return Result.success("pong");
    }
}
