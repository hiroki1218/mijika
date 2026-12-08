package io.github.hiroki1218.mijika.mapper;

import io.github.hiroki1218.mijika.entity.Link;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LinkMapper {
    Optional<Link> findByShortCode(String shortCode);

    Optional<Link> findByStatsToken(String statsToken);

    void insert(Link link);
}
