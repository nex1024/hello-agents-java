package com.nex1024.helloagents.learn_02.tool;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/***
 * @author
 * createTime 2026-04-25  14:10
 * description 搜索工具
 */
public class SearchTool {


    public static String search(String query) {
        System.out.println("🔍 正在执行 [SerpApi] 网页搜索: " + query);

        String apiKey = System.getProperty("SERPAPI_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            return "错误: SERPAPI_API_KEY 未在环境变量中配置。";
        }

        HttpClient httpClient = HttpClient.newHttpClient();


        // 构建请求URL
        String url = String.format(
                "https://serpapi.com/search?engine=google&q=%s&api_key=%s&gl=cn&hl=zh-cn",
                urlEncode(query),
                apiKey
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .timeout(java.time.Duration.ofSeconds(30))
                .header("User-Agent", "SerpApi-Java-Client/1.0")
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                return "搜索时发生错误: HTTP " + response.statusCode();
            }

            String responseBody = response.body();

            Gson gson = new Gson();
            JsonObject results = gson.fromJson(responseBody, JsonObject.class);

            // 智能解析: 优先寻找最直接的答案
            // 1. answer_box_list
            if (results.has("answer_box_list") && results.get("answer_box_list").isJsonArray()) {
                JsonArray answerList = results.getAsJsonArray("answer_box_list");
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < answerList.size(); i++) {
                    if (i > 0) {
                        sb.append("\n");
                    }
                    sb.append(answerList.get(i).getAsString());
                }
                return sb.toString();
            }

            // 2. answer_box
            if (results.has("answer_box")) {
                JsonObject answerBox = results.getAsJsonObject("answer_box");
                if (answerBox.has("answer")) {
                    return answerBox.get("answer").getAsString();
                }
                // 有些answer_box可能包含snippet或其他字段
                if (answerBox.has("snippet")) {
                    return answerBox.get("snippet").getAsString();
                }
            }

            // 3. knowledge_graph
            if (results.has("knowledge_graph")) {
                JsonObject kg = results.getAsJsonObject("knowledge_graph");
                if (kg.has("description")) {
                    return kg.get("description").getAsString();
                }
                if (kg.has("attribute")) {
                    // 尝试获取属性值
                    JsonObject attr = kg.getAsJsonObject("attribute");
                    if (attr.has("value")) {
                        return attr.get("value").getAsString();
                    }
                }
            }

            // 4. organic_results (前三个)
            if (results.has("organic_results") && results.get("organic_results").isJsonArray()) {
                JsonArray organic = results.getAsJsonArray("organic_results");
                if (!organic.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    int maxResults = Math.min(3, organic.size());
                    for (int i = 0; i < maxResults; i++) {
                        if (i > 0) {
                            sb.append("\n\n");
                        }
                        JsonObject item = organic.get(i).getAsJsonObject();
                        String title = item.has("title") ? item.get("title").getAsString() : "";
                        String snippet = item.has("snippet") ? item.get("snippet").getAsString() : "";
                        sb.append("[").append(i + 1).append("] ").append(title).append("\n").append(snippet);
                    }
                    return sb.toString();
                }
            }

            // 5. 尝试获取 top_stories 或 news_results
            if (results.has("top_stories") && results.get("top_stories").isJsonArray()) {
                JsonArray stories = results.getAsJsonArray("top_stories");
                if (!stories.isEmpty()) {
                    StringBuilder sb = new StringBuilder("相关新闻：\n");
                    int maxResults = Math.min(3, stories.size());
                    for (int i = 0; i < maxResults; i++) {
                        if (i > 0) {
                            sb.append("\n");
                        }
                        JsonObject story = stories.get(i).getAsJsonObject();
                        String title = story.has("title") ? story.get("title").getAsString() : "";
                        sb.append("• ").append(title);
                    }
                    return sb.toString();
                }
            }

            return "对不起，没有找到关于 '" + query + "' 的信息。";

        } catch (java.net.SocketTimeoutException e) {
            return "搜索时发生错误: 请求超时";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "搜索时发生错误: 线程被中断";
        } catch (Exception e) {
            return "搜索时发生错误: " + e.getMessage();
        }
    }

    /**
     * URL编码
     */
    private static String urlEncode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
