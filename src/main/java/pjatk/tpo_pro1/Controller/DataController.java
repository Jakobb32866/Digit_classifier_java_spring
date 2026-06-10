package pjatk.tpo_pro1.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pjatk.tpo_pro1.Model.TrainingSample;
import pjatk.tpo_pro1.Service.ClassifierService;
import java.util.List;

@RestController
@RequestMapping("/data")
public class DataController {

    @Autowired
    private ClassifierService service;

    // GET /data
    // GET /data?sortBy=label&direction=asc
    @GetMapping
    public List<TrainingSample> getAll(
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String direction) {

        if (sortBy == null) return service.getAll();
        return service.getAllSorted(sortBy, direction);
    }

    // GET /data/{id}
    @GetMapping("/{id}")
    public ResponseEntity<TrainingSample> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    // POST /data
    @PostMapping
    public ResponseEntity<TrainingSample> add(@RequestBody TrainingSampleRequest request) {
        TrainingSample saved = service.add(request.label(), request.pixelData());
        return ResponseEntity.status(201).body(saved);
    }

    // PUT /data/{id}
    @PutMapping("/{id}")
    public ResponseEntity<TrainingSample> update(
            @PathVariable Long id,
            @RequestBody TrainingSampleRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request.label(), request.pixelData()));
    }

    // DELETE /data/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // POST /data/predict
    @PostMapping("/predict")
    public ResponseEntity<PredictResponse> predict(@RequestBody PredictRequest request) {
        double[] scores = service.predict(request.pixelData());
        int digit = 0;
        for (int i = 1; i < scores.length; i++) {
            if (scores[i] > scores[digit]) digit = i;
        }
        return ResponseEntity.ok(new PredictResponse(digit, scores));
    }

    // POST /data/train?epochs=500
    @PostMapping("/train")
    public ResponseEntity<String> retrain(
            @RequestParam(defaultValue = "100") int epochs) {
        service.retrain(epochs);
        return ResponseEntity.ok("Model retrained on " + epochs + " epochs");
    }


    //DTO
    record TrainingSampleRequest(int label, String pixelData) {}
    record PredictRequest(String pixelData) {}
    record PredictResponse(int digit, double[] scores) {}
}
