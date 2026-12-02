package org.chzz.repository.jpa.like;

import java.util.List;
import org.chzz.market.domain.like.entity.Like;
import org.chzz.market.domain.like.repository.LikeRepository;
import org.chzz.market.like.infrastructure.AuctionLikes;

final class JpaAuctionLikes implements AuctionLikes {
    private final LikeRepository repository;

    JpaAuctionLikes(LikeRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Long> findUserIdsByAuctionId(Long auctionId) {
        return repository.findByAuctionId(auctionId).stream().map(Like::getUserId).toList();
    }

    @Override
    public boolean removeIfPresent(Long userId, Long auctionId) {
        var like = repository.findByUserIdAndAuctionId(userId, auctionId);
        like.ifPresent(repository::delete);
        return like.isPresent();
    }

    @Override
    public void add(Long userId, Long auctionId) {
        repository.save(Like.builder().userId(userId).auctionId(auctionId).build());
    }
}
