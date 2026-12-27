package io.github.hiroki1218.mijika.util;

import java.util.List;
import java.util.Locale.LanguageRange;
import org.springframework.stereotype.Component;

/**
 * Accept-Languageの文字列から、優先度がいちばん高い言語を1つ取り出す
 */
@Component
public class AcceptLanguageParser {

    /**
     * Accept-Languageを解析する
     *
     * @param acceptLanguage 解析するAccept-Languageの文字列（送られてこなかったときはnull）
     * @return 優先度がいちばん高い言語（小文字）。送られてこなかったときと、読めない文字列のときはnull
     */
    public String parse(String acceptLanguage) {
        if (acceptLanguage == null) {
            return null;
        }

        try {
            List<LanguageRange> result = LanguageRange.parse(acceptLanguage);
            return result.getFirst().getRange();
        } catch (IllegalArgumentException e) {
            // 読めない文字列でも、ほかの情報は記録できるように、言語だけ不明にする
            return null;
        }
    }
}
