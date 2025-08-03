package com.chaouki.jms.listener.actuator;

public enum ListenerAction {
	START("start", "Démarre le listener"), STOP("stop", "Arrête le listener"),
	RESTART("restart", "Redémarre le listener");

	private final String value;
	private final String description;

	ListenerAction(String value, String description) {
		this.value = value;
		this.description = description;
	}

	public String getValue() {
		return value;
	}

	public String getDescription() {
		return description;
	}

	public static ListenerAction fromString(String action) {
		if (action == null || action.trim().isEmpty()) {
			throw new IllegalArgumentException("L'action ne peut pas être vide");
		}

		for (ListenerAction listenerAction : ListenerAction.values()) {
			if (listenerAction.value.equalsIgnoreCase(action.trim())) {
				return listenerAction;
			}
		}

		throw new IllegalArgumentException(
				"Action non supportée: " + action + ". Actions disponibles: " + getAvailableActions());
	}

	public static String getAvailableActions() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < values().length; i++) {
			sb.append(values()[i].value);
			if (i < values().length - 1) {
				sb.append(", ");
			}
		}
		return sb.toString();
	}
}
