import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class SecretRecovery {

    private static final String JSON_FILE = "input.json";

    public static class Point {
        public BigInteger x;
        public BigInteger y;
        public Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
        public String toString() { return "(" + x + "," + y + ")"; }
    }

    public static void main(String[] args) {
        try {
            String json = new String(Files.readAllBytes(Paths.get(JSON_FILE)), "UTF-8");
            json = json.replaceAll("\\s+", ""); // remove spaces/newlines

            int n = Integer.parseInt(getNumber(json, "\"n\""));
            int k = Integer.parseInt(getNumber(json, "\"k\""));

            List<Point> points = new ArrayList<>();

            // Match patterns like "2":{"base":"2","value":"111"}
            Pattern p = Pattern.compile("\"(\\d+)\":\\{\"base\":\"(\\d+)\",\"value\":\"([0-9a-zA-Z]+)\"\\}");
            Matcher m = p.matcher(json);

            while (m.find()) {
                int xVal = Integer.parseInt(m.group(1));
                int base = Integer.parseInt(m.group(2));
                String valStr = m.group(3);
                BigInteger yVal = new BigInteger(valStr.toLowerCase(), base);
                points.add(new Point(BigInteger.valueOf(xVal), yVal));
            }

            points.sort(Comparator.comparing(pnt -> pnt.x));
            List<Point> usedPoints = points.subList(0, k);

            System.out.println("Using points: " + usedPoints);
            BigInteger secret = lagrangeAtZero(usedPoints);
            System.out.println("Secret C (f(0)) = " + secret);

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    private static String getNumber(String json, String key) {
        Pattern p = Pattern.compile(key + ":(\\d+)");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    public static BigInteger lagrangeAtZero(List<Point> pts) {
        int k = pts.size();
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            Point pi = pts.get(i);
            BigInteger numerator = pi.y;
            for (int j = 0; j < k; j++) {
                if (j == i) continue;
                numerator = numerator.multiply(pts.get(j).x.negate());
            }
            BigInteger denominator = BigInteger.ONE;
            for (int j = 0; j < k; j++) {
                if (j == i) continue;
                denominator = denominator.multiply(pi.x.subtract(pts.get(j).x));
            }
            result = result.add(numerator.divide(denominator));
        }
        return result;
    }
}
