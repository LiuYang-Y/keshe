package com.example.xupt.service.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.example.xupt.config.SparkConfig;
import com.example.xupt.pojo.SparkMessage;
import com.example.xupt.service.SparkService;
import com.example.xupt.utils.SparkAuthUtils;
import com.google.gson.Gson;

import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

/**
 * 星火大模型服务实现类
 */
@Slf4j
@Service
public class SparkServiceImpl implements SparkService {

    @Autowired
    private SparkConfig sparkConfig;
    
    private final Gson gson = new Gson();
    
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    @Override
    public String chat(String message) {
        List<SparkMessage> emptyHistory = new ArrayList<>();
        return chatWithHistory(emptyHistory, message);
    }

    @Override
    public String chatWithHistory(List<SparkMessage> historyMessages, String message) {
        try {
            // 构建鉴权URL
            String authUrl = SparkAuthUtils.getAuthUrl(
                    sparkConfig.getHostUrl(),
                    sparkConfig.getApiKey(),
                    sparkConfig.getApiSecret()
            );
            
            // WebSocket URL
            String url = authUrl.replace("http://", "ws://").replace("https://", "wss://");
            
            // 创建请求对象
            Request request = new Request.Builder().url(url).build();
            
            // 创建CompletableFuture用于异步获取结果
            CompletableFuture<String> responseFuture = new CompletableFuture<>();
            
            // 创建WebSocket监听器
            SparkWebSocketListener listener = new SparkWebSocketListener(responseFuture, historyMessages, message);
            
            // 建立WebSocket连接
            client.newWebSocket(request, listener);
            
            // 等待并获取结果，设置超时时间30秒
            return responseFuture.get(30, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("星火大模型对话异常", e);
            return "对话请求异常，请稍后再试";
        }
    }
    
    /**
     * 星火大模型WebSocket监听器
     */
    private class SparkWebSocketListener extends WebSocketListener {
        private final CompletableFuture<String> future;
        private final List<SparkMessage> historyMessages;
        private final String message;
        private final StringBuilder totalAnswer = new StringBuilder();
        
        public SparkWebSocketListener(CompletableFuture<String> future, List<SparkMessage> historyMessages, String message) {
            this.future = future;
            this.historyMessages = historyMessages;
            this.message = message;
        }
        
        @Override
        public void onOpen(WebSocket webSocket, Response response) {
            try {
                // 构建请求JSON
                JSONObject requestJson = new JSONObject();
                
                // header参数
                JSONObject header = new JSONObject();
                header.put("app_id", sparkConfig.getAppId());
                header.put("uid", UUID.randomUUID().toString().substring(0, 10));
                
                // parameter参数
                JSONObject parameter = new JSONObject();
                JSONObject chat = new JSONObject();
                chat.put("domain", sparkConfig.getDomain());
                chat.put("temperature", sparkConfig.getTemperature());
                chat.put("max_tokens", sparkConfig.getMaxTokens());
                parameter.put("chat", chat);
                
                // payload参数
                JSONObject payload = new JSONObject();
                JSONObject messageObj = new JSONObject();
                JSONArray textArray = new JSONArray();
                
                // 添加历史消息记录
                if (!historyMessages.isEmpty()) {
                    for (SparkMessage historyMessage : historyMessages) {
                        JSONObject msgObj = new JSONObject();
                        msgObj.put("role", historyMessage.getRole());
                        msgObj.put("content", historyMessage.getContent());
                        textArray.add(msgObj);
                    }
                }
                
                // 添加最新用户消息
                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", message);
                textArray.add(userMsg);
                
                messageObj.put("text", textArray);
                payload.put("message", messageObj);
                
                // 组装完整请求
                requestJson.put("header", header);
                requestJson.put("parameter", parameter);
                requestJson.put("payload", payload);
                
                // 发送请求
                webSocket.send(requestJson.toString());
            } catch (Exception e) {
                log.error("发送请求失败", e);
                webSocket.close(1000, "");
                future.completeExceptionally(e);
            }
        }
        
        @Override
        public void onMessage(WebSocket webSocket, String text) {
            try {
                // 解析响应JSON
                JsonParse response = gson.fromJson(text, JsonParse.class);
                
                // 检查是否有错误
                if (response.header.code != 0) {
                    log.error("星火大模型错误: {}, SID: {}", response.header.code, response.header.sid);
                    webSocket.close(1000, "");
                    future.complete("对话请求异常，错误码：" + response.header.code);
                    return;
                }
                
                // 获取文本响应内容
                for (Text temp : response.payload.choices.text) {
                    totalAnswer.append(temp.content);
                }
                
                // 判断对话是否结束
                if (response.header.status == 2) {
                    webSocket.close(1000, "");
                    future.complete(totalAnswer.toString());
                }
            } catch (Exception e) {
                log.error("处理响应失败", e);
                webSocket.close(1000, "");
                future.completeExceptionally(e);
            }
        }
        
        @Override
        public void onFailure(WebSocket webSocket, Throwable t, Response response) {
            log.error("WebSocket连接失败", t);
            
            try {
                if (response != null) {
                    log.error("错误码: {}, 响应体: {}", response.code(), response.body() != null ? response.body().string() : "");
                }
            } catch (IOException e) {
                log.error("读取响应体失败", e);
            }
            
            webSocket.close(1000, "");
            future.completeExceptionally(t);
        }
    }
    
    /**
     * 响应JSON解析类
     */
    private static class JsonParse {
        Header header;
        Payload payload;
    }
    
    private static class Header {
        int code;
        int status;
        String sid;
    }
    
    private static class Payload {
        Choices choices;
    }
    
    private static class Choices {
        List<Text> text;
    }
    
    private static class Text {
        String role;
        String content;
    }
} 