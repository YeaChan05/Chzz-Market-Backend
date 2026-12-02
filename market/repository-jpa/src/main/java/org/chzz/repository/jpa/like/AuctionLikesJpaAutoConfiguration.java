package org.chzz.repository.jpa.like;

import org.chzz.market.domain.like.repository.LikeRepository;
import org.chzz.market.like.infrastructure.AuctionLikes;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(after = JpaRepositoriesAutoConfiguration.class)
public class AuctionLikesJpaAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(AuctionLikes.class)
    AuctionLikes auctionLikes(LikeRepository repository) {
        return new JpaAuctionLikes(repository);
    }
}
