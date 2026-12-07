package com.koraxdd.requestlab.execute;

import com.koraxdd.requestlab.execute.dto.ExecuteRequest;
import com.koraxdd.requestlab.execute.dto.ExecuteResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/execute")
public class ExecuteController {
    private final ExecuteService executeService;

    public ExecuteController(ExecuteService executeService) {
        this.executeService = executeService;
    }

    @PostMapping
    public ResponseEntity<ExecuteResponse> execute(@Valid @RequestBody ExecuteRequest executeRequest) {
        ExecuteResponse response = executeService.execute(executeRequest);
        
        return ResponseEntity.ok(response);
    }
}
