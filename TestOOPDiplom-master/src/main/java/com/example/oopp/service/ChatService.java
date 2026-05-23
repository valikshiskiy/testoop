package com.example.oopp.service;

import com.example.oopp.model.ChatMessage;
import com.example.oopp.repository.ChatMessageRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ChatService {
    private final ChatMessageRepository chatMessageRepository;

    public ChatService(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
    }
    public List<ChatMessage> getMessages() {
        return chatMessageRepository.findAll();
    }
    public void addMessage(String sender, String content, String role) {
        chatMessageRepository.save(new ChatMessage(sender, content, role));
    }
    public void deleteMessage(Long id) {
        chatMessageRepository.deleteById(id);
    }
    public void clearAllMessages() {
        chatMessageRepository.deleteAll();
    }
}