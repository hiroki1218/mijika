package io.github.hiroki1218.mijika.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.hiroki1218.mijika.dto.AccessInfo;
import io.github.hiroki1218.mijika.dto.UserAgentInfo;
import io.github.hiroki1218.mijika.entity.AccessLog;
import io.github.hiroki1218.mijika.mapper.AccessLogMapper;
import io.github.hiroki1218.mijika.util.AcceptLanguageParser;
import io.github.hiroki1218.mijika.util.UserAgentParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

@ExtendWith(MockitoExtension.class)
class AccessLogServiceTest {

    @Mock
    private UserAgentParser userAgentParser;

    @Mock
    private AcceptLanguageParser acceptLanguageParser;

    @Mock
    private AccessLogMapper accessLogMapper;

    @InjectMocks
    private AccessLogService accessLogService;

    @Captor
    private ArgumentCaptor<AccessLog> accessLogCaptor;

    private AccessInfo accessInfo = new AccessInfo("referrer", "userAgent", "acceptLanguage");
    private Long linkId = 1L;

    @Test
    @DisplayName("ヘッダーの値と解析した結果を、対応する列に入れて登録する")
    void recordAccessSavesAllValues() {
        // Arrange
        when(userAgentParser.parse(accessInfo.userAgent())).thenReturn(
            new UserAgentInfo("browser", "os", "device")
        );
        when(acceptLanguageParser.parse(accessInfo.acceptLanguage())).thenReturn("ja");

        // Act
        accessLogService.recordAccess(linkId, accessInfo);

        // Assert
        verify(accessLogMapper).insert(accessLogCaptor.capture());
        AccessLog insertAccessLog = accessLogCaptor.getValue();

        assertThat(insertAccessLog.getLinkId()).isEqualTo(linkId);
        assertThat(insertAccessLog.getReferrer()).isEqualTo(accessInfo.referrer());
        assertThat(insertAccessLog.getUserAgent()).isEqualTo(accessInfo.userAgent());
        assertThat(insertAccessLog.getBrowser()).isEqualTo("browser");
        assertThat(insertAccessLog.getOs()).isEqualTo("os");
        assertThat(insertAccessLog.getDevice()).isEqualTo("device");
        assertThat(insertAccessLog.getLanguage()).isEqualTo("ja");
    }

    @Test
    @DisplayName("登録に失敗しても、例外を投げない")
    void recordAccessDoesNotThrowWhenInsertFails() {
        // Arrange
        when(userAgentParser.parse(accessInfo.userAgent())).thenReturn(
            new UserAgentInfo("browser", "os", "device")
        );

        doThrow(new DuplicateKeyException("")).when(accessLogMapper).insert(any(AccessLog.class));

        // Act & Assert
        assertThatCode(() ->
            accessLogService.recordAccess(linkId, accessInfo)
        ).doesNotThrowAnyException();
        verify(accessLogMapper).insert(any(AccessLog.class));
    }
}
