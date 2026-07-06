# 商品价格预测API

这是一个基于Flask的商品价格预测API，可以根据商品ID和日期预测商品的价格。

## 功能特点

- 使用预训练的深度学习模型进行价格预测
- 支持多种商品ID的价格预测
- 提供REST API接口，易于集成

## 安装与运行

1. 安装依赖：
   ```
   pip install -r requirements.txt
   ```

2. 确保在`models`目录下有`best_model.pth`或`global_model.pth`文件，以及在`scalers`目录下有`feature_scaler.joblib`文件。

3. 运行应用：
   ```
   python app.py
   ```

4. 服务器会在 http://localhost:5000 启动

## API使用说明

### 1. 获取所有可用商品ID

- 请求方式：GET
- 接口URL：`/products`
- 响应示例：
  ```json
  {
    "success": true,
    "message": "获取可用商品ID成功",
    "data": {
      "available_product_ids": [2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37]
    }
  }
  ```

### 2. 预测商品价格

- 请求方式：POST
- 接口URL：`/predict`
- 请求体：
  ```json
  {
    "product_id": 5,
    "date": "2025/5/26"
  }
  ```
- 响应示例：
  ```json
  {
    "success": true,
    "message": "预测成功",
    "data": {
      "product_id": 5,
      "date": "2025/5/26",
      "predicted_price": 7709.66,
      "formatted_price": "¥7709.66"
    }
  }
  ```

## 错误处理

API会返回适当的错误信息和HTTP状态码，常见错误包括：

- 400: 请求参数错误（如日期格式不正确、商品ID不存在等）
- 500: 服务器内部错误 