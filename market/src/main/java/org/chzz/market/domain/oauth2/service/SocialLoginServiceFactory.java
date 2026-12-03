package org.chzz.market.domain.oauth2.service;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.chzz.market.domain.user.entity.User.ProviderType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "chzz.oauth2", name = "enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class SocialLoginServiceFactory {
    private final KakaoSocialLoginService kakaoSocialLoginService;
    private final Optional<NaverSocialLoginService> naverSocialLoginService;

    public Optional<? extends SocialLoginService> findService(ProviderType providerType) {
        return switch (providerType) {
            case KAKAO -> Optional.of(kakaoSocialLoginService);
            case NAVER -> naverSocialLoginService;
        };
    }
}
