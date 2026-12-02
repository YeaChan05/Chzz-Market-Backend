package org.chzz.market.domain.like.service;

import static org.chzz.market.domain.auction.error.AuctionErrorCode.AUCTION_NOT_FOUND;

import lombok.RequiredArgsConstructor;
import org.chzz.market.common.aop.redisrock.DistributedLock;
import org.chzz.market.domain.auction.error.AuctionException;
import org.chzz.market.domain.auction.repository.AuctionRepository;
import org.chzz.market.like.infrastructure.AuctionLikes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeUpdateService {
    private final AuctionRepository auctionRepository;
    private final AuctionLikes auctionLikes;

    @DistributedLock(key = "'like:' + #userId + ':' + #auctionId")
    public void updateLike(Long userId, Long auctionId) {
        // 락 획득 후 트랜잭션 시작
        handleLikeTransaction(userId, auctionId);
    }

    @Transactional
    public void handleLikeTransaction(Long userId, Long auctionId) {
        auctionRepository.findById(auctionId)
                .orElseThrow(() -> new AuctionException(AUCTION_NOT_FOUND));

        if (auctionLikes.removeIfPresent(userId, auctionId)) {
            auctionRepository.decrementLikeCount(auctionId);
        } else {
            auctionLikes.add(userId, auctionId);
            auctionRepository.incrementLikeCount(auctionId);
        }
    }
}
