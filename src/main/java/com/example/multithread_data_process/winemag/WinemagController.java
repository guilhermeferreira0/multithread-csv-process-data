package com.example.multithread_data_process.winemag;

import com.example.multithread_data_process.winemag.services.ResponseDTO;
import com.example.multithread_data_process.winemag.services.WinemagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


@RestController
@RequestMapping("/v1")
public class WinemagController {

    private final WinemagService winemagService;

    @Autowired
    public WinemagController(WinemagService winemagService) {
        this.winemagService = winemagService;
    }

    @GetMapping("/start/csv")
    public ResponseEntity<Map<String, Object>> startJob() {
        try {
            long randomId = UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE;
            String jobName = "CSV_BATCH_JOB";

            winemagService.startJobAsync(randomId, jobName);

//            ResponseDTO<String, Object> responseDTO = winemagService.getStatus(randomId, jobName);

            Map<String, Object> map = new HashMap<>();
            map.put("id", randomId);
            map.put("jobName", jobName);
//            map.put("status", responseDTO);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(map);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error starting job");
        }
    }

    @GetMapping("/status/{id}")
    public ResponseEntity<Map<String, Object>> getStatus(@PathVariable Long id) {
        String jobName = "CSV_BATCH_JOB";

        ResponseDTO<String, Object> responseDTO = winemagService.getStatus(id, jobName);

        return ResponseEntity
                .status(responseDTO.status())
                .body(responseDTO.body());
    }

    @GetMapping("/stop/{id}")
    public ResponseEntity<Map<String, Object>> stopJob(@PathVariable Long id) {
        String jobName = "CSV_BATCH_JOB";

        winemagService.stopJob(id, jobName);

        ResponseDTO<String, Object> responseDTO = winemagService.getStatus(id, jobName);

        return ResponseEntity
                .status(responseDTO.status())
                .body(responseDTO.body());
    }

    @GetMapping("/retry/{id}")
    public ResponseEntity<Map<String, Object>> retryJob(@PathVariable Long id) {
        String jobName = "CSV_BATCH_JOB";

        winemagService.retryJob(id, jobName);

        ResponseDTO<String, Object> responseDTO = winemagService.getStatus(id, jobName);

        return ResponseEntity
                .status(responseDTO.status())
                .body(responseDTO.body());
    }
}
