package com.chaouki.jms.listener.actuator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jms.config.JmsListenerEndpointRegistry;
import org.springframework.jms.listener.MessageListenerContainer;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JmsListenerActuatorTest {

	@Mock
	private JmsListenerEndpointRegistry registry;

	@Mock
	private MessageListenerContainer container;

	private JmsListenerActuator actuator;

	@BeforeEach
	void setUp() {
		actuator = new JmsListenerActuator(registry);
	}

	@Test
	void testGetAllListeners_WithMultipleListeners() {
		// Given
		Set<String> listenerIds = Set.of("orderListener", "notificationListener", "auditListener");
		when(registry.getListenerContainerIds()).thenReturn(listenerIds);

		MessageListenerContainer runningContainer = mock(MessageListenerContainer.class);
		MessageListenerContainer stoppedContainer = mock(MessageListenerContainer.class);
		MessageListenerContainer autoStartupContainer = mock(MessageListenerContainer.class);

		when(registry.getListenerContainer("orderListener")).thenReturn(runningContainer);
		when(registry.getListenerContainer("notificationListener")).thenReturn(stoppedContainer);
		when(registry.getListenerContainer("auditListener")).thenReturn(autoStartupContainer);

		when(runningContainer.isRunning()).thenReturn(true);
		when(runningContainer.isAutoStartup()).thenReturn(true);

		when(stoppedContainer.isRunning()).thenReturn(false);
		when(stoppedContainer.isAutoStartup()).thenReturn(true);

		when(autoStartupContainer.isRunning()).thenReturn(true);
		when(autoStartupContainer.isAutoStartup()).thenReturn(false);

		// When
		Map<String, Object> result = actuator.getAllListeners();

		// Then
		assertEquals(3, result.get("totalListeners"));

		@SuppressWarnings("unchecked")
		Map<String, Object> listeners = (Map<String, Object>) result.get("listeners");
		assertEquals(3, listeners.size());

		@SuppressWarnings("unchecked")
		Map<String, Object> orderInfo = (Map<String, Object>) listeners.get("orderListener");
		assertTrue((Boolean) orderInfo.get("running"));
		assertTrue((Boolean) orderInfo.get("autoStartup"));

		@SuppressWarnings("unchecked")
		Map<String, Object> notificationInfo = (Map<String, Object>) listeners.get("notificationListener");
		assertFalse((Boolean) notificationInfo.get("running"));
		assertTrue((Boolean) notificationInfo.get("autoStartup"));

		@SuppressWarnings("unchecked")
		Map<String, Object> auditInfo = (Map<String, Object>) listeners.get("auditListener");
		assertTrue((Boolean) auditInfo.get("running"));
		assertFalse((Boolean) auditInfo.get("autoStartup"));
	}

	@Test
	void testGetAllListeners_WithNoListeners() {
		// Given
		when(registry.getListenerContainerIds()).thenReturn(Set.of());

		// When
		Map<String, Object> result = actuator.getAllListeners();

		// Then
		assertEquals(0, result.get("totalListeners"));

		@SuppressWarnings("unchecked")
		Map<String, Object> listeners = (Map<String, Object>) result.get("listeners");
		assertTrue(listeners.isEmpty());
	}

	@Test
	void testControlListener_StartSuccess() {
		// Given
		String listenerId = "orderListener";
		when(registry.getListenerContainer(listenerId)).thenReturn(container);
		when(container.isRunning()).thenReturn(false);

		// When
		Map<String, String> result = actuator.controlListener(listenerId, "start");

		// Then
		assertEquals("success", result.get("status"));
		assertEquals("Listener 'orderListener' démarré avec succès", result.get("message"));
		verify(container).start();
	}

	@Test
	void testControlListener_StartAlreadyRunning() {
		// Given
		String listenerId = "orderListener";
		when(registry.getListenerContainer(listenerId)).thenReturn(container);
		when(container.isRunning()).thenReturn(true);

		// When
		Map<String, String> result = actuator.controlListener(listenerId, "start");

		// Then
		assertEquals("info", result.get("status"));
		assertEquals("Listener 'orderListener' est déjà en cours d'exécution", result.get("message"));
		verify(container, never()).start();
	}

	@Test
	void testControlListener_StopSuccess() {
		// Given
		String listenerId = "orderListener";
		when(registry.getListenerContainer(listenerId)).thenReturn(container);
		when(container.isRunning()).thenReturn(true);

		// When
		Map<String, String> result = actuator.controlListener(listenerId, "stop");

		// Then
		assertEquals("success", result.get("status"));
		assertEquals("Listener 'orderListener' arrêté avec succès", result.get("message"));
		verify(container).stop();
	}

	@Test
	void testControlListener_StopAlreadyStopped() {
		// Given
		String listenerId = "orderListener";
		when(registry.getListenerContainer(listenerId)).thenReturn(container);
		when(container.isRunning()).thenReturn(false);

		// When
		Map<String, String> result = actuator.controlListener(listenerId, "stop");

		// Then
		assertEquals("info", result.get("status"));
		assertEquals("Listener 'orderListener' est déjà arrêté", result.get("message"));
		verify(container, never()).stop();
	}

	@Test
	void testControlListener_RestartSuccess() {
		// Given
		String listenerId = "orderListener";
		when(registry.getListenerContainer(listenerId)).thenReturn(container);

		// When
		Map<String, String> result = actuator.controlListener(listenerId, "restart");

		// Then
		assertEquals("success", result.get("status"));
		assertEquals("Listener 'orderListener' redémarré avec succès", result.get("message"));
		verify(container).stop();
		verify(container).start();
	}

	@Test
	void testControlListener_InvalidAction() {
		// Given
		String listenerId = "orderListener";
		when(registry.getListenerContainer(listenerId)).thenReturn(container);

		// When
		Map<String, String> result = actuator.controlListener(listenerId, "invalid");

		// Then
		assertEquals("error", result.get("status"));
		assertTrue(result.get("message").contains("Action non supportée"));
		assertTrue(result.get("message").contains("start, stop, restart"));
	}

	@Test
	void testControlListener_EmptyListenerId() {
		// When
		Map<String, String> result = actuator.controlListener("", "start");

		// Then
		assertEquals("error", result.get("status"));
		assertEquals("L'ID du listener est requis", result.get("message"));
	}

	@Test
	void testControlListener_NullListenerId() {
		// When
		Map<String, String> result = actuator.controlListener(null, "start");

		// Then
		assertEquals("error", result.get("status"));
		assertEquals("L'ID du listener est requis", result.get("message"));
	}

	@Test
	void testControlListener_ListenerNotFound() {
		// Given
		String listenerId = "nonExistentListener";
		when(registry.getListenerContainer(listenerId)).thenReturn(null);

		// When
		Map<String, String> result = actuator.controlListener(listenerId, "start");

		// Then
		assertEquals("error", result.get("status"));
		assertEquals("Listener avec l'ID 'nonExistentListener' non trouvé", result.get("message"));
	}

	@Test
	void testControlListener_ExceptionDuringStart() {
		// Given
		String listenerId = "orderListener";
		when(registry.getListenerContainer(listenerId)).thenReturn(container);
		when(container.isRunning()).thenReturn(false);
		doThrow(new RuntimeException("Erreur de démarrage")).when(container).start();

		// When
		Map<String, String> result = actuator.controlListener(listenerId, "start");

		// Then
		assertEquals("error", result.get("status"));
		assertTrue(result.get("message").contains("Erreur lors de l'exécution de l'action"));
		assertTrue(result.get("message").contains("Erreur de démarrage"));
	}

	@Test
	void testControlListener_ExceptionDuringStop() {
		// Given
		String listenerId = "orderListener";
		when(registry.getListenerContainer(listenerId)).thenReturn(container);
		when(container.isRunning()).thenReturn(true);
		doThrow(new RuntimeException("Erreur d'arrêt")).when(container).stop();

		// When
		Map<String, String> result = actuator.controlListener(listenerId, "stop");

		// Then
		assertEquals("error", result.get("status"));
		assertTrue(result.get("message").contains("Erreur lors de l'exécution de l'action"));
		assertTrue(result.get("message").contains("Erreur d'arrêt"));
	}

	@Test
	void testGetAllListeners_WithNullContainer() {
		// Given
		Set<String> listenerIds = Set.of("orderListener");
		when(registry.getListenerContainerIds()).thenReturn(listenerIds);
		when(registry.getListenerContainer("orderListener")).thenReturn(null);

		// When
		Map<String, Object> result = actuator.getAllListeners();

		// Then
		assertEquals(1, result.get("totalListeners"));

		@SuppressWarnings("unchecked")
		Map<String, Object> listeners = (Map<String, Object>) result.get("listeners");

		@SuppressWarnings("unchecked")
		Map<String, Object> orderInfo = (Map<String, Object>) listeners.get("orderListener");
		assertFalse((Boolean) orderInfo.get("running"));
		assertFalse((Boolean) orderInfo.get("autoStartup"));
	}
}