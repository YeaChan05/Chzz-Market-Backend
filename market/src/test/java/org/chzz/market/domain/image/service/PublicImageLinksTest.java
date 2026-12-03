package org.chzz.market.domain.image.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PublicImageLinksTest {
    @Test
    void 한글과_예약_문자가_있는_파일을_공개_URL과_객체_키_사이에서_변환한다() {
        String baseUrl = "/media/";
        String key = "profile/8ddb878c-2ee7-48a7-af28-912326beb275/사진 #1?%.png";

        String publicUrl = PublicImageLinks.create(baseUrl, key);

        assertThat(publicUrl)
                .isEqualTo("/media/profile/8ddb878c-2ee7-48a7-af28-912326beb275/%EC%82%AC%EC%A7%84%20%231%3F%25.png");
        assertThat(PublicImageLinks.objectKey(baseUrl, publicUrl)).isEqualTo(key);
    }
}
