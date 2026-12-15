package airhacks;

import airhacks.agent.runtime.boundary.AgentRuntime;
import airhacks.agent.secrets.boundary.Secrets;

public interface App {

    static void main(String... args) {
        Secrets.provideApiKey();
        AgentRuntime.serve();
    }

}
