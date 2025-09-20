import java.io.*;
import java.math.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import org.json.*;

public class ShamirSecretSharing {
    public static BigInteger decodeToBigInteger(String value, int base) {
        String digits = "0123456789abcdefghijklmnopqrstuvwxyz";
        value = value.toLowerCase();
        BigInteger result = BigInteger.ZERO;
        BigInteger baseBig = BigInteger.valueOf(base);

        for (char ch : value.toCharArray()) {
            int digit = digits.indexOf(ch);
            if (digit < 0 || digit >= base) {
                throw new IllegalArgumentException("Invalid digit " + ch + " for base " + base);
            }
            result = result.multiply(baseBig).add(BigInteger.valueOf(digit));
        }
        return result;
    }
    public static BigDecimal lagrangeAtZero(List<BigInteger> xs, List<BigInteger> ys) {
        int k = xs.size();
        MathContext mc = new MathContext(100);  // high precision
        BigDecimal zero = BigDecimal.ZERO;

        BigDecimal result = BigDecimal.ZERO;

        for (int j = 0; j < k; j++) {
            BigDecimal term = new BigDecimal(ys.get(j));
            for (int m = 0; m < k; m++) {
                if (m != j) {
                    BigDecimal numerator = new BigDecimal(xs.get(m).negate()); // 0 - x_m = -x_m
                    BigDecimal denominator = new BigDecimal(xs.get(j).subtract(xs.get(m)));
                    term = term.multiply(numerator.divide(denominator, mc), mc);
                }
            }
            result = result.add(term, mc);
        }
        return result.setScale(0, RoundingMode.HALF_UP);
    }

    public static void processTestCase(String filename) throws Exception {
        String content = new String(Files.readAllBytes(Paths.get(filename)));
        JSONObject json = new JSONObject(content);

        JSONObject keys = json.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");
        // x = keys in json except "keys"
        // y = decode base and value
        List<BigInteger> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();
        List<Integer> roots = new ArrayList<>();
        for (String key : json.keySet()) {
            if (!key.equals("keys")) {
                roots.add(Integer.parseInt(key));
            }
        }
        Collections.sort(roots);

        int count = 0;
        for (int x : roots) {
            if (count >= k) break;  // Only need k points
            JSONObject root = json.getJSONObject(String.valueOf(x));
            int base = Integer.parseInt(root.getString("base"));
            String val = root.getString("value");
            BigInteger y = decodeToBigInteger(val, base);
            xs.add(BigInteger.valueOf(x));
            ys.add(y);
            count++;
        }

        BigDecimal c = lagrangeAtZero(xs, ys);
        System.out.println(c.toBigIntegerExact());
    }

    public static void main(String[] args) {
        try {
            processTestCase("testcase1.json");
            processTestCase("testcase2.json");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
