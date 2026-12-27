package io.github.hiroki1218.mijika.util;

import io.github.hiroki1218.mijika.dto.UserAgentInfo;
import nl.basjes.parse.useragent.UserAgent;
import nl.basjes.parse.useragent.UserAgentAnalyzer;
import org.springframework.stereotype.Component;

/**
 * User-Agentの文字列から、ブラウザ・OS・端末の種類を取り出す
 *
 * <p>解析ライブラリ（Yauaa）を使うのは、このクラスの中だけにする。
 * ライブラリを替えるときに、ほかのクラスを直さなくて済むようにするため。
 */
@Component
public class UserAgentParser {

    // 準備に時間がかかり、メモリも多く使うため、1つだけ作って使い回す
    private final UserAgentAnalyzer analyzer = UserAgentAnalyzer.newBuilder()
        .hideMatcherLoadStats()
        .withField(UserAgent.AGENT_NAME)
        .withField(UserAgent.OPERATING_SYSTEM_NAME)
        .withField(UserAgent.DEVICE_CLASS)
        .immediateInitialization()
        .build();

    /**
     * User-Agentを解析する
     *
     * @param userAgent 解析するUser-Agentの文字列（送られてこなかったときはnull）
     * @return 解析した結果。userAgentがnullのときは、3つの値がすべてnullのUserAgentInfo
     */
    public UserAgentInfo parse(String userAgent) {
        if (userAgent == null) {
            return new UserAgentInfo(null, null, null);
        }

        UserAgent result = analyzer.parse(userAgent);
        return new UserAgentInfo(
            result.getValue(UserAgent.AGENT_NAME),
            result.getValue(UserAgent.OPERATING_SYSTEM_NAME),
            result.getValue(UserAgent.DEVICE_CLASS)
        );
    }
}
