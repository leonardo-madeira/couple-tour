package com.gableo.coupletour.controller;

import com.gableo.coupletour.dto.FeedProjection;
import com.gableo.coupletour.service.FeedService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/feed")
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping
    public List<FeedProjection> feed(@RequestParam(required = false) Long categoriaId) {
        return feedService.getFeed(categoriaId);
    }
}
