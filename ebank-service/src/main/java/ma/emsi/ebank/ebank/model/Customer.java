package ma.emsi.ebank.ebank.model;

/** Représentation locale du client géré par Customer-Service (récupéré via OpenFeign). */
public record Customer(Long id, String name, String email) { }
