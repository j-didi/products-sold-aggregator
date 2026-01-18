package br.com.didi.sink;

import br.com.didi.AppProperties;
import org.apache.flink.connector.dynamodb.sink.DynamoDbBeanElementConverter;
import org.apache.flink.connector.dynamodb.sink.DynamoDbSink;

public class Sink {

    public static DynamoDbSink<ProductsSold> get() {
        return DynamoDbSink.<ProductsSold>builder()
                .setTableName("products-sold")
                .setElementConverter(new DynamoDbBeanElementConverter<>(ProductsSold.class))
                .setDynamoDbProperties(AppProperties.get())
                .build();
    }

}