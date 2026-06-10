package pjatk.tpo_pro1.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pjatk.tpo_pro1.Model.TrainingSample;
import java.util.List;

@Repository
public interface TrainingSampleRepository extends JpaRepository<TrainingSample, Long> {
    //Repository samo robi sobie sqla
    List<TrainingSample> findByLabel(int label);
    List<TrainingSample> findAllByOrderByLabelAsc();
    List<TrainingSample> findAllByOrderByLabelDesc();
    List<TrainingSample> findAllByOrderByIdAsc();
    List<TrainingSample> findAllByOrderByIdDesc();
}
