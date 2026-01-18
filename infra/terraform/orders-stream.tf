
resource "aws_kinesis_stream" "orders_stream" {
  name        = "orders-stream"
  shard_count = 1
}