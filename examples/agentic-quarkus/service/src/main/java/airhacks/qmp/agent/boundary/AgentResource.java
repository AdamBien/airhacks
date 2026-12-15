package airhacks.qmp.agent.boundary;

import static airhacks.qmp.agent.Requirement.Rn.*;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import airhacks.qmp.agent.Requirement;
import airhacks.qmp.agent.control.Agent;
import airhacks.qmp.agent.control.StepLog;
import dev.langchain4j.exception.LangChain4jException;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("agent")
@ApplicationScoped
@Produces(MediaType.TEXT_PLAIN)
@Consumes(MediaType.TEXT_PLAIN)
public class AgentResource {

    static final int BAD_REQUEST = 400;
    static final int UNPROCESSABLE = 422;
    static final int UNAVAILABLE = 503;
    static final System.Logger LOGGER = System.getLogger(AgentResource.class.getName());

    @Inject
    Agent agent;

    @Inject
    StepLog stepLog;

    @POST
    @RunOnVirtualThread
    @Requirement({ R1_1, R1_2, R1_3, R1_4, R1_5, R1_6, R1_7, R1_8, R1_9, R1_10 })
    public Response askQuestion(String question) {
        if (question == null || question.isBlank()) {
            throw new BadRequestException(plainText(BAD_REQUEST, "the question is missing or blank"));
        }
        try {
            var result = this.agent.answer(question);
            this.stepLog.answered(result);
            return Response.ok(result.content()).build();
        } catch (RuntimeException failure) {
            if (isStepLimitExceeded(failure)) {
                return plainText(UNPROCESSABLE, "no answer was reached within %d steps".formatted(Agent.MAX_STEPS));
            }
            throw failure;
        }
    }

    /// The extension reports an exceeded limit as a plain `RuntimeException`,
    /// so its message is the only thing that tells it apart.
    static boolean isStepLimitExceeded(RuntimeException failure) {
        return failure.getClass() == RuntimeException.class
                && String.valueOf(failure.getMessage()).contains("exceeded %d sequential tool executions".formatted(Agent.MAX_STEPS));
    }

    static Response plainText(int status, String message) {
        return Response.status(status)
                .type(MediaType.TEXT_PLAIN)
                .entity(message)
                .build();
    }

    @ServerExceptionMapper
    Response modelUnavailable(LangChain4jException failure) {
        LOGGER.log(System.Logger.Level.WARNING, "the language model is unavailable", failure);
        return plainText(UNAVAILABLE, "the question cannot be answered right now");
    }
}
