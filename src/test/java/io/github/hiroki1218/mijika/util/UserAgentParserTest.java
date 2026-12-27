package io.github.hiroki1218.mijika.util;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hiroki1218.mijika.dto.UserAgentInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UserAgentParserTest {

    // Arrange
    private static final UserAgentParser parser = new UserAgentParser();

    @Test
    @DisplayName("User-Agentがnullならブラウザ・OS・端末は全てnullになる")
    void returnsNullsWhenUserAgentIsNull() {
        // Act
        UserAgentInfo result = parser.parse(null);

        // Assert
        assertThat(result.browser()).isNull();
        assertThat(result.os()).isNull();
        assertThat(result.device()).isNull();
    }

    @Test
    @DisplayName("PCのUser-Agentから、ブラウザ・OS・端末を取り出せる")
    void parsesDesktopUserAgent() {
        // Arrange
        String userAgent =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36";

        // Act
        UserAgentInfo result = parser.parse(userAgent);

        // Assert
        assertThat(result.browser()).isEqualTo("Chrome");
        assertThat(result.os()).isEqualTo("Mac OS");
        assertThat(result.device()).isEqualTo("Desktop");
    }

    @Test
    @DisplayName("スマホのUser-Agentから、ブラウザ・OS・端末を取り出せる")
    void parsesPhoneUserAgent() {
        // Arrange
        String userAgent =
            "Mozilla/5.0 (iPhone; CPU iPhone OS 18_7 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/26.0.1 Mobile/15E148 Safari/604.1";

        // Act
        UserAgentInfo result = parser.parse(userAgent);

        // Assert
        assertThat(result.browser()).isEqualTo("Safari");
        assertThat(result.os()).isEqualTo("iOS");
        assertThat(result.device()).isEqualTo("Phone");
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "Twitterbot/1.0",
            "Slackbot 1.0 (+https://api.slack.com/robots)",
            "facebookexternalhit/1.1;line-poker/1.0",
        }
    )
    @DisplayName("ロボットのUser-Agentなら、端末はRobotになる")
    void parsesRobotUserAgent(String userAgent) {
        // Act
        UserAgentInfo result = parser.parse(userAgent);

        // Assert
        assertThat(result.device()).isEqualTo("Robot");
    }
}
