package com.example.xupt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 支付宝支付配置
 */
@Configuration
public class AlipayConfig {
    
    // 应用ID,您的APPID，收款账号既是您的APPID对应支付宝账号
    @Value("${alipay.app-id:e9ca1e91149b4d289d4d53177a9930d4}")
    private String appId;
    
    // 商户私钥，您的PKCS8格式RSA2私钥
    @Value("${alipay.private-key:-----BEGIN PRIVATE KEY-----\nMIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQC5xYr6aE/Thr6eu4NEqVWWNw4R6dl6GZTPPyunLPypn6Sil/Emx9UBv4/7pbZSkG1FrHXX3vPc1x2LWvIlHnuMLgr6QECzcF8lJBOA5f0AO8GZEkXfUuc/NTFjH0QcdJnc836nDmEEOpXDLpZ1A5KwHqJaqBVix70v5qbjIEynvlVXBwP33kmbtm3O6ncCu/A0K5lbqZuRdSvGdQ4hb4SOJetUfSbfO2P601ZFtURtno0hqFjUI/xI/uU+9IO8xSvWdPt2CUz8mpwwHKENe1PPfU21RG+92RrkZBjkiBlKQGWAxJQLPPJiwuJE1+Wdiw7s0p6AO4gAA+/MxMPjIt8LAgMBAAECggEANDJLAFy6wSZE/PiWw34IrDI/48ye7G2voCORsmEzhL10VrL2cP0I3nrii8Rd3Aj0ivUQD113i39tr7AYBVHxSMvPDc1r4H8cXKUsTbVRRvWDSe0WcM8sZlgdzkoEqzIf4TMRTQL/Q17qoXK/l5UvbAjPeUVs7NpOT90w2vRCVYbsb1k1J3woYid9Ushc5nVtJQ1Ej0jOK+q0IJR9CaBaObN3GRLh04Kv66UkBxGj9hOo3DY0nPuH1WeLjRKiWHoveIYizZZQgAOsoATr02gkI7miGeh9jeEbnc7N+97QBdiDzrqaFYBZPUekpc51acqQPqZgYlRWokIg/v6mmdGI4QKBgQDjc7BfvVIRYiR4O8IOHIp5nhsY0IyHfYp7q4QTyWjOAcSHvR3dgAwaAU5ykMpRMGPVetD0a+9bm4dAxDnlxBcbTgqIZK6N0DtJcbZXRzeTQGXAro8hU/9w7ntseWjilAXaskt/Zn8yqGl4nMXz2FDp2BKR2l0bJuRer3ErHjExMwKBgQDRFp2e2kvvu6vTO2HNtVz7w+GZwTsWZ0OGKFWxU5X+c3/TBqXXz57n5u4/Nbb/CEtGrpyoH5O8qgc2wKfid6E/SnjOYg6BIs4W1BDfo3QOP28cbDAgzul20Ih/yDrFF3ucTmzyRnLcJlTTbyNVVh5zXOU10TTptjevINW6vYvKyQKBgFurK6FaXvIMmOAwTWR8kj6zvv4ARzLwINj45lFHMkscoUWHrbqwua/daO15d2DDXOkUB5UKzzwfcaJjs2Xr4tgpWstfsI4NJ2fRQYjpdfeN07SVZbAr915fbzTntaLjv3xFsXHWMFuNTnzCynEddHbak5le5Xlk8lNK6BRVpcPLAoGBAIwCleeijAjrZcLb18E0+h/I6k/YOeXlniy+46sLqrwpwWWg5Prfl6v4Un9XS8P5XNbm5BYclwRV4uDCH2mh7AMCrmSc+tN0aAaXWPk4beWAirnApHXDuEgMmerfPKNv9yESzxdpH07WCCVRHZruQRPFF+NyxPjfQOhvl08lz+8pAoGBAIOvQv0cpS/U7gAhdaBi0TZHtbgBVAkkIP583ngokHcadJ3sIuPzWXKzQzVo2EQPcbROZVNJg60CFc0ibaxEOA75z2OA0V6a4J9ZSSCmWdSIz+ICg4wdZwiiw0y7YqlyuoIArXW4FjXHLGCi/46UJ/UAAk891uudV8gbfd3wSZVI\n-----END PRIVATE KEY-----\n}")
    private String privateKey;
    
    // 支付宝公钥,查看地址：https://openhome.alipay.com/platform/keyManage.htm 对应APPID下的支付宝公钥
    @Value("${alipay.alipay-public-key:MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAneQhWnpyPXd1V5aEXINuonWXpKP1+itcvYL0TALQBzRCZ37jUjCvRe9/nuzOEQw1zQMuOQASvFR9+zrQrdy3R9vRbHTBKmEIdpMtIaWBfKvXQvL8Q5cl1n1imXzgK3LXcpzKn/gC1tWV64ff+WkiM6BnFrKvwWVFDNZZ9fH1E0LAEqvVTJl14DPLZbcr9YV9iGNdg/ay6aY8YHWr1n+13VHAJiF9S1i1HfETHQ3cP5a0RtJ36K4NV3BK9Jvy9KSbO6qwmD/uR6qLXRFdoz7E12ljZjBJdN8KJT0KTlUiYP9eT7KFOUjLHl+u18F5TWoJMGZvYD3QO4cyCjPzcw2wkQIDAQAB}")
    private String alipayPublicKey;
    
    // 服务器异步通知页面路径  需http://格式的完整路径，不能加?id=123这类自定义参数，必须外网可以正常访问
    @Value("${alipay.notify-url:http://localhost:8080/api/alipay/notify}")
    private String notifyUrl;
    
    // 页面跳转同步通知页面路径 需http://格式的完整路径，不能加?id=123这类自定义参数，必须外网可以正常访问
    @Value("${alipay.return-url:http://localhost:8080/api/alipay/return}")
    private String returnUrl;
    
    // 签名方式
    @Value("${alipay.sign-type:RSA2}")
    private String signType;
    
    // 字符编码格式
    @Value("${alipay.charset:utf-8}")
    private String charset;
    
    // 支付宝网关
    @Value("${alipay.gateway-url:https://openapi.alipaydev.com/gateway.do}")
    private String gatewayUrl;

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getPrivateKey() {
        return privateKey;
    }

    public void setPrivateKey(String privateKey) {
        this.privateKey = privateKey;
    }

    public String getAlipayPublicKey() {
        return alipayPublicKey;
    }

    public void setAlipayPublicKey(String alipayPublicKey) {
        this.alipayPublicKey = alipayPublicKey;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }

    public String getSignType() {
        return signType;
    }

    public void setSignType(String signType) {
        this.signType = signType;
    }

    public String getCharset() {
        return charset;
    }

    public void setCharset(String charset) {
        this.charset = charset;
    }

    public String getGatewayUrl() {
        return gatewayUrl;
    }

    public void setGatewayUrl(String gatewayUrl) {
        this.gatewayUrl = gatewayUrl;
    }
} 