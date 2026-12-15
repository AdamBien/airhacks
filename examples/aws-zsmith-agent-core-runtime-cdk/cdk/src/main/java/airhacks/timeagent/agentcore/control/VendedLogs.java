package airhacks.timeagent.agentcore.control;

import java.util.List;
import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.services.bedrockagentcore.LogType;
import software.amazon.awscdk.services.bedrockagentcore.LoggingConfig;
import software.amazon.awscdk.services.bedrockagentcore.LoggingDestination;
import software.amazon.awscdk.services.logs.ILogGroup;
import software.amazon.awscdk.services.logs.LogGroup;
import software.amazon.awscdk.services.logs.RetentionDays;
import software.constructs.Construct;

/// Application logs (one record per invocation) and usage logs (resource consumption per session) are
/// [vended logs](https://docs.aws.amazon.com/bedrock-agentcore/latest/devguide/observability-configure.html),
/// delivered by the service — independent of what the container writes to stdout.
public interface VendedLogs {

    static List<LoggingConfig> configs(Construct scope, String appName) {
        var destination = LoggingDestination.cloudWatchLogs(logGroup(scope, appName));
        return List.of(
                config(LogType.APPLICATION_LOGS, destination),
                config(LogType.USAGE_LOGS, destination));
    }

    static LoggingConfig config(LogType logType, LoggingDestination destination) {
        return LoggingConfig.builder()
                .logType(logType)
                .destination(destination)
                .build();
    }

    static ILogGroup logGroup(Construct scope, String appName) {
        return LogGroup.Builder.create(scope, "VendedLogs")
                .logGroupName(logGroupName(appName))
                .retention(RetentionDays.ONE_WEEK)
                .removalPolicy(RemovalPolicy.DESTROY)
                .build();
    }

    static String logGroupName(String appName) {
        return "/aws/vendedlogs/bedrock-agentcore/%s".formatted(appName);
    }
}
