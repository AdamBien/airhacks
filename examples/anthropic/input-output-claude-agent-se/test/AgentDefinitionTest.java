import airhacks.yoda.transformation.control.AgentDefinition;
import org.json.JSONObject;

void main() {
    agentDeclaresTheFileToolsWithTheirRequiredParameters();
    environmentHasNoNetworkAccess();
}

void agentDeclaresTheFileToolsWithTheirRequiredParameters() {
    var tools = AgentDefinition.agent().getJSONArray("tools");
    assert tools.length() == 2 : "expected 2 tools but got " + tools.length();
    declares(tools.getJSONObject(0), "read_text_file", List.of("path"));
    declares(tools.getJSONObject(1), "write_text_file", List.of("content", "path"));
}

void declares(JSONObject tool, String name, List<String> parameters) {
    assert "custom".equals(tool.getString("type")) : "not a custom tool: " + tool;
    assert name.equals(tool.getString("name")) : "expected %s but got %s".formatted(name, tool.getString("name"));

    var schema = tool.getJSONObject("input_schema");
    var required = schema.getJSONArray("required").toList();
    assert parameters.equals(required) : "expected required %s but got %s".formatted(parameters, required);

    var properties = schema.getJSONObject("properties");
    assert Set.copyOf(parameters).equals(properties.keySet()) : "unexpected properties: " + properties;
    parameters.forEach(parameter -> isDescribedString(properties.getJSONObject(parameter)));
}

void isDescribedString(JSONObject property) {
    assert "string".equals(property.getString("type")) : "not a string: " + property;
    assert !property.getString("description").isBlank() : "description is missing: " + property;
}

void environmentHasNoNetworkAccess() {
    var networking = AgentDefinition.environment().getJSONObject("config").getJSONObject("networking");
    var expected = Map.<String, Object>of("type", "limited", "allow_package_managers", false, "allow_mcp_servers", false);
    assert expected.equals(networking.toMap()) : "expected %s but got %s".formatted(expected, networking.toMap());
}
