package com.kajal.urlshortner.controller;

import com.kajal.urlshortner.dto.CreateShortUrlRequest;
import com.kajal.urlshortner.dto.ShortUrlResponse;
import com.kajal.urlshortner.service.UrlShorteningService;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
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
    public ShortUrlResponse create(@Valid @RequestBody CreateShortUrlRequest request, HttpServletRequest httpRequest) {
        return urlShorteningService.createShortUrl(request, getPublicBaseUrl(httpRequest));
    }

    @GetMapping
    public List<ShortUrlResponse> list(HttpServletRequest request) {
        return urlShorteningService.listUrls(getPublicBaseUrl(request));
    }

    @GetMapping("/{code}")
    public ShortUrlResponse getStats(@PathVariable String code, HttpServletRequest request) {
        return urlShorteningService.getStats(code, getPublicBaseUrl(request));
    }

    @DeleteMapping("/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String code) {
        urlShorteningService.delete(code);
    }

    private String getPublicBaseUrl(HttpServletRequest request) {
        String proto = firstHeaderValue(request, "X-Forwarded-Proto");
        String host = firstHeaderValue(request, "X-Forwarded-Host");

        if (proto == null) {
            proto = request.getScheme();
        }

        if (host == null) {
            host = request.getHeader("Host");
        }

        if (host == null) {
            int port = request.getServerPort();
            boolean defaultPort = ("http".equals(proto) && port == 80) || ("https".equals(proto) && port == 443);
            host = defaultPort ? request.getServerName() : request.getServerName() + ":" + port;
        }

        return proto + "://" + host;
    }

    private String firstHeaderValue(HttpServletRequest request, String headerName) {
        String value = request.getHeader(headerName);

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.split(",")[0].trim();
    }
}
