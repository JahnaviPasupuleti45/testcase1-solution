import com.google.gson.*;
import java.io.FileReader;
import java.util.*;

public class SecretCFinder {
    public static void main(String[] args) {
        try {
            // Path to the JSON file they provided
            String filePath = "input.json"; // You can change this to the provided filename

            // Parse JSON
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(new FileReader(filePath), JsonObject.class);

            // Extract n and k from "keys"
            JsonObject keys = jsonObject.getAsJsonObject("keys");
            int n = keys.get("n").getAsInt();
            int k = keys.get("k").getAsInt();

            // Decode points
            List<Double> xs = new ArrayList<>();
            List<Double> ys = new ArrayList<>();

            for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                if (entry.getKey().equals("keys")) continue;

                double x = Double.parseDouble(entry.getKey());
                JsonObject point = entry.getValue().getAsJsonObject();
                int base = Integer.parseInt(point.get("base").getAsString());
                String encodedValue = point.get("value").getAsString();
                double y = Integer.parseInt(encodedValue, base);

                xs.add(x);
                ys.add(y);
            }

            // Sort points by x
            List<Integer> order = new ArrayList<>();
            for (int i = 0; i < xs.size(); i++) order.add(i);
            order.sort(Comparator.comparingDouble(xs::get));

            // Take first k points
            double[] X = new double[k];
            double[] Y = new double[k];
            for (int i = 0; i < k; i++) {
                int idx = order.get(i);
                X[i] = xs.get(idx);
                Y[i] = ys.get(idx);
            }

            // Lagrange interpolation to find c (value at x=0)
            double c = 0;
            for (int i = 0; i < k; i++) {
                double term = Y[i];
                for (int j = 0; j < k; j++) {
                    if (j != i) {
                        term *= (0 - X[j]) / (X[i] - X[j]);
                    }
                }
                c += term;
            }

            System.out.println("Secret c value: " + c);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
