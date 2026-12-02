package org.chzz.market.domain.auction.config;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.ErrorCause;
import org.chzz.market.domain.auction.entity.AuctionDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.data.elasticsearch.UncategorizedElasticsearchException;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;

class AuctionIndexInitializerTest {
    private final ElasticsearchOperations operations = mock(ElasticsearchOperations.class);
    private final IndexOperations index = mock(IndexOperations.class);
    private final AuctionIndexInitializer initializer = new AuctionIndexInitializer(operations);
    private final DefaultApplicationArguments arguments = new DefaultApplicationArguments();

    @BeforeEach
    void useAuctionIndex() {
        when(operations.indexOps(AuctionDocument.class)).thenReturn(index);
    }

    @Test
    void usesAnExistingIndex() {
        when(index.exists()).thenReturn(true);
        initializer.run(arguments);
        verify(index, never()).createWithMapping();
    }

    @Test
    void acceptsCreationByAConcurrentInstance() {
        var failure = elasticFailure("resource_already_exists_exception");
        when(index.createWithMapping()).thenThrow(failure);
        initializer.run(arguments);
        verify(index).createWithMapping();
    }

    @Test
    void propagatesFailuresUnrelatedToConcurrentCreation() {
        var failure = elasticFailure("invalid_index_name_exception");
        when(index.createWithMapping()).thenThrow(failure);
        assertThatThrownBy(() -> initializer.run(arguments)).isSameAs(failure);
    }

    private UncategorizedElasticsearchException elasticFailure(String errorType) {
        var cause = mock(ElasticsearchException.class);
        when(cause.error()).thenReturn(ErrorCause.of(error -> error.type(errorType)));
        return new UncategorizedElasticsearchException(errorType, 400, "{}", cause);
    }
}
