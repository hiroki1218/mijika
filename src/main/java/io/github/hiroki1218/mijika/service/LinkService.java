package io.github.hiroki1218.mijika.service;

import io.github.hiroki1218.mijika.entity.Link;
import io.github.hiroki1218.mijika.exception.LinkNotFoundException;
import io.github.hiroki1218.mijika.mapper.LinkMapper;
import io.github.hiroki1218.mijika.util.RandomBase62Generator;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class LinkService {

    // 短縮URLの末尾に付けるコードの文字数
    private static final int SHORT_CODE_LENGTH = 6;
    // 解析用URLの末尾に付けるトークンの文字数
    private static final int STATS_TOKEN_LENGTH = 32;
    // コードが重複したときの作り直しを含めた、登録を試す最大回数
    private static final int MAX_ATTEMPTS = 3;

    private final LinkMapper linkMapper;
    private final RandomBase62Generator generator;

    public LinkService(LinkMapper linkMapper, RandomBase62Generator generator) {
        this.linkMapper = linkMapper;
        this.generator = generator;
    }

    public Link shorten(String originalUrl) {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            Link link = new Link();
            link.setOriginalUrl(originalUrl);
            link.setShortCode(generator.generate(SHORT_CODE_LENGTH));
            link.setStatsToken(generator.generate(STATS_TOKEN_LENGTH));

            try {
                linkMapper.insert(link);
                return link;
            } catch (DuplicateKeyException e) {
                // 短縮コードが重複したので、次の回で作り直す
            }
        }
        throw new IllegalStateException(
            "短縮コードの生成が" + MAX_ATTEMPTS + "回連続で重複しました"
        );
    }

    public String getOriginalUrl(String shortCode) {
        return linkMapper
            .findByShortCode(shortCode)
            .orElseThrow(() -> new LinkNotFoundException(shortCode))
            .getOriginalUrl();
    }
}
