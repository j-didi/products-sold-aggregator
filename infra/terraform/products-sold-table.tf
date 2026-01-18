resource "aws_dynamodb_table" "products_sold" {
  name         = "products-sold"
  billing_mode = "PAY_PER_REQUEST"
  hash_key     = "event_date"
  range_key    = "product_id"

  attribute {
    name = "event_date"
    type = "S"
  }

  attribute {
    name = "product_id"
    type = "S"
  }

  attribute {
    name = "total_value"
    type = "N"
  }

  attribute {
    name = "quantity"
    type = "N"
  }

  global_secondary_index {
    name            = "GSI_Ranking_Value"
    hash_key        = "event_date"
    range_key       = "total_value"
    projection_type = "ALL"
  }

  global_secondary_index {
    name            = "GSI_Ranking_Quantity"
    hash_key        = "event_date"
    range_key       = "quantity"
    projection_type = "ALL"
  }

  global_secondary_index {
    name            = "GSI_Product_History"
    hash_key        = "product_id"
    range_key       = "event_date"
    projection_type = "ALL"
  }

  global_secondary_index {
    name            = "GSI_History_By_Value"
    hash_key        = "product_id"
    range_key       = "total_value"
    projection_type = "ALL"
  }

  global_secondary_index {
    name            = "GSI_History_By_Quantity"
    hash_key        = "product_id"
    range_key       = "quantity"
    projection_type = "ALL"
  }
}