package br.com.didi.source;

import br.com.didi.AppProperties;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.connector.kinesis.source.KinesisStreamsSource;
import org.apache.flink.formats.json.JsonDeserializationSchema;
import org.apache.flink.shaded.curator5.com.google.common.collect.Maps;

public class Source {
    public static KinesisStreamsSource<Order> get() {
        var arn = "arn:aws:kinesis:us-east-1:000000000000:stream/orders-stream";
        return KinesisStreamsSource.<Order>builder()
                .setStreamArn(arn)
                .setSourceConfig(Configuration.fromMap(Maps.fromProperties(AppProperties.get())))
                .setDeserializationSchema(new JsonDeserializationSchema<>(Order.class))
                .build();
    }
}
