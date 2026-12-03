package org.chzz.market.domain.image.controller;

import static org.hamcrest.Matchers.matchesPattern;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.chzz.market.image.model.UploadUrl;
import org.chzz.market.util.AuthenticatedRequestTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

class ImageControllerTest extends AuthenticatedRequestTest {
    @Autowired
    private ImageObjectStorage storage;

    @BeforeEach
    void configureSigning() {
        when(storage.presignUpload(anyString(), eq(Duration.ofMinutes(2))))
                .thenAnswer(invocation -> new UploadUrl(invocation.getArgument(0), "https://bucket.test/object",
                        Instant.parse("2027-01-01T00:00:00Z")));
    }

    @Test
    void issuesProfileUploadWithTheExistingResponseContract() throws Exception {
        mockMvc.perform(post("/api/v1/image/profile")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("photo.jpg"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.objectKey", matchesPattern("profile/[0-9a-f-]{36}/1_photo\\.jpg")))
                .andExpect(jsonPath("$.uploadUrl").value("https://bucket.test/object"))
                .andExpect(jsonPath("$.expiration").exists());
    }

    @Test
    void issuesOneAuctionUploadPerFileInRequestOrder() throws Exception {
        mockMvc.perform(post("/api/v1/image/auction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[\"first.jpg\",\"second.jpg\"]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].objectKey", matchesPattern("auction/[0-9a-f-]{36}/1_" + "first.jpg".hashCode())))
                .andExpect(jsonPath("$[1].objectKey", matchesPattern("auction/[0-9a-f-]{36}/1_" + "second.jpg".hashCode())))
                .andExpect(jsonPath("$[1].uploadUrl").value("https://bucket.test/object"));
    }
}
