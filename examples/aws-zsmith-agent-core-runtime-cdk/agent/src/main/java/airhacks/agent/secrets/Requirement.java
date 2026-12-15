package airhacks.agent.secrets;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [airhacks.agent.secrets] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Requirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When the agent starts in a deployment, the BC shall read the LLM API key from the secret parameter the deployment names.
        R1_1("R1.1", "When the agent starts in a deployment, the BC shall read the LLM API key from the secret parameter the deployment names."),
        /// The BC shall hand the API key to the agent as configuration, never persist or log it.
        R1_2("R1.2", "The BC shall hand the API key to the agent as configuration, never persist or log it."),
        /// If the deployment names no secret parameter, then the BC shall leave the agent's configuration untouched.
        R1_3("R1.3", "If the deployment names no secret parameter, then the BC shall leave the agent's configuration untouched."),
        /// The BC shall read the secret from the region the parameter lives in.
        R1_4("R1.4", "The BC shall read the secret from the region the parameter lives in.");

        private final String id;
        private final String statement;

        Rn(String id, String statement) {
            this.id = id;
            this.statement = statement;
        }

        public String statement() {
            return statement;
        }

        @Override
        public String toString() {
            return id;
        }
    }

    Rn[] value();
}
