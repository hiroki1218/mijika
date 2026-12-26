package io.github.hiroki1218.mijika.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hiroki1218.mijika.entity.AccessLog;
import io.github.hiroki1218.mijika.entity.Link;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@MybatisTest
@Testcontainers
class AccessLogMapperTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private LinkMapper linkMapper;

    @Autowired
    private AccessLogMapper accessLogMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("アクセス情報をそれぞれの列に登録する")
    void insertSavesAllColumns() {
        // Arrange
        Link link = new Link();
        link.setOriginalUrl("https://test");
        link.setShortCode("a".repeat(6));
        link.setStatsToken("a".repeat(32));

        linkMapper.insert(link);

        AccessLog accessLog = new AccessLog();
        accessLog.setLinkId(link.getId());
        accessLog.setReferrer("referrer");
        accessLog.setUserAgent("userAgent");
        accessLog.setBrowser("browser");
        accessLog.setOs("os");
        accessLog.setDevice("device");
        accessLog.setLanguage("language");

        // Act
        accessLogMapper.insert(accessLog);

        // Assert
        Map<String, Object> result = jdbcTemplate.queryForMap(
            "SELECT * FROM access_logs WHERE link_id=?",
            link.getId()
        );

        assertThat(result.get("link_id")).isEqualTo(accessLog.getLinkId());
        assertThat(result.get("referrer")).isEqualTo(accessLog.getReferrer());
        assertThat(result.get("user_agent")).isEqualTo(accessLog.getUserAgent());
        assertThat(result.get("browser")).isEqualTo(accessLog.getBrowser());
        assertThat(result.get("os")).isEqualTo(accessLog.getOs());
        assertThat(result.get("device")).isEqualTo(accessLog.getDevice());
        assertThat(result.get("language")).isEqualTo(accessLog.getLanguage());
    }

    @Test
    @DisplayName("アクセス情報が送られてこない場合、分からない列をNULLで登録する")
    void insertSavesNullAWhenInfoIsMissing() {
        // Arrange
        Link link = new Link();
        link.setOriginalUrl("https://test");
        link.setShortCode("a".repeat(6));
        link.setStatsToken("a".repeat(32));

        linkMapper.insert(link);

        AccessLog accessLog = new AccessLog();
        accessLog.setLinkId(link.getId());

        // Act
        accessLogMapper.insert(accessLog);

        // Assert
        Map<String, Object> result = jdbcTemplate.queryForMap(
            "SELECT * FROM access_logs WHERE link_id=?",
            link.getId()
        );

        assertThat(result.get("referrer")).isNull();
        assertThat(result.get("user_agent")).isNull();
        assertThat(result.get("browser")).isNull();
        assertThat(result.get("os")).isNull();
        assertThat(result.get("device")).isNull();
        assertThat(result.get("language")).isNull();
    }
}
