package pjatk.tpo_pro1.Service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pjatk.tpo_pro1.Logic.NeuralNetwork;
import pjatk.tpo_pro1.Model.TrainingSample;
import pjatk.tpo_pro1.Repository.TrainingSampleRepository;

import java.util.List;

@Service
public class ClassifierService {

    @Autowired
    private TrainingSampleRepository repository;

    @Autowired
    private NeuralNetwork neuralNetwork;

    //CRUD

    public List<TrainingSample> getAll() {
        return repository.findAll();
    }

    public List<TrainingSample> getAllSorted(String sortBy, String direction) {
        boolean asc = direction.equals("asc");
        return switch (sortBy) {
            case "label" -> asc
                    ? repository.findAllByOrderByLabelAsc()
                    : repository.findAllByOrderByLabelDesc();
            case "id" -> asc
                    ? repository.findAllByOrderByIdAsc()
                    : repository.findAllByOrderByIdDesc();
            default -> repository.findAll();
        };
    }

    public TrainingSample getById(long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Sample not found: " + id));
    }

    public TrainingSample add(int label, String pixelData) {
        TrainingSample sample = new TrainingSample(label, pixelData);
        return repository.save(sample);
    }

    public TrainingSample update(Long id, int label, String pixelData) {
        TrainingSample sample = getById(id);
        sample.setLabel(label);
        sample.setPixelData(pixelData);
        return repository.save(sample);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    //ML

    public double[] predict(String pixelData) {
        TrainingSample temp = new TrainingSample(0, pixelData);
        return neuralNetwork.predict(temp.getPixelArray());
    }

    public void retrain(int epochs) {
        List<TrainingSample> all = repository.findAll();
        neuralNetwork.train(all, epochs);
    }

    @PostConstruct
    public void onStartup() {
        List<TrainingSample> all = repository.findAll();
        if (!all.isEmpty()) {
            neuralNetwork.train(all, 500);
        }
    }
}
