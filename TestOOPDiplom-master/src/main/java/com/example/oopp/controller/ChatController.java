package com.example.oopp.controller;

import com.example.oopp.service.ChatService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/chat")
public class ChatController {
    @Autowired private ChatService chatService;
    @PostMapping("/send")
    public String sendMessage(@RequestParam String content, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return "redirect:/login";
        String role = "STUDENT";
        if (session.getAttribute("admin") != null) role = "ADMIN";
        else if (session.getAttribute("teacher") != null) role = "TEACHER";
        chatService.addMessage(username, content, role);
        String referer = (String) session.getAttribute("lastPage");
        return "redirect:" + (referer != null ? referer : "/student");
    }
    @GetMapping("/delete/{id}")
    @ResponseBody
    public org.springframework.http.ResponseEntity<String> deleteMessage(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("admin") != null || session.getAttribute("teacher") != null) {
            chatService.deleteMessage(id);
            return org.springframework.http.ResponseEntity.ok("Deleted");
        }
        return org.springframework.http.ResponseEntity.status(403).body("Error");
    }
    @GetMapping("/updates")
    public String getChatUpdates(Model model) {
        model.addAttribute("messages", chatService.getMessages());
        return "fragments :: messageList";
    }
}