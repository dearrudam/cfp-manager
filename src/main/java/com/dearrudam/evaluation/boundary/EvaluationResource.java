package com.dearrudam.evaluation.boundary;

import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_1;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_2;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_3;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_4;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_5;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_6;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_7;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_8;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_9;

import com.dearrudam.evaluation.EvaluationRequirement;
import com.dearrudam.evaluation.control.Evaluations;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/proposals/{proposalId}/evaluations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EvaluationResource {

    @Inject
    Evaluations evaluations;

    @Inject
    JsonWebToken jwt;

    @POST
    @Authenticated
    @EvaluationRequirement({ R1_1, R1_2, R1_3, R1_4, R1_5, R1_6, R1_7, R1_8, R1_9 })
    public Response submitEvaluation(@PathParam("proposalId") UUID proposalId,
            @Valid @NotNull EvaluationSubmitRequest request) {
        var evaluation = evaluations.submit(jwt.getName(), proposalId, request.score());
        return Response.status(Response.Status.CREATED)
                .entity(new EvaluationResponse(evaluation.id, evaluation.proposal.id, evaluation.score))
                .build();
    }
}
