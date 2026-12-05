package org.chzz.market.domain.auction.service;

import static org.chzz.market.domain.auction.error.AuctionErrorCode.AUCTION_START_UNAVAILABLE;

import org.chzz.market.domain.auction.error.AuctionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AuctionStartAvailability {
    private final boolean paymentEnabled;

    public AuctionStartAvailability(@Value("${chzz.payment.enabled:true}") boolean paymentEnabled) {
        this.paymentEnabled = paymentEnabled;
    }

    public void requireAvailable() {
        if (!paymentEnabled) {
            throw new AuctionException(AUCTION_START_UNAVAILABLE);
        }
    }
}
