import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONObject;

public class SecretSolver {
    public record Point(BigInteger x, BigInteger y) {}

    public static void main(String[] args) {
        if (args.length == 0) {
            return;
        }

        String filePath = args[0];
        try {

            String jsonContent = new String(Files.readAllBytes(Paths.get(filePath)));
            JSONObject json = new JSONObject(jsonContent);
            int k = json.getJSONObject("keys").getInt("k");

            List<Point> points = parsePoints(json);

            List<Point> pointsToUse = points.subList(0, k);
            BigInteger secret = findSecret(pointsToUse);
            System.out.println("Value of C Is: " + secret);

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An error occurred during processing: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private static List<Point> parsePoints(JSONObject json) {
        List<Point> points = new ArrayList<>();
        Iterator<String> keys = json.keys();

        while (keys.hasNext()) {
            String key = keys.next();
            if (key.matches("\\d+")) {
                JSONObject pointObject = json.getJSONObject(key);
                int base = Integer.parseInt(pointObject.getString("base"));
                String value = pointObject.getString("value");
                BigInteger x = new BigInteger(key);
                BigInteger y = new BigInteger(value, base);
                points.add(new Point(x, y));
            }
        }
        return points;
    }

    private static BigInteger findSecret(List<Point> points) {
        BigInteger sum = BigInteger.ZERO;
        int k = points.size();

        for (int j = 0; j < k; j++) {
            Point currentPoint = points.get(j);
            BigInteger y_j = currentPoint.y();

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int i = 0; i < k; i++) {
                if (i == j) {
                    continue;
                }
                Point otherPoint = points.get(i);
                BigInteger x_i = otherPoint.x();
                numerator = numerator.multiply(x_i);
                denominator = denominator.multiply(x_i.subtract(currentPoint.x()));
            }
            BigInteger term = y_j.multiply(numerator).divide(denominator);
            sum = sum.add(term);
        }

        return sum;
    }
}
