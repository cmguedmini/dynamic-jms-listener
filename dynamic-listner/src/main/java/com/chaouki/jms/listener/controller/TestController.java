package com.chaouki.jms.listener.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chaouki.jms.listener.service.JmsListenerService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {

	private final JmsListenerService jmsListenerService;

	public TestController(JmsListenerService jmsListenerService) {
		this.jmsListenerService = jmsListenerService;
	}

	@PostMapping("/send-message")
	public Map<String, String> sendTestMessage(@RequestParam String destination,
			@RequestParam(defaultValue = "Message de test") String message) {

		Map<String, String> response = new HashMap<>();

		try {
			jmsListenerService.sendTestMessage(destination, message);
			response.put("status", "success");
			response.put("message", "Message envoyé vers " + destination);
		} catch (Exception e) {
			response.put("status", "error");
			response.put("message", "Erreur lors de l'envoi: " + e.getMessage());
		}

		return response;
	}
}