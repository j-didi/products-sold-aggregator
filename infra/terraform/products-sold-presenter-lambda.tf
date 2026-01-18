resource "aws_lambda_function" "products_sold_presenter_lambda" {
  function_name = "products-sold-presenter-lambda"
  handler       = "br.com.didi.ProductsSoldHandler::handleRequest"
  runtime       = "java17"
  role          = aws_iam_role.products_sold_presenter_lambda_role.arn
  memory_size   = 512
  timeout       = 30

  filename         = "../../packages/products-sold-presenter.jar"
  source_code_hash = filebase64sha256("../../packages/products-sold-presenter.jar")
}

resource "aws_iam_role" "products_sold_presenter_lambda_role" {
  name = "products-sold-presenter-lambda-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17",
    Statement = [{
      Action    = "sts:AssumeRole"
      Effect    = "Allow"
      Principal = { Service = "lambda.amazonaws.com" }
    }]
  })
}

resource "aws_iam_role_policy" "products_sold_presenter_lambda_policy" {
  name = "products-sold-presenter-lambda-policy"
  role = aws_iam_role.products_sold_presenter_lambda_role.id

  policy = jsonencode({
    Version = "2012-10-17",
    Statement = [
      {
        Action = [
          "logs:CreateLogGroup",
          "logs:CreateLogStream",
          "logs:PutLogEvents"
        ],
        Effect   = "Allow",
        Resource = "arn:aws:logs:*:*:*"
      },
      {
        Action = [
          "dynamodb:GetItem",
          "dynamodb:Query"
        ],
        Effect   = "Allow",
        Resource = [
          aws_dynamodb_table.products_sold.arn,
          "${aws_dynamodb_table.products_sold.arn}/index/*"
        ]
      }
    ]
  })
}
