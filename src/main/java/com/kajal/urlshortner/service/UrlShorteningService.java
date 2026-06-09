package com.kajal.urlshortner.service;

import com.kajal.urlshortner.config.ShortUrlProperties;
import com.kajal.urlshortner.dto.CreateShortUrlRequest;
import com.kajal.urlshortner.dto.ShortUrlResponse;
import com.kajal.urlshortner.entity.ShortUrl;
import com.kajal.urlshortner.exception.AliasAlreadyExistsException;
import com.kajal.urlshortner.exception.InvalidUrlException;
import com.kajal.urlshortner.exception.ShortCodeGenerationException;
import com.kajal.urlshortner.exception.ShortUrlNotFoundException;
import com.kajal.urlshortner.repository.ShortUrlRepository;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UrlShorteningService {

    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ShortUrlRepository shortUrlRepository;
    private final ShortUrlProperties properties;

    public UrlShorteningService(ShortUrlRepository shortUrlRepository, ShortUrlProperties properties) {
        this.shortUrlRepository = shortUrlRepository;
        this.properties = properties;
    }

    @Transactional
    public ShortUrlResponse createShortUrl(CreateShortUrlRequest request) {
        return createShortUrl(request, properties.getBaseUrl());
    }

    @Transactional
    public ShortUrlResponse createShortUrl(CreateShortUrlRequest request, String publicBaseUrl) {
        String normalizedUrl = normalizeAndValidate(request.getLongUrl());
        String code = chooseCode(request.getCustomAlias());

        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setCode(code);
        shortUrl.setLongUrl(normalizedUrl);

        return toResponse(shortUrlRepository.save(shortUrl), publicBaseUrl);
    }

    @Transactional(readOnly = true)
    public List<ShortUrlResponse> listUrls() {
        return listUrls(properties.getBaseUrl());
    }

    @Transactional(readOnly = true)
    public List<ShortUrlResponse> listUrls(String publicBaseUrl) {
        return shortUrlRepository.findAll()
            .stream()
            .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
            .map(shortUrl -> toResponse(shortUrl, publicBaseUrl))
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ShortUrlResponse getStats(String code) {
        return getStats(code, properties.getBaseUrl());
    }

    @Transactional(readOnly = true)
    public ShortUrlResponse getStats(String code, String publicBaseUrl) {
        ShortUrl shortUrl = findByCode(code);
        return toResponse(shortUrl, publicBaseUrl);
    }

    @Transactional
    public String resolveRedirect(String code) {
        ShortUrl shortUrl = findByCode(code);
        shortUrl.incrementClicks();
        return shortUrl.getLongUrl();
    }

    @Transactional
    public void delete(String code) {
        ShortUrl shortUrl = findByCode(code);
        shortUrlRepository.delete(shortUrl);
    }

    private String chooseCode(String customAlias) {
        if (StringUtils.hasText(customAlias)) {
            String alias = customAlias.trim();
            if (shortUrlRepository.existsByCode(alias)) {
                throw new AliasAlreadyExistsException(alias);
            }
            return alias;
        }

        return generateUniqueCode();
    }

    private String generateUniqueCode() {
        for (int attempt = 0; attempt < properties.getMaxGenerationAttempts(); attempt += 1) {
            String code = generateCode(properties.getCodeLength());
            if (!shortUrlRepository.existsByCode(code)) {
                return code;
            }
        }

        throw new ShortCodeGenerationException();
    }

    private String generateCode(int length) {
        StringBuilder code = new StringBuilder(length);

        for (int index = 0; index < length; index += 1) {
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }

        return code.toString();
    }

    private ShortUrl findByCode(String code) {
        return shortUrlRepository.findByCode(code)
            .orElseThrow(() -> new ShortUrlNotFoundException(code));
    }

    private String normalizeAndValidate(String value) {
        try {
            URI uri = new URI(value.trim());
            String scheme = uri.getScheme();

            if (scheme == null || uri.getHost() == null) {
                throw new InvalidUrlException("Long URL must be a valid absolute URL.");
            }

            String normalizedScheme = scheme.toLowerCase(Locale.ROOT);
            if (!"http".equals(normalizedScheme) && !"https".equals(normalizedScheme)) {
                throw new InvalidUrlException("Only http and https URLs are supported.");
            }

            return uri.normalize().toString();
        } catch (URISyntaxException | NullPointerException exception) {
            throw new InvalidUrlException("Long URL must be a valid absolute URL.");
        }
    }

    private ShortUrlResponse toResponse(ShortUrl shortUrl, String publicBaseUrl) {
        String baseUrl = publicBaseUrl.replaceAll("/$", "");
        return new ShortUrlResponse(
            shortUrl.getCode(),
            shortUrl.getLongUrl(),
            baseUrl + "/" + shortUrl.getCode(),
            shortUrl.getClicks(),
            shortUrl.getCreatedAt(),
            shortUrl.getUpdatedAt(),
            shortUrl.getLastAccessedAt()
        );
    }
}
