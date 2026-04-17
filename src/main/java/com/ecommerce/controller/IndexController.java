package com.ecommerce.controller;

import com.ecommerce.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class IndexController {

    @GetMapping("/")
    public Result<Map<String, String>> index() {
        Map<String, String> info = new HashMap<>();
        info.put("name", "E-commerce MVP API");
        info.put("version", "1.0.0");
        info.put("status", "running");
        return Result.success(info);
    }
}
