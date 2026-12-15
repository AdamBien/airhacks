package airhacks.timeagent.agentcore.boundary;

import static airhacks.timeagent.agentcore.Requirement.Rn.R1_1;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_2;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_3;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_4;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_5;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_6;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_7;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_8;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_9;
import airhacks.ConventionalDefaults;
import airhacks.timeagent.agentcore.Requirement;
import airhacks.timeagent.agentcore.control.ApiKeys;
import airhacks.timeagent.agentcore.control.Memories;
import airhacks.timeagent.agentcore.control.Runtimes;
import airhacks.timeagent.agentcore.control.VendedLogs;
import java.util.Map;
import software.amazon.awscdk.CfnOutput;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.constructs.Construct;

public class AgentCoreStack extends Stack {

    @Requirement({R1_1, R1_2, R1_3, R1_4, R1_5, R1_6, R1_7, R1_8, R1_9})
    public AgentCoreStack(Construct scope, String appName, StackProps stackProps) {
        super(scope, ConventionalDefaults.stackName(appName, "agentcore"), stackProps);
        var apiKey = ApiKeys.parameter(this, appName);
        var memory = Memories.facts(this, appName);
        var environment = Map.of(
                ApiKeys.PARAMETER_VARIABLE, apiKey.getParameterArn(),
                Memories.ARN_VARIABLE, memory.getMemoryArn());
        var runtime = Runtimes.timeAgent(this, appName, environment, VendedLogs.configs(this, appName));
        apiKey.grantRead(runtime);
        memory.grantWrite(runtime);
        memory.grantReadShortTermMemory(runtime);
        CfnOutput.Builder.create(this, "AgentRuntimeArn")
                .value(runtime.getAgentRuntimeArn())
                .build();
        CfnOutput.Builder.create(this, "AgentInvocationUri")
                .value(Runtimes.invocationUri(runtime))
                .build();
    }
}
