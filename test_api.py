import requests
import json

# API基础URL
BASE_URL = "http://localhost:5000"

def test_get_products():
    """
    测试获取所有可用商品ID的接口
    """
    response = requests.get(f"{BASE_URL}/products")
    print("\n获取可用商品ID测试:")
    print(f"状态码: {response.status_code}")
    print(f"响应内容: {json.dumps(response.json(), ensure_ascii=False, indent=2)}")
    
    return response.json().get("data", {}).get("available_product_ids", [])

def test_predict_price(product_id, date):
    """
    测试价格预测接口
    
    参数:
        product_id: 商品ID
        date: 预测日期 (格式: YYYY/MM/DD)
    """
    data = {
        "product_id": product_id,
        "date": date
    }
    
    response = requests.post(f"{BASE_URL}/predict", json=data)
    print(f"\n价格预测测试 (商品ID: {product_id}, 日期: {date}):")
    print(f"状态码: {response.status_code}")
    print(f"响应内容: {json.dumps(response.json(), ensure_ascii=False, indent=2)}")

def test_invalid_requests():
    """
    测试无效请求的错误处理
    """
    # 测试无效的商品ID
    data = {
        "product_id": 999,  # 不存在的商品ID
        "date": "2025/5/26"
    }
    response = requests.post(f"{BASE_URL}/predict", json=data)
    print("\n无效商品ID测试:")
    print(f"状态码: {response.status_code}")
    print(f"响应内容: {json.dumps(response.json(), ensure_ascii=False, indent=2)}")
    
    # 测试无效的日期格式
    data = {
        "product_id": 5,
        "date": "2025-05-26"  # 无效的日期格式
    }
    response = requests.post(f"{BASE_URL}/predict", json=data)
    print("\n无效日期格式测试:")
    print(f"状态码: {response.status_code}")
    print(f"响应内容: {json.dumps(response.json(), ensure_ascii=False, indent=2)}")

if __name__ == "__main__":
    print("======= 商品价格预测API测试 =======")
    
    # 1. 测试获取可用商品ID
    product_ids = test_get_products()
    
    # 2. 测试价格预测 (如果有可用的商品ID)
    if product_ids:
        test_product_id = product_ids[0]  # 使用第一个可用的商品ID
        test_predict_price(test_product_id, "2025/5/26")
    else:
        print("\n没有可用的商品ID进行预测测试")
    
    # 3. 测试一个已知的商品ID (示例ID: 5)
    test_predict_price(5, "2025/5/26")
    
    # 4. 测试错误处理
    test_invalid_requests()
    
    print("\n======= 测试完成 =======") 