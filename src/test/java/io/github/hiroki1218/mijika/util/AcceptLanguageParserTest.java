package io.github.hiroki1218.mijika.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AcceptLanguageParserTest {

    // Arrange
    private static final AcceptLanguageParser parser = new AcceptLanguageParser();

    @Test
    @DisplayName("Accept-Languageがnullなら、nullを返す")
    void returnsNullWhenHeaderIsNull() {
        // Arrange
        String acceptLanguage = null;

        // Act
        String result = parser.parse(acceptLanguage);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("優先度がいちばん高い言語を返す")
    void returnsLanguageWithHighestPriority() {
        // Arrange
        String acceptLanguage = "en;q=0.8,ja";

        // Act
        String result = parser.parse(acceptLanguage);

        // Assert
        assertThat(result).isEqualTo("ja");
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "ja;q=abc" })
    @DisplayName("解析できない文字列なら、nullを返す")
    void returnsNullWhenHeaderIsUnreadable(String acceptLanguage) {
        // Act
        String result = parser.parse(acceptLanguage);

        // Assert
        assertThat(result).isNull();
    }
}
