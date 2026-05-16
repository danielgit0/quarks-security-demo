package com.secure.backend.config.error;

import com.demo.backend.model.ErrorMessageEntry;
import com.demo.backend.model.ErrorMessageMeta;
import io.quarkus.logging.Log;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.StatusType;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.xml.bind.ValidationException;
import org.jspecify.annotations.NonNull;

/** The type Custom quarkus error handler. */
@Provider
public class CustomQuarkusErrorHandler implements ExceptionMapper<Exception> {

  private static final String QUERY_STRING_DELIMITER = "?";
  private static final String ERROR_MESSAGE_FORMAT = "HTTP Request to {0} failed";

  /** The Uri info. */
  @Context UriInfo uriInfo;

  @Override
  public Response toResponse(Exception exception) {

    String path;
    if (uriInfo.getRequestUri().getQuery() != null) {
      path =
          uriInfo.getRequestUri().getPath()
              + QUERY_STRING_DELIMITER
              + uriInfo.getRequestUri().getQuery();
    } else {
      path = uriInfo.getRequestUri().getPath();
    }

    Response.StatusType status;

    if (exception instanceof WebApplicationException) {
      status = ((WebApplicationException) exception).getResponse().getStatusInfo();
    } else if (exception instanceof IllegalArgumentException
        || exception instanceof ValidationException) {
      status = Response.Status.BAD_REQUEST;
    } else {
      status = Response.Status.INTERNAL_SERVER_ERROR;
    }

    if (status.getStatusCode() < Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()) {
      Log.warnv(exception, ERROR_MESSAGE_FORMAT, path);
    } else {
      Log.errorv(exception, ERROR_MESSAGE_FORMAT, path);
    }

    ErrorMessageEntry messageEntry = getErrorMessageEntry(exception, status);

    return Response.status(status)
        .type(MediaType.APPLICATION_JSON_TYPE)
        .entity(messageEntry)
        .build();
  }

  private @NonNull ErrorMessageEntry getErrorMessageEntry(Exception exception, StatusType status) {
    ErrorMessageMeta errorMessageMeta = new ErrorMessageMeta();

    errorMessageMeta.setRequestUri(uriInfo.getPath());
    errorMessageMeta.setQueryString(uriInfo.getRequestUri().getQuery());
    errorMessageMeta.setException(exception.getClass().getSimpleName());

    ErrorMessageEntry messageEntry = new ErrorMessageEntry();
    messageEntry.setStatus(status.getStatusCode());
    messageEntry.setTitle(
        status.getReasonPhrase().isBlank()
            ? exception.getClass().getSimpleName()
            : status.getReasonPhrase());
    messageEntry.setDetail(exception.getMessage());
    messageEntry.setCause(
        exception.getCause() != null ? exception.getCause().getLocalizedMessage() : null);
    messageEntry.setMeta(errorMessageMeta);
    return messageEntry;
  }
}
