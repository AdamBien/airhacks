package airhacks;

import airhacks.timeagent.agentcore.boundary.AgentCoreStack;
import software.amazon.awscdk.App;
import software.amazon.awscdk.Tags;

public interface CDKApp {
    String appName = "timeagent";

    static void main(String... args) {

        var app = new App();
        Tags.of(app).add("project", "airhacks.live");
        Tags.of(app).add("environment", "workshops");
        Tags.of(app).add("application", appName);

        var configuration = new Configuration(appName);
        var stackProps = configuration.stackProperties();

        new AgentCoreStack(app, appName, stackProps);
        app.synth();
    }
}
