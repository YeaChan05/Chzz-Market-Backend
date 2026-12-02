package org.chzz.market.like.infrastructure;

import java.util.List;

public interface AuctionLikes {
    List<Long> findUserIdsByAuctionId(Long auctionId);

    boolean removeIfPresent(Long userId, Long auctionId);

    void add(Long userId, Long auctionId);
}
