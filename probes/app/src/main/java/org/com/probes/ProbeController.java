package org.com.probes;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProbeController {

    private final DatabaseConnectionMock fakeDatabaseService;

    public ProbeController(DatabaseConnectionMock fakeDatabaseService) {
        this.fakeDatabaseService = fakeDatabaseService;
    }

    @GetMapping("/query")
    public ResponseEntity<String> query() throws InterruptedException {
        String result = fakeDatabaseService.query();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/startup")
    public ResponseEntity<String> startup() {
        if (fakeDatabaseService.isStarted()) {
            return ResponseEntity.ok("Application finished startup");
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Application still starting");
    }

    @GetMapping("/ready")
    public ResponseEntity<String> ready() {
        if (fakeDatabaseService.isReady()) {
            return ResponseEntity.ok("Application is ready");
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Application is not ready");
    }

    @GetMapping("/live")
    public ResponseEntity<String> live() {
        if (fakeDatabaseService.isAlive()) {
            return ResponseEntity.ok("Application is alive");
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Application is blocked");
    }

    @GetMapping("/state")
    public ResponseEntity<String> state() {
        String state = "started=" + fakeDatabaseService.isStarted()
                + ", ready=" + fakeDatabaseService.isReady()
                + ", alive=" + fakeDatabaseService.isAlive()
                + ", frozen=" + fakeDatabaseService.isFrozen()
                + ", usageCount=" + fakeDatabaseService.getUsageCount();

        return ResponseEntity.ok(state);
    }
}