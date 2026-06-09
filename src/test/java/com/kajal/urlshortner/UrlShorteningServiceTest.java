package com.kajal.urlshortner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.kajal.urlshortner.dto.CreateShortUrlRequest;
import com.kajal.urlshortner.dto.ShortUrlResponse;
import com.kajal.urlshortner.exception.AliasAlreadyExistsException;
import com.kajal.urlshortner.exception.InvalidUrlException;
import com.kajal.urlshortner.repository.ShortUrlRepository;
import com.kajal.urlshortner.service.UrlShorteningService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class UrlShorteningServiceTest {

    @Autowired
    private UrlShorteningService urlShorteningService;

    @Autowired
    private ShortUrlRepository shortUrlRepository;

    @Test
    void createsShortUrlWithCustomAlias() {
        shortUrlRepository.deleteAll();
        CreateShortUrlRequest request = request("https://example.com/articles/spring", "spring");

        ShortUrlResponse response = urlShorteningService.createShortUrl(request);

        assertThat(response.getCode()).isEqualTo("spring");
        assertThat(response.getShortUrl()).isEqualTo("http://localhost:8080/spring");
        assertThat(response.getClicks()).isZero();
    }

    @Test
    void rejectsDuplicateCustomAlias() {
        shortUrlRepository.deleteAll();
        urlShorteningService.createShortUrl(request("https://example.com/one", "same"));

        assertThatThrownBy(() -> urlShorteningService.createShortUrl(request("https://example.com/two", "same")))
            .isInstanceOf(AliasAlreadyExistsException.class);
    }

    @Test
    void rejectsNonHttpUrl() {
        shortUrlRepository.deleteAll();

        assertThatThrownBy(() -> urlShorteningService.createShortUrl(request("ftp://example.com/file", null)))
            .isInstanceOf(InvalidUrlException.class);
    }

    @Test
    void redirectIncrementsClickCount() {
        shortUrlRepository.deleteAll();
        urlShorteningService.createShortUrl(request("https://example.com/target", "go"));

        String target = urlShorteningService.resolveRedirect("go");
        ShortUrlResponse stats = urlShorteningService.getStats("go");

        assertThat(target).isEqualTo("https://example.com/target");
        assertThat(stats.getClicks()).isEqualTo(1);
        assertThat(stats.getLastAccessedAt()).isNotNull();
    }

    private CreateShortUrlRequest request(String longUrl, String customAlias) {
        CreateShortUrlRequest request = new CreateShortUrlRequest();
        request.setLongUrl(longUrl);
        request.setCustomAlias(customAlias);
        return request;
    }
}
