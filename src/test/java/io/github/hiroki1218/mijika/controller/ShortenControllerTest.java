package io.github.hiroki1218.mijika.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import io.github.hiroki1218.mijika.entity.Link;
import io.github.hiroki1218.mijika.exception.LinkNotFoundException;
import io.github.hiroki1218.mijika.service.AccessLogService;
import io.github.hiroki1218.mijika.service.LinkService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ShortenController.class)
class ShortenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LinkService linkService;

    @MockitoBean
    private AccessLogService accessLogService;

    @Test
    @DisplayName("GET / で入力画面（index）を返す")
    void showFormReturnsIndex() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
    }

    @Test
    @DisplayName("POST 「/」で短縮して、URLをフラッシュ属性に入れて / にリダイレクトする")
    void shortenRedirectsToFormWithUrls() throws Exception {
        // Arrange
        Link link = new Link();
        link.setShortCode("abc123");
        link.setStatsToken("abc12345abc12345abc12345abc12345");
        when(linkService.shorten("https://example.com")).thenReturn(link);

        // Act & Assert
        mockMvc
            .perform(post("/").param("originalUrl", "https://example.com"))
            .andExpect(status().isFound())
            .andExpect(redirectedUrl("/"))
            .andExpect(flash().attribute("originalUrl", "https://example.com"))
            .andExpect(flash().attribute("shortUrl", "http://localhost:8080/abc123"))
            .andExpect(
                flash().attribute(
                    "statsUrl",
                    "http://localhost:8080/stats/abc12345abc12345abc12345abc12345"
                )
            );
    }

    @Test
    @DisplayName("空のURLを送ると、登録せずに入力画面にエラーを出す")
    void shortenWithBlankUrlReturnsFormWithError() throws Exception {
        // Act & Assert
        mockMvc
            .perform(post("/").param("originalUrl", ""))
            .andExpect(status().isOk())
            .andExpect(view().name("index"))
            .andExpect(
                model().attributeHasFieldErrorCode("shortenForm", "originalUrl", "NotBlank")
            );

        // Assert
        verify(linkService, never()).shorten(any());
    }

    @Test
    @DisplayName("URLの形式ではない文字列を送ると、登録せずに入力画面にエラーを出す")
    void shortenWithNonUrlReturnsFormWithError() throws Exception {
        // Act & Assert
        mockMvc
            .perform(post("/").param("originalUrl", "abc"))
            .andExpect(status().isOk())
            .andExpect(view().name("index"))
            .andExpect(model().attributeHasFieldErrorCode("shortenForm", "originalUrl", "Pattern"));

        // Assert
        verify(linkService, never()).shorten(any());
    }

    @Test
    @DisplayName("「//」がないURLを送ると、登録せずに入力画面にエラーを出す")
    void shortenWithoutDoubleSlashReturnsFormWithError() throws Exception {
        // Act & Assert
        mockMvc
            .perform(post("/").param("originalUrl", "https:example.com"))
            .andExpect(status().isOk())
            .andExpect(view().name("index"))
            .andExpect(model().attributeHasFieldErrorCode("shortenForm", "originalUrl", "Pattern"));

        // Assert
        verify(linkService, never()).shorten(any());
    }

    @Test
    @DisplayName("2049文字のURLを送ると、登録せずに入力画面にエラーを出す")
    void shortenWithTooLongUrlReturnsFormWithError() throws Exception {
        // Arrange
        String prefix = "https://";
        String tooLongUrl = prefix.concat("a".repeat(2049 - prefix.length()));

        // Act & Assert
        mockMvc
            .perform(post("/").param("originalUrl", tooLongUrl))
            .andExpect(status().isOk())
            .andExpect(view().name("index"))
            .andExpect(model().attributeHasFieldErrorCode("shortenForm", "originalUrl", "Size"));

        // Assert
        verify(linkService, never()).shorten(any());
    }

    @Test
    @DisplayName("2048文字のURLは、短縮して / にリダイレクトする")
    void shortenWithMaxLengthUrlRedirectsToForm() throws Exception {
        // Arrange
        String prefix = "https://";
        String maxLengthUrl = prefix.concat("a".repeat(2048 - prefix.length()));
        Link link = new Link();
        link.setShortCode("a".repeat(6));
        link.setStatsToken("a".repeat(32));
        when(linkService.shorten(maxLengthUrl)).thenReturn(link);

        // Act & Assert
        mockMvc
            .perform(post("/").param("originalUrl", maxLengthUrl))
            .andExpect(status().isFound())
            .andExpect(redirectedUrl("/"))
            .andExpect(flash().attribute("originalUrl", maxLengthUrl));
    }

    @Test
    @DisplayName("短縮コードがあれば、元のURLへ302で転送する")
    void redirectToOriginalUrl() throws Exception {
        // Arrange
        Link link = new Link();
        link.setOriginalUrl("https://example.com");
        when(linkService.getLink("abc123")).thenReturn(link);

        // Act & Assert
        mockMvc
            .perform(get("/abc123"))
            .andExpect(status().isFound())
            .andExpect(redirectedUrl("https://example.com"));
    }

    @Test
    @DisplayName("短縮コードがDBに存在しない場合、error/link-not-foundを開く")
    void redirectWithUnknownCodeReturnsNotFound() throws Exception {
        // Arrange
        String shortCode = "abc123";
        doThrow(new LinkNotFoundException(shortCode)).when(linkService).getLink(shortCode);

        // Act & Assert
        mockMvc
            .perform(get("/" + shortCode))
            .andExpect(status().isNotFound())
            .andExpect(view().name("error/link-not-found"));
    }

    @Test
    @DisplayName("短縮コードの形でないURLを開いたら、転送の処理に移らない")
    void redirectIgnoresInvalidCodeFormat() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/1234567")).andExpect(status().isNotFound());

        // Assert
        verify(linkService, never()).getLink(any());
    }
}
