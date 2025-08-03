package com.chaouki.jms.listener.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
public class JmsListenerService {

	private static final Logger logger = LoggerFactory.getLogger(JmsListenerService.class);

	private final JmsTemplate jmsTemplate;

	public JmsListenerService(JmsTemplate jmsTemplate) {
		this.jmsTemplate = jmsTemplate;
	}

	@JmsListener(destination = "order.queue", id = "orderListener")
	public void processOrderMessage(String message) {
		logger.info("Traitement du message de commande: {}", message);
		// Logique de traitement des commandes
	}

	@JmsListener(destination = "notification.queue", id = "notificationListener")
	public void processNotificationMessage(String message) {
		logger.info("Traitement du message de notification: {}", message);
		// Logique de traitement des notifications
	}

	@JmsListener(destination = "audit.queue", id = "auditListener")
	public void processAuditMessage(String message) {
		logger.info("Traitement du message d'audit: {}", message);
		// Logique de traitement d'audit
	}

	// Méthode utilitaire pour envoyer des messages de test
	public void sendTestMessage(String destination, String message) {
		jmsTemplate.convertAndSend(destination, message);
		logger.info("Message envoyé vers {}: {}", destination, message);
	}
}