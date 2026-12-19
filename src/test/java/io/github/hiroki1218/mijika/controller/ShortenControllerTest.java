package io.github.hiroki1218.mijika.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import io.github.hiroki1218.mijika.entity.Link;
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

    @Test
    @DisplayName("GET / で入力画面（index）を返す")
    void showFormReturnsIndex() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
    }

    @Test
    @DisplayName("POST /shorten で短縮して、URLをフラッシュ属性に入れて / にリダイレクトする")
    void shortenRedirectsToFormWithUrls() throws Exception {
        // Arrange
        Link link = new Link();
        link.setShortCode("abc123");
        link.setStatsToken("abc12345abc12345abc12345abc12345");
        when(linkService.shorten("https://example.com")).thenReturn(link);

        // Act & Assert
        mockMvc
            .perform(post("/shorten").param("originalUrl", "https://example.com"))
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
}
