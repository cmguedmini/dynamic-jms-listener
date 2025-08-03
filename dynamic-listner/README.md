# JMS Listener Control avec Spring Boot

## Description

Ce projet Spring Boot permet de contrôler dynamiquement les listeners JMS (activation/désactivation) via un endpoint actuator personnalisé. L'application utilise ActiveMQ embarqué et expose un endpoint `/actuator/jms-listeners` qui permet de visualiser l'état de tous les listeners JMS et de les contrôler individuellement en spécifiant leur ID. Le système comprend trois listeners d'exemple (orderListener, notificationListener, auditListener) qui traitent respectivement les messages de commandes, notifications et audit. Pour tester le fonctionnement, vous pouvez envoyer des messages via l'endpoint `/api/test/send-message`, puis utiliser l'actuator pour arrêter/démarrer des listeners spécifiques et observer que seuls les listeners actifs traitent les nouveaux messages.

## Démarrage rapide

1. **Compiler et lancer l'application :**
   ```bash
   mvn spring-boot:run
   ```

2. **Vérifier l'état des listeners :**
   ```bash
   curl http://localhost:8080/actuator/jms-listeners
   ```

3. **Arrêter un listener spécifique :**
   ```bash
   curl -X POST "http://localhost:8080/actuator/jms-listeners" \
        -H "Content-Type: application/json" \
        -d '{"listenerId": "orderListener", "action": "stop"}'
   ```

4. **Redémarrer un listener :**
   ```bash
   curl -X POST "http://localhost:8080/actuator/jms-listeners" \
        -H "Content-Type: application/json" \
        -d '{"listenerId": "orderListener", "action": "start"}'
   ```

5. **Envoyer un message de test :**
   ```bash
   curl -X POST "http://localhost:8080/api/test/send-message" \
        -d "destination=order.queue&message=Test message"
   ```

## Endpoints disponibles

### Actuator JMS Listeners
- **GET** `/actuator/jms-listeners` - Affiche l'état de tous les listeners
- **POST** `/actuator/jms-listeners` - Contrôle un listener (paramètres: `listenerId`, `action`)

### API de test
- **POST** `/api/test/send-message` - Envoie un message de test (paramètres: `destination`, `message`)

## Actions supportées
- `start` - Démarre un listener arrêté  
- `stop` - Arrête un listener en cours d'exécution  
- `restart` - Redémarre un listener

Les actions sont maintenant gérées via une énumération `ListenerAction` qui garantit la validation et la cohérence des actions disponibles.

## Listeners configurés
- `orderListener` - Écoute la queue `order.queue`
- `notificationListener` - Écoute la queue `notification.queue`
- `auditListener` - Écoute la queue `audit.queue`