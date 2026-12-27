package io.github.hiroki1218.mijika.service;

import io.github.hiroki1218.mijika.dto.AccessInfo;
import io.github.hiroki1218.mijika.dto.UserAgentInfo;
import io.github.hiroki1218.mijika.entity.AccessLog;
import io.github.hiroki1218.mijika.mapper.AccessLogMapper;
import io.github.hiroki1218.mijika.util.AcceptLanguageParser;
import io.github.hiroki1218.mijika.util.UserAgentParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 短縮URLが開かれたことを、アクセスログとして記録する
 */
@Service
public class AccessLogService {

    private final UserAgentParser userAgentParser;
    private final AcceptLanguageParser acceptLanguageParser;
    private final AccessLogMapper accessLogMapper;
    private static final Logger log = LoggerFactory.getLogger(AccessLogService.class);

    public AccessLogService(
        UserAgentParser userAgentParser,
        AcceptLanguageParser acceptLanguageParser,
        AccessLogMapper accessLogMapper
    ) {
        this.userAgentParser = userAgentParser;
        this.acceptLanguageParser = acceptLanguageParser;
        this.accessLogMapper = accessLogMapper;
    }

    /**
     * アクセスを1件記録する
     *
     * <p>ヘッダーを解析し、元の値と解析した結果をaccess_logsに1行登録する。
     *
     * @param linkId 開かれた短縮URLのid（linksテーブルのid）
     * @param accessInfo ブラウザから届いたヘッダーの値
     */
    public void recordAccess(Long linkId, AccessInfo accessInfo) {
        try {
            AccessLog accessLog = new AccessLog();
            UserAgentInfo userAgentInfo = userAgentParser.parse(accessInfo.userAgent());
            String language = acceptLanguageParser.parse(accessInfo.acceptLanguage());

            accessLog.setLinkId(linkId);
            accessLog.setReferrer(accessInfo.referrer());
            accessLog.setUserAgent(accessInfo.userAgent());
            accessLog.setBrowser(userAgentInfo.browser());
            accessLog.setOs(userAgentInfo.os());
            accessLog.setDevice(userAgentInfo.device());
            accessLog.setLanguage(language);

            accessLogMapper.insert(accessLog);
        } catch (Exception e) {
            log.error("アクセス解析の記録に失敗しました: linkId={}", linkId, e);
        }
    }
}
