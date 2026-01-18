package br.com.didi;

import org.apache.flink.connector.aws.config.AWSConfigConstants;
import org.apache.flink.connector.kinesis.source.config.KinesisSourceConfigOptions;

import java.util.Properties;

public class AppProperties {
    public static Properties get() {
        var properties = new Properties();
        properties.setProperty(AWSConfigConstants.AWS_REGION, "us-east-1");
        properties.setProperty(AWSConfigConstants.AWS_ENDPOINT, "http://host.docker.internal:4566");
        properties.setProperty(AWSConfigConstants.AWS_ACCESS_KEY_ID, "test");
        properties.setProperty(AWSConfigConstants.AWS_SECRET_ACCESS_KEY, "test");
        properties.setProperty(KinesisSourceConfigOptions.STREAM_INITIAL_POSITION.key(), "TRIM_HORIZON");
        return properties;
    }
}
