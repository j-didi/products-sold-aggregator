resource "aws_api_gateway_rest_api" "orders_gateway" {
  name        = "orders-gateway"
}

# IAM
resource "aws_iam_role" "api_gateway_role" {
  name = "api-gateway-kinesis-role"
  assume_role_policy = jsonencode({
    Version = "2012-10-17",
    Statement = [{
      Action    = "sts:AssumeRole",
      Effect    = "Allow",
      Principal = {
        Service = "apigateway.amazonaws.com"
      },
    }],
  })
}

resource "aws_iam_role_policy" "api_gateway_kinesis_orders_stream_policy" {
  name = "api-gateway-kinesis-policy"
  role = aws_iam_role.api_gateway_role.id
  policy = jsonencode({
    Version = "2012-10-17",
    Statement = [{
      Action   = "kinesis:PutRecord",
      Effect   = "Allow",
      Resource = aws_kinesis_stream.orders_stream.arn,
    }],
  })
}

# Resource
resource "aws_api_gateway_resource" "orders_resource" {
  rest_api_id = aws_api_gateway_rest_api.orders_gateway.id
  parent_id   = aws_api_gateway_rest_api.orders_gateway.root_resource_id
  path_part   = "orders"
}

# POST Order
resource "aws_api_gateway_method" "post_order" {
  rest_api_id   = aws_api_gateway_rest_api.orders_gateway.id
  resource_id   = aws_api_gateway_resource.orders_resource.id
  http_method   = "POST"
  authorization = "NONE"

  request_validator_id = aws_api_gateway_request_validator.post_order_body_validator.id
  request_models = {
    "application/json" = aws_api_gateway_model.post_order_event_model.name
  }
}

resource "aws_api_gateway_request_validator" "post_order_body_validator" {
  name                   = "body-validator"
  rest_api_id            = aws_api_gateway_rest_api.orders_gateway.id
  validate_request_body  = true
  validate_request_parameters = true
}

resource "aws_api_gateway_model" "post_order_event_model" {
  rest_api_id  = aws_api_gateway_rest_api.orders_gateway.id
  name         = "OrderEventModel"
  content_type = "application/json"
  schema       = jsonencode({
    "$schema": "json-schema.org",
    "title": "Order",
    "type": "object",
    "required": ["order_id", "timestamp", "products"],
    "properties": {
      "order_id": { "type": "string", "format": "uuid" },
      "timestamp": {
        "type": "string",
        "format": "date-time",
        "description": "ISO 8601 format (e.g., 2025-12-20T19:35:01Z)"
      },
      "products": {
        "type": "array",
        "minItems": 1,
        "items": {
          "type": "object",
          "required": ["product_id", "product_name", "type", "quantity", "unit_price"],
          "properties": {
            "product_id": { "type": "string", "format": "uuid" },
            "product_name": { "type": "string", "minLength": 1 },
            "type": { "type": "string", "minLength": 1 },
            "quantity": { "type": "integer", "minimum": 1 },
            "unit_price": { "type": "number", "minimum": 0 }
          },
          "additionalProperties": false
        }
      }
    },
    "additionalProperties": false
  })
}

resource "aws_api_gateway_method_response" "post_order_method_response_200" {
  rest_api_id = aws_api_gateway_rest_api.orders_gateway.id
  resource_id = aws_api_gateway_resource.orders_resource.id
  http_method = aws_api_gateway_method.post_order.http_method
  status_code = "200"

  response_models = {
    "application/json" = "Empty"
  }
}

resource "aws_api_gateway_integration_response" "post_order_kinesis_integration_response_200" {
  rest_api_id = aws_api_gateway_rest_api.orders_gateway.id
  resource_id = aws_api_gateway_resource.orders_resource.id
  http_method = aws_api_gateway_method.post_order.http_method
  status_code = aws_api_gateway_method_response.post_order_method_response_200.status_code
  selection_pattern = ""

  depends_on = [
    aws_api_gateway_integration.post_order_kinesis_integration
  ]

  response_templates = {
    "application/json" = "{}"
  }
}

resource "aws_api_gateway_gateway_response" "post_order_bad_request_body" {
  rest_api_id = aws_api_gateway_rest_api.orders_gateway.id
  response_type = "BAD_REQUEST_BODY"
  status_code = "400"
  response_templates = {
    "application/json" = ""
  }
}

resource "aws_api_gateway_gateway_response" "post_order_internal_server_error" {
  rest_api_id = aws_api_gateway_rest_api.orders_gateway.id
  response_type = "INTEGRATION_FAILURE"
  status_code = "500"
  response_templates = {
    "application/json" = ""
  }
}

# Kinesis Integration
resource "aws_api_gateway_integration" "post_order_kinesis_integration" {
  rest_api_id = aws_api_gateway_rest_api.orders_gateway.id
  resource_id = aws_api_gateway_resource.orders_resource.id
  http_method = aws_api_gateway_method.post_order.http_method
  type        = "AWS"
  integration_http_method = "POST"
  uri         = "arn:aws:apigateway:us-east-1:kinesis:action/PutRecord"
  credentials = aws_iam_role.api_gateway_role.arn
  passthrough_behavior = "NEVER"
  content_handling = "CONVERT_TO_TEXT"

  request_templates = {
    "application/json" = <<-EOT
      {
        "StreamName": "${aws_kinesis_stream.orders_stream.name}",
        "Data": "$util.base64Encode($input.body)",
        "PartitionKey": "$input.path('$.order_id')"
      }
    EOT
  }
}

# Deploy
resource "aws_api_gateway_deployment" "orders_gateway_deployment" {
  rest_api_id = aws_api_gateway_rest_api.orders_gateway.id

  depends_on = [
    aws_api_gateway_integration.post_order_kinesis_integration,
    aws_api_gateway_method_response.post_order_method_response_200,
    aws_api_gateway_integration_response.post_order_kinesis_integration_response_200,
    aws_api_gateway_gateway_response.post_order_bad_request_body,
    aws_api_gateway_gateway_response.post_order_internal_server_error,
  ]

  triggers = {
    redeployment = sha1(jsonencode([
      aws_api_gateway_resource.orders_resource.id,
      aws_api_gateway_method.post_order.id,
      aws_api_gateway_integration.post_order_kinesis_integration.id,
      aws_api_gateway_integration_response.post_order_kinesis_integration_response_200.id,
    ]))
  }

  lifecycle {
    create_before_destroy = true
  }
}

resource "aws_api_gateway_stage" "orders_gateway_prod_stage" {
  stage_name    = "prod"
  rest_api_id   = aws_api_gateway_rest_api.orders_gateway.id
  deployment_id = aws_api_gateway_deployment.orders_gateway_deployment.id
}

output "orders_gatewayId" {
  value = aws_api_gateway_rest_api.orders_gateway.id
  description = "The API Gateway ID"
}