package org.chzz.market;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.chzz.market.common.ElasticTestConfig;
import org.chzz.market.domain.auction.entity.AuctionDocument;
import org.chzz.market.domain.payment.service.PaymentClient;
import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.junit.jupiter.api.Test;
import org.quartz.Scheduler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@ActiveProfiles("demo")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:demo;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.data.redis.host=127.0.0.1",
        "spring.data.redis.port=${CHZZ_TEST_REDIS_PORT:6379}",
        "spring.data.redis.repositories.enabled=false",
        "spring.data.elasticsearch.repositories.enabled=false"
})
@AutoConfigureMockMvc
@Import(ElasticTestConfig.class)
class ReadOnlyDemoTest {
    @Autowired
    private ApplicationContext context;
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ElasticsearchOperations search;

    @Test
    void startsWithoutStorageSchedulingOrPaymentAndServesReads() throws Exception {
        assertThat(context.getBeansOfType(ImageObjectStorage.class)).isEmpty();
        assertThat(context.getBeansOfType(Scheduler.class)).isEmpty();
        assertThat(context.getBeansOfType(PaymentClient.class)).isEmpty();
        mvc.perform(get("/api/v1/auctions")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/auctions/categories")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());
    }

    @Test
    void forwardsSearchToTheSharedSearchAdapter() throws Exception {
        @SuppressWarnings("unchecked")
        SearchHits<AuctionDocument> noMatches = org.mockito.Mockito.mock(SearchHits.class);
        when(search.search(any(Query.class), eq(AuctionDocument.class))).thenReturn(noMatches);

        mvc.perform(get("/api/v1/auctions/search")
                        .param("keyword", "sample")
                        .param("status", "proceeding"))
                .andExpect(status().isOk());
    }

    @Test
    void deniesWriteAndLoginRoutes() throws Exception {
        mvc.perform(post("/api/v1/auctions").with(user("demo").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/image/auction")).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/payments/order-id")).andExpect(status().isForbidden());
        mvc.perform(get("/oauth2/authorization/kakao")).andExpect(status().isForbidden());
    }
}
