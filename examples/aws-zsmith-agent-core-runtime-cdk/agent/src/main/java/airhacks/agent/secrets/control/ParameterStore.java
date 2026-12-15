package airhacks.agent.secrets.control;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ssm.SsmClient;

/// SecureString parameters of the AWS Systems Manager Parameter Store, addressed by ARN.
public interface ParameterStore {

    int REGION_INDEX = 3;

    static String secret(String parameterArn) {
        try (var ssm = SsmClient.builder().region(region(parameterArn)).build()) {
            return ssm.getParameter(request -> request.name(parameterArn).withDecryption(true))
                    .parameter()
                    .value();
        }
    }

    /// `arn:aws:ssm:<region>:<account>:parameter/<name>`
    static Region region(String parameterArn) {
        return Region.of(parameterArn.split(":")[REGION_INDEX]);
    }
}
