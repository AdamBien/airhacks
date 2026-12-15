import airhacks.yoda.transformation.entity.AgentReference;

void main() throws IOException {
    var store = Files.createTempDirectory("yoda").resolve("agent.properties");
    var saved = new AgentReference("agent_1", "env_1").save(store);

    var loaded = AgentReference.load(store);
    assert saved.equals(loaded) : "expected %s but got %s".formatted(saved, loaded);
}
