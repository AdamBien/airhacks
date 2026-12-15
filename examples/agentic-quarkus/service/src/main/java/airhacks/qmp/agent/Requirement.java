package airhacks.qmp.agent;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [airhacks.qmp.agent] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Requirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When a developer asks a question a tool helps with, the BC shall return the answer of the language model as plain text.
        R1_1("R1.1", "When a developer asks a question a tool helps with, the BC shall return the answer of the language model as plain text."),
        /// When the agent uses a tool, the BC shall write the step to the log with the tool name, the inputs and the outcome.
        R1_2("R1.2", "When the agent uses a tool, the BC shall write the step to the log with the tool name, the inputs and the outcome."),
        /// When a developer asks a question no tool helps with, the BC shall return the answer of the language model without a step.
        R1_3("R1.3", "When a developer asks a question no tool helps with, the BC shall return the answer of the language model without a step."),
        /// When the agent answers without a tool, the BC shall write to the log that the agent used no tool.
        R1_4("R1.4", "When the agent answers without a tool, the BC shall write to the log that the agent used no tool."),
        /// If a tool rejects its inputs, then the BC shall write the rejection to the log as the outcome of the step.
        R1_5("R1.5", "If a tool rejects its inputs, then the BC shall write the rejection to the log as the outcome of the step."),
        /// If a tool rejects its inputs, then the BC shall give the rejection to the agent and let the agent continue.
        R1_6("R1.6", "If a tool rejects its inputs, then the BC shall give the rejection to the agent and let the agent continue."),
        /// If the agent needs more than 10 steps for one question, then the BC shall stop and state that no answer was reached.
        R1_7("R1.7", "If the agent needs more than 10 steps for one question, then the BC shall stop and state that no answer was reached."),
        /// If the language model is unavailable, then the BC shall report that the question cannot be answered right now.
        R1_8("R1.8", "If the language model is unavailable, then the BC shall report that the question cannot be answered right now."),
        /// If the question is missing or blank, then the BC shall reject the request and name the question.
        R1_9("R1.9", "If the question is missing or blank, then the BC shall reject the request and name the question."),
        /// The BC shall answer each question independently of every earlier question.
        R1_10("R1.10", "The BC shall answer each question independently of every earlier question.");

        private final String id;
        private final String statement;
        Rn(String id, String statement) { this.id = id; this.statement = statement; }
        public String statement() { return statement; }
        @Override public String toString() { return id; }
    }

    Rn[] value();
}
