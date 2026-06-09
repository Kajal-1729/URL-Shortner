package com.kajal.urlshortner.controller;

import com.kajal.urlshortner.dto.CreateShortUrlRequest;
import com.kajal.urlshortner.dto.ShortUrlResponse;
import com.kajal.urlshortner.service.UrlShorteningService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/urls")
public class UrlController {

    private final UrlShorteningService urlShorteningService;

    public UrlController(UrlShorteningService urlShorteningService) {
        this.urlShorteningService = urlShorteningService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShortUrlResponse create(@Valid @RequestBody CreateShortUrlRequest request) {
        return urlShorteningService.createShortUrl(request);
    }

    @GetMapping
    public List<ShortUrlResponse> list() {
        return urlShorteningService.listUrls();
    }

    @GetMapping("/{code}")
    public ShortUrlResponse getStats(@PathVariable String code) {
        return urlShorteningService.getStats(code);
    }

    @DeleteMapping("/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String code) {
        urlShorteningService.delete(code);
    }
}
