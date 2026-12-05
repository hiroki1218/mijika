package io.github.hiroki1218.mijika.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RandomBase62GeneratorTest {

    // Arrange
    private final RandomBase62Generator generator = new RandomBase62Generator();

    @ParameterizedTest
    @ValueSource(ints = { 1, 6, 32 })
    @DisplayName("指定した長さの文字列を返す")
    void returnsStringOfGivenLength(int length) {
        // Act
        String result = generator.generate(length);
        // Assert
        assertThat(result).hasSize(length);
    }

    @Test
    @DisplayName("Base62の文字だけでできている")
    void containsOnlyBase62Characters() {
        // Act
        String result = generator.generate(10000);
        // Assert
        assertThat(result).matches("[a-zA-Z0-9]+");
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0 })
    @DisplayName("1未満の長さを渡すと例外を投げる")
    void throwsExceptionWhenLengthIsLessThanOne(int length) {
        // Act & Assert
        assertThatThrownBy(() -> generator.generate(length)).isInstanceOf(
            IllegalArgumentException.class
        );
    }
}
