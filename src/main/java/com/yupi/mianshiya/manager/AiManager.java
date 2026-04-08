package com.yupi.mianshiya.manager;

import cn.hutool.core.collection.CollUtil;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionChoice;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionRequest;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import com.volcengine.ark.runtime.service.ArkService;
import com.yupi.mianshiya.common.ErrorCode;
import com.yupi.mianshiya.config.AiConfig;
import com.yupi.mianshiya.exception.BusinessException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 通用 AI 调用类
 */
@Service
public class AiManager {

    @Resource
    private ArkService aiService;

    @Resource
    private AiConfig aiConfig;

    /**
     * 获取默认模型
     */
    private String getDefaultModel() {
        String model = aiConfig.getModel();
        if (model == null || model.trim().isEmpty()) {
            return "deepseek-v3-241226";
        }
        return model;
    }

    /**
     * 只传用户提示词
     */
    public String doChat(String userPrompt) {
        return doChat("", userPrompt, getDefaultModel());
    }

    /**
     * 传 systemPrompt 和 userPrompt
     */
    public String doChat(String systemPrompt, String userPrompt) {
        return doChat(systemPrompt, userPrompt, getDefaultModel());
    }

    /**
     * 核心调用方法
     */
    public String doChat(String systemPrompt, String userPrompt, String model) {
        List<ChatMessage> messages = new ArrayList<>();

        if (systemPrompt != null && !systemPrompt.trim().isEmpty()) {
            ChatMessage systemMessage = ChatMessage.builder()
                    .role(ChatMessageRole.SYSTEM)
                    .content(systemPrompt)
                    .build();
            messages.add(systemMessage);
        }

        ChatMessage userMessage = ChatMessage.builder()
                .role(ChatMessageRole.USER)
                .content(userPrompt)
                .build();
        messages.add(userMessage);

        return doChat(messages, model);
    }

    /**
     * 自定义消息列表，使用默认模型
     */
    public String doChat(List<ChatMessage> messages) {
        return doChat(messages, getDefaultModel());
    }

    /**
     * 自定义消息列表
     */
    public String doChat(List<ChatMessage> messages, String model) {
        try {
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model(model)
                    .messages(messages)
                    .build();

            List<ChatCompletionChoice> choices =
                    aiService.createChatCompletion(request).getChoices();

            if (CollUtil.isNotEmpty(choices)
                    && choices.get(0) != null
                    && choices.get(0).getMessage() != null
                    && choices.get(0).getMessage().getContent() != null) {
                return String.valueOf(choices.get(0).getMessage().getContent());
            }

            throw new BusinessException(ErrorCode.OPERATION_ERROR, "AI 调用失败，没有返回结果");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "AI 调用失败：" + e.getMessage());
        }
    }
}