package com.example.xupt.utils;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.example.xupt.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PayUtil {
    @Autowired
    private OrderService orderService;
    //appid
    private final String APP_ID = "9021000132688138";
    //应用私钥
    private final String APP_PRIVATE_KEY = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCP8fxiLpIsB0j1WsuGv+fMC0x5D+2oWl1W8rkLZSkryK+iJ3AdoyoXz15wxyXGZjWNR9U/QtQdT0bmCczXf3fEA4oHCHpNCiPrO6yS0e1szyANKm5z+4hJyIlTsTNNpEXTj6dkuiZAZMYdm89tQ1E8TI5Aq5avX+sMD2Nr3Z3+HHt56KUQAie4UlZH6r1hVzhvgxOb4cXdjtZnSv0oBbQrxfQv2wiRHZZ1epoAvgpc7LGzE2JmsZxfS2OCWXobLlJfxoSFbKVdyXFv7/dnbtPQe83L5W65JiwBdqsHAyeiPxTGuRkdL4YK89xm4EfIU/nPJL+kuRF++yuQT0TIaschAgMBAAECggEAURCKfhCUKU+A+wxDCoQQ2oySaKtbwDAD2O+g3pX99bZzkvJ65XX6QqZ6HTFKSM1O413M7m+IXWlEGFD0l3glzrHfjc5sce6AA/37VkP7XgfXmRKIWbESM9tH22Yz6knVOSvxrXxYBnO6TvpserAqk7bZdfosRl/SU1xnNVv9mhk+/+GTVpLoPrBRJugS9ROZTiJwmiP9y89Xm2B/rx66pQa+VTGo/wLmVbrrh18M5vF+si9b7zHmVAM6H9F2U0UDtqQB14xtf7wCQ8bRzyuBNvKCmuxd/80rb36wOGGzu7r025w61yoT+VAeAMuofYH66gAgZr0NybKa5Bi70dXFcQKBgQDTslwIk2qvLcI9x6xCL957B8sZ4OqTv/o0xpLPTaoa2UPW9LjOe4CY1whZWzoIgcylxgU2NhXslggwlud+MSclmCuiko7jZa+XIUso0f+FEknbIB7UGLnZHiPnIhua/uSh6J5NFNJc5vggaYp8ozfGmofzMdKZzlwS7IcS2jPBmwKBgQCuEdhxXtV17BTa4qxyuSAUQvyKlMjrCPx0t9R8NN81FSCftu4wwe+h+VRAdtTMPUwCsHJfI5xlwApc7occUJrImJuEc8eqaa1bdciyk1hG38u5z+8pCfEdcniVSiGlWUGkEZ50x6gwMSI4jooHHu8HXnxgTtmQB9kUGUFpfDqT8wKBgQCe1NxuZsSNiMSK+8wHoMjJADDnSrRVhJ1iiXZO6VNub4KRve0Gpuz2P6f4+xRQm6qC2k7AvNW4O10Lr70iFhjsAP8EK/ffL0UOHCG7D8wp+G3HZZMbyS1vdEi1uwaBRSsfO1vCM5QdtgGGuAj6uK85aGoGEmSTl5vHawVxJJvebwKBgHHatkmhD9nrqtBohwca00KtdeVm3+vrmsT1IISFSKG9yfLtgepeT1EQde0cTJ+yUC9KHeTgtAFRlPWoBrOcfUFLoB0IZcavDHbQGY/EFG93HhfRS8r5972dDAYJ0OwH74lTBOO5W+b5nDqF8P4rW4jkYlHUATXWDES7KC/I07/FAoGAfgjJcer2x5hm2b3JQua+ELtkDg8A2KSroeLdIqw23DgoV7/GLEASBOwmIWUWL7NBCAsSc4fRiQqs5ob0AN3mspvVhZetbOjBN35PWSwKvoAA7yDc9NXlFhngA3PXEm4f53UHyFSpA0PR7laT8vM71bNiy74Ho82ulbHUcujmrfk=";
    private final String CHARSET = "UTF-8";
    // 支付宝公钥
    private final String ALIPAY_PUBLIC_KEY ="MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwcMTBxtnm9jstZvhkpRwyETFlY4z5DE7Jm00LiCytAolJv3fE/+2oCGSSId/Vr9fB7d1WbglwgCHzyz/kW9d8qWxuzSMseVNwdhh3IfRL1encBZNepWWDp0ARmbN4iyNHAdWeBZpZHipaLHClwLOKXj993jocVdGHUu7Vm/WDOda8cIuc65TFuz9wqRJLEchJfw/ngUypWBiP8Kuu3eaiWbuc3dIUUtx8RQq5SBHkQbT3+VBLxrmbVDzXljIQFeQOFPtDEkgafejbYDZ4ouqx6LrtxhppmbQPKyzqref+bI1sr53d5sKhnfxgvo+VULzupv8stVg/FH+sTEdvfT8XQIDAQAB";
    //这是沙箱接口路径,正式路径为https://openapi.alipay.com/gateway.do
    private final String GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private final String FORMAT = "JSON";
    //签名方式
    private final String SIGN_TYPE = "RSA2";
    //支付宝异步通知路径,付款完毕后会异步调用本项目的方法,必须为公网地址
    private final String NOTIFY_URL = "http://e8bb45c18f660f30.natapp.cc/api/pay/notify/alipay";
    //支付宝同步通知路径,也就是当付款完毕后跳转本项目的页面,可以不是公网地址
    private final String RETURN_URL = "http://localhost:8080/pay-success";
    private AlipayClient alipayClient = null;
    //支付宝官方提供的接口
    public String sendRequestToAlipay(String outTradeNo, Float totalAmount, String subject) throws AlipayApiException {
        //获得初始化的AlipayClient
        alipayClient = new DefaultAlipayClient(GATEWAY_URL, APP_ID, APP_PRIVATE_KEY, FORMAT, CHARSET, ALIPAY_PUBLIC_KEY, SIGN_TYPE);

        //设置请求参数
        AlipayTradePagePayRequest alipayRequest = new AlipayTradePagePayRequest();
        alipayRequest.setReturnUrl(RETURN_URL);
        alipayRequest.setNotifyUrl(NOTIFY_URL);

        //商品描述（可空）
        String body = "";
        alipayRequest.setBizContent("{\"out_trade_no\":\"" + outTradeNo + "\","
                + "\"total_amount\":\"" + totalAmount + "\","
                + "\"subject\":\"" + subject + "\","
                + "\"body\":\"" + body + "\","
                + "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"}");

        //请求
        String result = alipayClient.pageExecute(alipayRequest).getBody();
        System.out.println("返回的结果是："+result );
        return result;
    }

    //    通过订单编号查询
    public String query(String id){
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", id);
        request.setBizContent(bizContent.toString());
        AlipayTradeQueryResponse response = null;
        String body=null;
        try {
            response = alipayClient.execute(request);
            body = response.getBody();
        } catch (AlipayApiException e) {
            e.printStackTrace();
        }
        if(response.isSuccess()){
            System.out.println("调用成功");
        } else {
            System.out.println("调用失败");
        }
        return body;
    }
}
