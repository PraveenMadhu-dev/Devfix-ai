package ai.devfix.troubleshooting;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestController
@RequestMapping("/api")
public class TroubleshootingController {
    private final TroubleshootingService troubleshootingService;

    public TroubleshootingController(TroubleshootingService troubleshootingService) {
        this.troubleshootingService = troubleshootingService;
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("ok", "DevFix AI is ready");
    }

    @GetMapping("/agents")
    public List<AgentDescriptor> agents() {
        return troubleshootingService.agents();
    }

    @PostMapping("/troubleshoot")
    public TroubleshootResponse troubleshoot(@RequestBody(required = false) TroubleshootRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required.");
        }

        return troubleshootingService.analyze(request);
    }

    public record HealthResponse(String status, String message) {
    }
}

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleBadRequest(IllegalArgumentException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiError(exception.getMessage()));
    }
}
