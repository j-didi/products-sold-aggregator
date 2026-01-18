package br.com.didi;

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;

import java.util.List;
import java.util.Map;

public class ProductsSoldRouter {
    private final ProductsSoldRepository repository;
    private final PaginationHelper paginationHelper;

    public ProductsSoldRouter(ProductsSoldRepository repository) {
        this.repository = repository;
        this.paginationHelper = new PaginationHelper();
    }

    public Object route(APIGatewayProxyRequestEvent input) {

        String path = input.getPath();
        Map<String, String> params = input.getQueryStringParameters();

        int limit = Integer.parseInt(params.getOrDefault("limit", "20"));
        boolean ascending = Boolean.parseBoolean(params.getOrDefault("ascending", "false"));
        var exclusiveStartKey = paginationHelper.decodeToken(params.get("next_token"));

        return switch (path) {
            case "/products/ranked-by-value" ->
                    repository.getRankingByValue(params.get("date"), limit, ascending, exclusiveStartKey);
            case "/products/ranked-by-quantity" ->
                    repository.getRankingByQuantity(params.get("date"), limit, ascending, exclusiveStartKey);
            case "/products/history-order-by-value" ->
                    repository.getProductHistoryByValue(params.get("product_id"), limit, ascending, exclusiveStartKey);
            case "/products/history-order-by-quantity" ->
                    repository.getProductHistoryByQuantity(params.get("product_id"), limit, ascending, exclusiveStartKey);
            case "/products/history-order-by-date" ->
                    repository.getProductHistoryByDate(params.get("product_id"), limit, ascending, exclusiveStartKey);
            case "/products" -> repository.getProductByDay(params.get("date"), params.get("product_id"));
            default -> throw new NotFoundException("Unknown action: " + path);
        };
    }
}
