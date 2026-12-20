package io.github.hiroki1218.mijika.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ShortenForm {

    @NotBlank(message = "URLを入力してください")
    @Size(max = 2048, message = "2048文字以内で入力してください")
    @Pattern(regexp = "^https?://[^\\s/]+[^\\s]*$", message = "有効なURLを入力してください")
    private String originalUrl;

    public String getOriginalUrl() {
        return this.originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }
}
