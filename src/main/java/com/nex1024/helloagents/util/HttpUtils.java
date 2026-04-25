package com.nex1024.helloagents.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/***
 * @author
 * createTime 2026-04-24  17:51
 * description http请求工具类
 */
public class HttpUtils {


    private static final HttpClient HTTP_CLIENT;
    private static final int DEFAULT_TIMEOUT_SECONDS = 30;
    private static final String DEFAULT_USER_AGENT = "Mozilla/5.0 (Java HttpClient)";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    static {
        HTTP_CLIENT = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS))
                .build();
    }

    private HttpUtils() {
        // 私有构造器，防止实例化
    }

    /**
     * 发送 GET 请求（最简单形式）
     *
     * @param url 请求地址
     * @return 响应内容字符串
     * @throws Exception 网络异常或非 2xx 状态码
     */
    public static String get(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", DEFAULT_USER_AGENT)
                .GET()
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return response.body();
        } else {
            throw new RuntimeException("HTTP 请求失败，状态码: " + response.statusCode()
                    + ", 响应: " + response.body());
        }
    }

    /**
     * 发送 GET 请求（带请求头）
     *
     * @param url     请求地址
     * @param headers 请求头键值对
     * @return 响应内容字符串
     * @throws Exception 网络异常或非 2xx 状态码
     */
    public static String getWithHeaders(String url, Map<String, String> headers) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET();

        // 添加自定义请求头
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                builder.header(entry.getKey(), entry.getValue());
            }
        }

        // 如果没有设置 User-Agent，使用默认值
        if (headers == null || !headers.containsKey("User-Agent")) {
            builder.header("User-Agent", DEFAULT_USER_AGENT);
        }

        HttpRequest request = builder.build();
        HttpResponse<String> response = HTTP_CLIENT.send(request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return response.body();
        } else {
            throw new RuntimeException("HTTP 请求失败，状态码: " + response.statusCode()
                    + ", 响应: " + response.body());
        }
    }

    /**
     * 发送 GET 请求（带查询参数）
     *
     * @param baseUrl 基础地址
     * @param params  查询参数键值对
     * @return 响应内容字符串
     * @throws Exception 网络异常或非 2xx 状态码
     */
    public static String getWithParams(String baseUrl, Map<String, String> params) throws Exception {
        String fullUrl = buildUrlWithParams(baseUrl, params);
        return get(fullUrl);
    }

    /**
     * 发送 GET 请求（带查询参数和请求头）
     *
     * @param baseUrl 基础地址
     * @param params  查询参数键值对
     * @param headers 请求头键值对
     * @return 响应内容字符串
     * @throws Exception 网络异常或非 2xx 状态码
     */
    public static String get(String baseUrl, Map<String, String> params,
                             Map<String, String> headers) throws Exception {
        String fullUrl = buildUrlWithParams(baseUrl, params);
        return getWithHeaders(fullUrl, headers);
    }

    /**
     * 发送 GET 请求（带超时配置）
     *
     * @param url            请求地址
     * @param timeoutSeconds 超时时间（秒）
     * @return 响应内容字符串
     * @throws Exception 网络异常或非 2xx 状态码
     */
    public static String getWithTimeout(String url, int timeoutSeconds) throws Exception {
        HttpClient customClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", DEFAULT_USER_AGENT)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .GET()
                .build();

        HttpResponse<String> response = customClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return response.body();
        } else {
            throw new RuntimeException("HTTP 请求失败，状态码: " + response.statusCode());
        }
    }

    /**
     * 构建带参数的 URL
     *
     * @param baseUrl 基础地址
     * @param params  参数键值对
     * @return 完整 URL
     */
    private static String buildUrlWithParams(String baseUrl, Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return baseUrl;
        }

        StringBuilder urlBuilder = new StringBuilder(baseUrl);
        if (!baseUrl.contains("?")) {
            urlBuilder.append("?");
        } else if (!baseUrl.endsWith("?") && !baseUrl.endsWith("&")) {
            urlBuilder.append("&");
        }

        for (Map.Entry<String, String> entry : params.entrySet()) {
            urlBuilder.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                    .append("=")
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                    .append("&");
        }

        // 删除最后一个 &
        if (urlBuilder.charAt(urlBuilder.length() - 1) == '&') {
            urlBuilder.deleteCharAt(urlBuilder.length() - 1);
        }

        return urlBuilder.toString();
    }


    // ==================== POST 请求（同步） ====================

    /**
     * POST 发送 JSON 数据
     *
     * @param url         请求地址
     * @param requestBody 请求体对象（会自动转 JSON）
     * @return 响应字符串
     */
    public static String postJson(String url, Object requestBody) throws Exception {
        String jsonBody = OBJECT_MAPPER.writeValueAsString(requestBody);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    /**
     * POST 发送 JSON 数据（带自定义请求头）
     */
    public static String postJson(String url, Object requestBody, Map<String, String> headers) throws Exception {
        String jsonBody = OBJECT_MAPPER.writeValueAsString(requestBody);
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8));

        // 添加自定义请求头
        if (headers != null) {
            headers.forEach(builder::header);
        }

        HttpResponse<String> response = HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    /**
     * POST 发送表单数据（application/x-www-form-urlencoded）
     *
     * @param url      请求地址
     * @param formData 表单数据 Map
     * @return 响应字符串
     */
    public static String postForm(String url, Map<String, String> formData) throws Exception {
        String formBody = buildFormData(formData);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    /**
     * POST 发送原始字符串数据
     *
     * @param url         请求地址
     * @param contentType Content-Type 类型
     * @param body        请求体字符串
     */
    public static String postRaw(String url, String contentType, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS))
                .header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    /**
     * POST 发送 JSON 数据，并直接解析为指定类型
     */
    public static <T> T postJsonForObject(String url, Object requestBody, Class<T> responseType) throws Exception {
        String responseJson = postJson(url, requestBody);
        return OBJECT_MAPPER.readValue(responseJson, responseType);
    }

    /**
     * POST 发送 JSON 数据，并直接解析为复杂泛型类型（如 List<MyClass>）
     */
    public static <T> T postJsonForObject(String url, Object requestBody, TypeReference<T> typeRef) throws Exception {
        String responseJson = postJson(url, requestBody);
        return OBJECT_MAPPER.readValue(responseJson, typeRef);
    }

    // ==================== POST 请求（异步） ====================

    /**
     * 异步 POST 发送 JSON 数据
     */
    public static CompletableFuture<String> postJsonAsync(String url, Object requestBody) {
        try {
            String jsonBody = OBJECT_MAPPER.writeValueAsString(requestBody);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                    .build();

            return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(HttpResponse::body);
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * 异步 POST 发送表单数据
     */
    public static CompletableFuture<String> postFormAsync(String url, Map<String, String> formData) {
        String formBody = buildFormData(formData);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formBody, StandardCharsets.UTF_8))
                .build();

        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body);
    }


    /**
     * 构建表单数据字符串
     */
    private static String buildFormData(Map<String, String> formData) {
        if (formData == null || formData.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : formData.entrySet()) {
            if (!sb.isEmpty()) {
                sb.append("&");
            }
            sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                    .append("=")
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return sb.toString();
    }
}
