package com.chaouki.jms.listener.actuator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.annotation.WriteOperation;
import org.springframework.jms.config.JmsListenerEndpointRegistry;
import org.springframework.jms.listener.MessageListenerContainer;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
@Endpoint(id = "jms-listeners")
public class JmsListenerActuator {
    
    private static final Logger logger = LoggerFactory.getLogger(JmsListenerActuator.class);
    
    private final JmsListenerEndpointRegistry registry;
    
    public JmsListenerActuator(JmsListenerEndpointRegistry registry) {
        this.registry = registry;
    }
    
    @ReadOperation
    public Map<String, Object> getAllListeners() {
        Map<String, Object> result = new HashMap<>();
        Set<String> listenerIds = registry.getListenerContainerIds();
        
        Map<String, Object> listeners = new HashMap<>();
        for (String listenerId : listenerIds) {
            MessageListenerContainer container = registry.getListenerContainer(listenerId);
            Map<String, Object> listenerInfo = new HashMap<>();
            listenerInfo.put("running", container != null && container.isRunning());
            listenerInfo.put("autoStartup", container != null && container.isAutoStartup());
            listeners.put(listenerId, listenerInfo);
        }
        
        result.put("listeners", listeners);
        result.put("totalListeners", listenerIds.size());
        
        return result;
    }
    
    @WriteOperation
    public Map<String, String> controlListener(String listenerId, String action) {
        Map<String, String> result = new HashMap<>();
        
        if (listenerId == null || listenerId.trim().isEmpty()) {
            result.put("status", "error");
            result.put("message", "L'ID du listener est requis");
            return result;
        }
        
        MessageListenerContainer container = registry.getListenerContainer(listenerId);
        
        if (container == null) {
            result.put("status", "error");
            result.put("message", "Listener avec l'ID '" + listenerId + "' non trouvé");
            return result;
        }
        
        try {
            ListenerAction listenerAction = ListenerAction.fromString(action);
            
            switch (listenerAction) {
                case START:
                    if (!container.isRunning()) {
                        container.start();
                        logger.info("Listener '{}' démarré", listenerId);
                        result.put("status", "success");
                        result.put("message", "Listener '" + listenerId + "' démarré avec succès");
                    } else {
                        result.put("status", "info");
                        result.put("message", "Listener '" + listenerId + "' est déjà en cours d'exécution");
                    }
                    break;
                    
                case STOP:
                    if (container.isRunning()) {
                        container.stop();
                        logger.info("Listener '{}' arrêté", listenerId);
                        result.put("status", "success");
                        result.put("message", "Listener '" + listenerId + "' arrêté avec succès");
                    } else {
                        result.put("status", "info");
                        result.put("message", "Listener '" + listenerId + "' est déjà arrêté");
                    }
                    break;
                    
                case RESTART:
                    container.stop();
                    container.start();
                    logger.info("Listener '{}' redémarré", listenerId);
                    result.put("status", "success");
                    result.put("message", "Listener '" + listenerId + "' redémarré avec succès");
                    break;
            }
        } catch (IllegalArgumentException e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
        } catch (Exception e) {
            logger.error("Erreur lors du contrôle du listener '{}': {}", listenerId, e.getMessage());
            result.put("status", "error");
            result.put("message", "Erreur lors de l'exécution de l'action: " + e.getMessage());
        }
        
        return result;
    }
}