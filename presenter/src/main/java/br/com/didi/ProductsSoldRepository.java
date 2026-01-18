package br.com.didi;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.net.URI;
import java.util.List;
import java.util.Map;

public class ProductsSoldRepository {

    private final DynamoDbIndex<ProductsSold> valueIndex;
    private final DynamoDbIndex<ProductsSold> quantityIndex;
    private final DynamoDbIndex<ProductsSold> historyIndex;
    private final DynamoDbIndex<ProductsSold> historyByValueIndex;
    private final DynamoDbIndex<ProductsSold> historyByQuantityIndex;
    private final DynamoDbTable<ProductsSold> table;

    public ProductsSoldRepository() {
        this.table = buildClient().table("products-sold", TableSchema.fromBean(ProductsSold.class));
        this.valueIndex = table.index("GSI_Ranking_Value");
        this.quantityIndex = table.index("GSI_Ranking_Quantity");
        this.historyIndex = table.index("GSI_Product_History");
        this.historyByValueIndex = table.index("GSI_History_By_Value");
        this.historyByQuantityIndex = table.index("GSI_History_By_Quantity");
    }

    public ProductsSold getProductByDay(String date, String productId) {
        return table.getItem(Key.builder()
                .partitionValue(date)
                .sortValue(productId)
                .build());
    }

    public PagedResponse<ProductsSold> getRankingByQuantity(
            String date,
            int limit,
            boolean ascending,
            Map<String, AttributeValue> exclusiveStartKey
    ) {
        return executeRankingQuery(quantityIndex, date, limit, ascending, exclusiveStartKey);
    }

    public PagedResponse<ProductsSold> getRankingByValue(
            String date,
            int limit,
            boolean ascending,
            Map<String, AttributeValue> exclusiveStartKey
    ) {
        return executeRankingQuery(valueIndex, date, limit, ascending, exclusiveStartKey);
    }

    public PagedResponse<ProductsSold> getProductHistoryByDate(
            String productId,
            int limit,
            boolean ascending,
            Map<String, AttributeValue> exclusiveStartKey
    ) {
        return executeRankingQuery(historyIndex, productId, limit, ascending, exclusiveStartKey);
    }

    public PagedResponse<ProductsSold> getProductHistoryByValue(
            String productId,
            int limit,
            boolean ascending,
            Map<String, AttributeValue> exclusiveStartKey
    ) {
        return executeRankingQuery(historyByValueIndex, productId, limit, ascending, exclusiveStartKey);
    }

    public PagedResponse<ProductsSold> getProductHistoryByQuantity(
            String productId,
            int limit,
            boolean ascending,
            Map<String, AttributeValue> exclusiveStartKey
    ) {
        return executeRankingQuery(historyByQuantityIndex, productId, limit, ascending, exclusiveStartKey);
    }

    private PagedResponse<ProductsSold> executeRankingQuery(
            DynamoDbIndex<ProductsSold> index,
            String partitionValue,
            int limit,
            boolean ascending,
            Map<String, AttributeValue> exclusiveStartKey
    ) {
        var queryRequest = QueryEnhancedRequest.builder()
                .queryConditional(buildQueryConditional(partitionValue))
                .scanIndexForward(ascending)
                .limit(limit)
                .exclusiveStartKey(exclusiveStartKey)
                .build();

        var pageIterator = index.query(queryRequest).iterator();
        if (pageIterator.hasNext()) {

            Page<ProductsSold> page = pageIterator.next();
            Map<String, AttributeValue> lastKey = page.lastEvaluatedKey();

            return new PagedResponse<>(
                    page.items(),
                    PaginationHelper.encodeToken(lastKey)
            );
        }

        return new PagedResponse<>(List.of(), null);
    }

    private static QueryConditional buildQueryConditional(String date) {
        return QueryConditional.keyEqualTo(Key.builder()
                .partitionValue(date)
                .build());
    }

    public static DynamoDbEnhancedClient buildClient() {
        DynamoDbClient standardClient = DynamoDbClient.builder()
                .endpointOverride(URI.create("http://host.docker.internal:4566"))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("test", "test")))
                .build();

        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(standardClient)
                .build();
    }
}
