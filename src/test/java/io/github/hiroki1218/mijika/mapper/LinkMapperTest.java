package io.github.hiroki1218.mijika.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.hiroki1218.mijika.entity.Link;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@MybatisTest
@Testcontainers
class LinkMapperTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private LinkMapper linkMapper;

    @Test
    @DisplayName("登録するとidが採番される")
    void insertAssignsId() {
        Link link = new Link();
        link.setOriginalUrl("https://example.com");
        link.setShortCode("abc123");
        link.setStatsToken("12345678901234567890123456789012");

        linkMapper.insert(link);

        assertThat(link.getId()).isNotNull();
    }

    @Test
    @DisplayName("短縮コードで登録したLinkを探せる")
    void findByShortCodeReturnsLink() {
        Link link = new Link();
        link.setOriginalUrl("https://example.com");
        link.setShortCode("abc123");
        link.setStatsToken("12345678901234567890123456789012");
        linkMapper.insert(link);
        Optional<Link> result = linkMapper.findByShortCode("abc123");
        assertThat(result).isPresent();
        Link found = result.get();
        assertThat(found.getOriginalUrl()).isEqualTo("https://example.com");
        assertThat(found.getShortCode()).isEqualTo("abc123");
        assertThat(found.getStatsToken()).isEqualTo("12345678901234567890123456789012");
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("解析用トークンで登録したLinkを探せる")
    void findByStatsTokenReturnsLink() {
        Link link = new Link();
        link.setOriginalUrl("https://example.com");
        link.setShortCode("abc123");
        link.setStatsToken("12345678901234567890123456789012");
        linkMapper.insert(link);
        Optional<Link> result = linkMapper.findByStatsToken("12345678901234567890123456789012");
        assertThat(result).isPresent();
        Link found = result.get();
        assertThat(found.getOriginalUrl()).isEqualTo("https://example.com");
        assertThat(found.getShortCode()).isEqualTo("abc123");
        assertThat(found.getStatsToken()).isEqualTo("12345678901234567890123456789012");
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("存在しない短縮コードで探すと空のOptionalが返る")
    void findByShortCodeReturnsEmptyWhenNotFound() {
        Link link = new Link();
        link.setOriginalUrl("https://example.com");
        link.setShortCode("abc123");
        link.setStatsToken("12345678901234567890123456789012");
        linkMapper.insert(link);
        Optional<Link> result = linkMapper.findByShortCode("zzzzzz");
        assertThat(result).isEmpty();
    }
}
