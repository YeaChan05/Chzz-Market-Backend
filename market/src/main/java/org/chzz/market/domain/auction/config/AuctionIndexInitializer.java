package org.chzz.market.domain.auction.config;

import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import org.chzz.market.domain.auction.entity.AuctionDocument;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.elasticsearch.UncategorizedElasticsearchException;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "chzz.search", name = "initialize-index", havingValue = "true", matchIfMissing = true)
public class AuctionIndexInitializer implements ApplicationRunner {
    private final ElasticsearchOperations operations;

    public AuctionIndexInitializer(ElasticsearchOperations operations) {
        this.operations = operations;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        var index = operations.indexOps(AuctionDocument.class);
        if (index.exists()) {
            return;
        }
        try {
            if (!index.createWithMapping()) {
                throw new IllegalStateException("Elasticsearch did not acknowledge auction index creation");
            }
        } catch (UncategorizedElasticsearchException failure) {
            if (!(failure.getCause() instanceof ElasticsearchException elasticFailure)
                    || !"resource_already_exists_exception".equals(elasticFailure.error().type())) {
                throw failure;
            }
        }
    }
}
