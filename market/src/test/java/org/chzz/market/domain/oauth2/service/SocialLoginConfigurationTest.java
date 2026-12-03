package org.chzz.market.domain.oauth2.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.chzz.market.domain.oauth2.repository.Oauth2RefreshTokenRepository;
import org.chzz.market.domain.user.entity.User.ProviderType;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.RestClient;

class SocialLoginConfigurationTest {
    private final ApplicationContextRunner context = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(PropertyPlaceholderAutoConfiguration.class))
            .withUserConfiguration(SocialLoginComponents.class)
            .withBean(RestClient.class, RestClient::create)
            .withBean(Oauth2RefreshTokenRepository.class, () -> mock(Oauth2RefreshTokenRepository.class))
            .withPropertyValues(
                    "spring.security.oauth2.client.provider.kakao.token-uri=https://kauth.kakao.com/oauth/token",
                    "spring.security.oauth2.client.registration.kakao.client-secret=test-secret",
                    "oauth2.kakao.rest-api-key=test-client");

    @Configuration(proxyBeanMethods = false)
    @Import({KakaoSocialLoginService.class, NaverSocialLoginService.class, SocialLoginServiceFactory.class})
    static class SocialLoginComponents {
    }

    @Test
    void 네이버를_끄면_네이버_자격_증명_없이_카카오_서비스를_등록한다() {
        context.withPropertyValues("chzz.oauth2.naver-enabled=false")
                .run(app -> {
                    assertThat(app).hasNotFailed()
                            .hasSingleBean(KakaoSocialLoginService.class)
                            .doesNotHaveBean(NaverSocialLoginService.class);
                    var providers = app.getBean(SocialLoginServiceFactory.class);
                    assertThat(providers.findService(ProviderType.KAKAO)).isPresent();
                    assertThat(providers.findService(ProviderType.NAVER)).isEmpty();
                });
    }

    @Test
    void 네이버를_끄지_않으면_기존_네이버_서비스를_등록한다() {
        context.withPropertyValues(
                        "spring.security.oauth2.client.provider.naver.token-uri=https://nid.naver.com/oauth2.0/token",
                        "spring.security.oauth2.client.registration.naver.client-id=test-client",
                        "spring.security.oauth2.client.registration.naver.client-secret=test-secret")
                .run(app -> {
                    assertThat(app).hasNotFailed()
                            .hasSingleBean(KakaoSocialLoginService.class)
                            .hasSingleBean(NaverSocialLoginService.class);
                });
    }
}
