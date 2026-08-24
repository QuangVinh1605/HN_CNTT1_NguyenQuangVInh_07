package org.example.hackathon_de07.tools;

import org.example.hackathon_de07.service.RAGService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class RestaurantInfoTool {

    private final RAGService ragService;

    public RestaurantInfoTool(RAGService ragService) {
        this.ragService = ragService;
    }

    @Tool(name = "getRestaurantInfo", description = "Dùng khi khách hỏi thông tin chung về nhà hàng như địa chỉ, giờ mở cửa, chính sách, thanh toán, giao hàng, hotline, website hoặc các thông tin FAQ.")
    public String getRestaurantInfo(@ToolParam(description = "Câu hỏi của khách hàng về thông tin nhà hàng") String question) {
        return ragService.searchRestaurantInfo(question);
    }
}