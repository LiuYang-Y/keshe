from flask import Flask, request, jsonify
import torch
import joblib
import numpy as np
from datetime import datetime
import os

# 定义LSTM模型类（与训练代码完全一致）
class LSTMPriceModel(torch.nn.Module):
    def __init__(self, input_dim, hidden_size=128, num_layers=2, dropout_rate=0.3):
        super(LSTMPriceModel, self).__init__()
        self.lstm = torch.nn.LSTM(
            input_size=input_dim,
            hidden_size=hidden_size,
            num_layers=num_layers,
            dropout=dropout_rate if num_layers > 1 else 0,
            batch_first=True
        )
        self.feature_extractor = torch.nn.Sequential(
            torch.nn.Linear(hidden_size, 64),
            torch.nn.BatchNorm1d(64),
            torch.nn.ReLU(),
            torch.nn.Dropout(dropout_rate)
        )
        self.regressor = torch.nn.Linear(64, 1)

    def forward(self, x):
        # LSTM处理
        lstm_out, _ = self.lstm(x)
        # 使用最后一个时间步的输出
        last_out = lstm_out[:, -1, :]
        # 特征提取
        features = self.feature_extractor(last_out)
        # 回归预测
        return self.regressor(features)

# 获取商品信息
def get_product_info():
    product_info_path = "scalers/product_info.joblib"
    if os.path.exists(product_info_path):
        try:
            return joblib.load(product_info_path)
        except:
            pass
    
    # 如果文件不存在或加载失败，创建默认值
    print("创建新的商品信息文件...")
    product_info = {
        "unique_product_ids": [2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 
                              20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37],
        "price_log_transform": True
    }
    joblib.dump(product_info, product_info_path)
    return product_info

# 加载特征缩放器
def load_scaler():
    scaler_path = "scalers/feature_scaler.joblib"
    if not os.path.exists(scaler_path):
        print("错误: 特征缩放器不存在")
        return None
    return joblib.load(scaler_path)

# 价格预测函数
def predict_price(product_id, date_str):
    try:
        # 获取商品信息
        product_info = get_product_info()
        unique_product_ids = product_info["unique_product_ids"]
        
        # 验证商品ID
        if product_id not in unique_product_ids:
            return f"商品ID {product_id} 不在可用列表中"
        
        # 加载特征缩放器
        feature_scaler = load_scaler()
        if feature_scaler is None:
            return "无法加载特征缩放器"
        
        # 模型路径检查
        model_path = "models/best_model.pth"
        if not os.path.exists(model_path):
            model_path = "models/global_model.pth"
            if not os.path.exists(model_path):
                return "错误: 模型文件不存在"
        
        # 创建LSTM模型实例（参数需与训练时一致）
        input_dim = 5 + len(unique_product_ids)  # 时间特征+独热编码
        model = LSTMPriceModel(
            input_dim=input_dim,
            hidden_size=256,  # 与训练代码一致
            num_layers=3,     # 与训练代码一致
            dropout_rate=0.4  # 与训练代码一致
        )
        
        # 加载模型权重
        model.load_state_dict(torch.load(
            model_path, 
            map_location=torch.device('cpu'),
            weights_only=True  # 如果使用新版本PyTorch
        ))
        model.eval()
        
        # 解析日期
        date = datetime.strptime(date_str, "%Y/%m/%d")
        
        # 创建时间特征 (与训练保持一致)
        time_features = np.array([
            [date.year, date.month, date.day, date.weekday(), date.timetuple().tm_yday]
        ])
        
        # 标准化时间特征
        scaled_time_features = feature_scaler.transform(time_features)
        
        # 创建独热编码
        onehot_features = np.zeros(len(unique_product_ids))
        product_index = unique_product_ids.index(product_id)
        onehot_features[product_index] = 1
        
        # 合并特征并添加序列维度
        features = np.concatenate([scaled_time_features.flatten(), onehot_features])
        features_tensor = torch.FloatTensor(features).unsqueeze(0).unsqueeze(0)  # [1,1,input_dim]
        
        # 预测
        with torch.no_grad():
            log_prediction = model(features_tensor).item()
        
        # 从对数尺度转回原始尺度
        prediction = np.expm1(log_prediction)
        
        return prediction
    
    except Exception as e:
        return f"预测失败: {str(e)}"

# 创建Flask应用
app = Flask(__name__)

@app.route('/predict', methods=['POST'])
def api_predict_price():
    """
    请求体格式: 
    {
        "product_id": 5,
        "date": "2025/5/26"
    }
    """
    try:
        # 获取请求参数
        data = request.get_json()
        
        # 校验参数
        if not data or 'product_id' not in data or 'date' not in data:
            return jsonify({
                'success': False,
                'message': '缺少必要参数',
                'data': None
            }), 400
        
        product_id = data['product_id']
        date_str = data['date']
        
        # 验证日期格式
        try:
            datetime.strptime(date_str, "%Y/%m/%d")
        except ValueError:
            return jsonify({
                'success': False,
                'message': '日期格式无效，请使用 YYYY/MM/DD 格式',
                'data': None
            }), 400
        
        # 验证商品ID格式
        if not isinstance(product_id, int):
            try:
                product_id = int(product_id)
            except ValueError:
                return jsonify({
                    'success': False,
                    'message': '商品ID必须是整数',
                    'data': None
                }), 400
        
        # 调用预测函数
        result = predict_price(product_id, date_str)
        
        # 检查结果是否为错误消息
        if isinstance(result, str):
            return jsonify({
                'success': False,
                'message': result,
                'data': None
            }), 400
        
        # 返回预测结果
        return jsonify({
            'success': True,
            'message': '预测成功',
            'data': {
                'product_id': product_id,
                'date': date_str,
                'predicted_price': round(result, 2),
                'formatted_price': f"¥{result:.2f}"
            }
        })
    
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'服务器错误: {str(e)}',
            'data': None
        }), 500

@app.route('/products', methods=['GET'])
def get_available_products():
    try:
        product_info = get_product_info()
        unique_product_ids = product_info.get("unique_product_ids", [])
        
        return jsonify({
            'success': True,
            'message': '获取可用商品ID成功',
            'data': {
                'available_product_ids': unique_product_ids
            }
        })
    
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'服务器错误: {str(e)}',
            'data': None
        }), 500

if __name__ == '__main__':
    app.run(debug=True, host='0.0.0.0', port=5000)