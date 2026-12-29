package io.github.hiroki1218.mijika.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.hiroki1218.mijika.entity.Link;
import io.github.hiroki1218.mijika.exception.LinkNotFoundException;
import io.github.hiroki1218.mijika.mapper.LinkMapper;
import io.github.hiroki1218.mijika.util.RandomBase62Generator;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private LinkMapper linkMapper;

    @Mock
    private RandomBase62Generator generator;

    @InjectMocks
    private LinkService linkService;

    @Test
    @DisplayName("1回目で登録できたら、URL・コード・トークンが入ったLinkを返す")
    void shortenReturnsLinkWhenFirstAttemptSucceeds() {
        // Arrange
        when(generator.generate(6)).thenReturn("abc123");
        when(generator.generate(32)).thenReturn("12345678901234567890123456789012");

        // Act
        Link result = linkService.shorten("https://example.com");

        // Assert
        assertThat(result.getOriginalUrl()).isEqualTo("https://example.com");
        assertThat(result.getShortCode()).isEqualTo("abc123");
        assertThat(result.getStatsToken()).isEqualTo("12345678901234567890123456789012");
        verify(linkMapper).insert(result);
    }

    @Test
    @DisplayName("1回目で短縮コードが重複したら、作り直した2回目のコードで登録する")
    void shortenRetriesWhenShortCodeIsDuplicated() {
        // Arrange
        when(generator.generate(6)).thenReturn("aaaaaa", "bbbbbb");
        when(generator.generate(32)).thenReturn("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        doThrow(new DuplicateKeyException("短縮コードを重複して生成"))
            .doNothing()
            .when(linkMapper)
            .insert(any(Link.class));

        // Act
        Link result = linkService.shorten("https://example.com");

        // Assert
        assertThat(result.getShortCode()).isEqualTo("bbbbbb");
        verify(linkMapper, times(2)).insert(any(Link.class));
    }

    @Test
    @DisplayName("3回とも短縮コードが重複したら、IllegalStateExceptionを投げる")
    void shortenThrowsExceptionWhenShortCodeIsDuplicatedThreeTimes() {
        // Arrange
        when(generator.generate(6)).thenReturn("aaaaaa");
        when(generator.generate(32)).thenReturn("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        doThrow(new DuplicateKeyException("短縮コードを重複して生成"))
            .when(linkMapper)
            .insert(any(Link.class));

        // Act & Assert
        assertThatThrownBy(() -> linkService.shorten("https://example.com")).isInstanceOf(
            IllegalStateException.class
        );
        verify(linkMapper, times(3)).insert(any(Link.class));
    }

    @Test
    @DisplayName("短縮コードが見つかったら、元のURLを返す")
    void getOriginalUrlReturnsOriginalUrl() {
        // Arrange
        Link link = new Link();
        link.setOriginalUrl("https://example.com");
        when(linkMapper.findByShortCode("abc123")).thenReturn(Optional.of(link));

        // Act
        String result = linkService.getLink("abc123").getOriginalUrl();

        // Assert
        assertThat(result).isEqualTo("https://example.com");
    }

    @Test
    @DisplayName("短縮コードが見つからなければ、LinkNotFoundExceptionを投げる")
    void getOriginalUrlThrowsWhenNotFound() {
        // Arrange
        when(linkMapper.findByShortCode("abc123")).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> linkService.getLink("abc123")).isInstanceOf(
            LinkNotFoundException.class
        );
    }
}
