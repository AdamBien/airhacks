package airhacks.timeagent.agentcore;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [airhacks.timeagent.agentcore] — do not edit.
/// Marks the boundary method, stack constructor, or test that realizes the given requirement statements.
@Documented
@Target({ElementType.METHOD, ElementType.CONSTRUCTOR})
@Retention(RetentionPolicy.RUNTIME)
public @interface Requirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When the infrastructure is synthesized, the BC shall declare an agent runtime hosting the agent's container image.
        R1_1("R1.1", "When the infrastructure is synthesized, the BC shall declare an agent runtime hosting the agent's container image."),
        /// The BC shall target ARM64 for the agent's container image.
        R1_2("R1.2", "The BC shall target ARM64 for the agent's container image."),
        /// The BC shall run the runtime under a least-privilege execution role.
        R1_3("R1.3", "The BC shall run the runtime under a least-privilege execution role."),
        /// The BC shall expose the provisioned runtime's identity as a deployment output.
        R1_4("R1.4", "The BC shall expose the provisioned runtime's identity as a deployment output."),
        /// The BC shall grant the runtime read access to the LLM API key held in the secret parameter store and tell the runtime where to find it.
        R1_5("R1.5", "The BC shall grant the runtime read access to the LLM API key held in the secret parameter store and tell the runtime where to find it."),
        /// The BC shall deliver the traces of the runtime's invocations to the tracing service.
        R1_6("R1.6", "The BC shall deliver the traces of the runtime's invocations to the tracing service."),
        /// The BC shall deliver the runtime's application logs and usage logs to a log group that the BC owns.
        R1_7("R1.7", "The BC shall deliver the runtime's application logs and usage logs to a log group that the BC owns."),
        /// The BC shall provision a memory that keeps the agent's events for 30 days.
        R1_8("R1.8", "The BC shall provision a memory that keeps the agent's events for 30 days."),
        /// The BC shall grant the runtime write and read access to the events of the memory and tell the runtime where to find it.
        R1_9("R1.9", "The BC shall grant the runtime write and read access to the events of the memory and tell the runtime where to find it.");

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
