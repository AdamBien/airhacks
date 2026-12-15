package airhacks.yoda.transformation.entity;

import module java.base;

public record AgentReference(String agentId, String environmentId) {

    static String AGENT_ID = "agent.id";
    static String ENVIRONMENT_ID = "environment.id";

    public static AgentReference load(Path store) {
        var properties = new Properties();
        try {
            properties.load(new StringReader(Files.readString(store)));
        } catch (IOException e) {
            throw new UncheckedIOException("cannot load " + store, e);
        }
        return new AgentReference(properties.getProperty(AGENT_ID), properties.getProperty(ENVIRONMENT_ID));
    }

    public AgentReference save(Path store) {
        try {
            Files.writeString(store, asProperties());
        } catch (IOException e) {
            throw new UncheckedIOException("cannot save " + store, e);
        }
        return this;
    }

    String asProperties() {
        return """
                %s=%s
                %s=%s
                """.formatted(AGENT_ID, this.agentId, ENVIRONMENT_ID, this.environmentId);
    }
}
