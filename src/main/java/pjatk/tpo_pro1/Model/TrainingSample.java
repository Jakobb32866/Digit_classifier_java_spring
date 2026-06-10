package pjatk.tpo_pro1.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "training_samples")
public class TrainingSample {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int label;

    //100* 0 lub 1 dla każdego pixela
    @Column(nullable = false, length = 100)
    private String pixelData;

    public TrainingSample(int label, String pixelData) {
        validateLabel(label);
        this.label = label;
        this.pixelData = pixelData;
    }

    public TrainingSample() {

    }

    public double[] getPixelArray() {
        double[] result = new double[100];
        for (int i = 0; i < 100; i++) {
            result[i] = pixelData.charAt(i) == '1' ? 1.0 : 0.0;
        }

        return result;
    }

    public Long getId() {
        return id;
    }

    public int getLabel() {
        return label;
    }

    public void setLabel(int label) {
        validateLabel(label);
        this.label = label;
    }

    private void validateLabel(int i) {
        if (!(i <= 9 && i >= 0)){
            throw new IllegalArgumentException("Label not between 0 and 9");
        }
    }

    public String getPixelData() {
        return pixelData;
    }

    public void setPixelData(String pixelData) {
        this.pixelData = pixelData;
    }
}
