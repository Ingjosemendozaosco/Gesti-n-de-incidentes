package com.example.demo.search.controller;

import com.example.demo.search.dto.SearchResultView;
import com.example.demo.search.service.SearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/api/search")
    public SearchResultView search(@RequestParam(name = "q", required = false, defaultValue = "") String query) {
        return searchService.search(query);
    }
}
