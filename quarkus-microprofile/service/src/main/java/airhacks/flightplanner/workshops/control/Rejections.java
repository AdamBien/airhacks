package airhacks.flightplanner.workshops.control;

import java.util.List;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/// The response of every rejection carries its reason as text, so the caller reads what was rejected.
public interface Rejections {

    static BadRequestException invalid(List<String> violations) {
        var reason = String.join(", ", violations);
        return new BadRequestException(reason, response(Status.BAD_REQUEST, reason));
    }

    static NotFoundException unknown(String reason) {
        return new NotFoundException(reason, response(Status.NOT_FOUND, reason));
    }

    static ClientErrorException conflict(String reason) {
        return new ClientErrorException(reason, response(Status.CONFLICT, reason));
    }

    static Response response(Status status, String reason) {
        return Response.status(status)
                .entity(reason)
                .type(MediaType.TEXT_PLAIN)
                .build();
    }
}
