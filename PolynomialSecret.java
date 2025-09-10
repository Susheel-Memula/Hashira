import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PolynomialSecret {

    // Lagrange interpolation evaluated at x = 0
    public static BigInteger interpolateAtZero(int[] xs, BigInteger[] ys, int k) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger term = ys[i];
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                numerator = numerator.multiply(BigInteger.valueOf(-xs[j]));
                denominator = denominator.multiply(BigInteger.valueOf(xs[i] - xs[j]));
            }

            term = term.multiply(numerator).divide(denominator);
            result = result.add(term);
        }

        return result;
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.out.println("Usage: java PolynomialSecret <input.json>");
            return;
        }

        // Read the JSON file as a string
        String jsonInput = new String(Files.readAllBytes(Paths.get(args[0])));

        // Extract n and k
        Pattern nkPattern = Pattern.compile("\"n\"\\s*:\\s*(\\d+).*?\"k\"\\s*:\\s*(\\d+)", Pattern.DOTALL);
        Matcher nkMatcher = nkPattern.matcher(jsonInput);
        int n = 0, k = 0;
        if (nkMatcher.find()) {
            n = Integer.parseInt(nkMatcher.group(1));
            k = Integer.parseInt(nkMatcher.group(2));
        }

        // Extract each share: "<x>": {"base": "b", "value": "v"}
        Pattern sharePattern = Pattern.compile("\"(\\d+)\"\\s*:\\s*\\{\\s*\"base\"\\s*:\\s*\"(\\d+)\",\\s*\"value\"\\s*:\\s*\"([^\"]+)\"\\s*}");
        Matcher shareMatcher = sharePattern.matcher(jsonInput);

        int[] xs = new int[k];
        BigInteger[] ys = new BigInteger[k];
        int idx = 0;

        while (shareMatcher.find() && idx < k) {
            int x = Integer.parseInt(shareMatcher.group(1));
            int base = Integer.parseInt(shareMatcher.group(2));
            String valueStr = shareMatcher.group(3);

            BigInteger y = new BigInteger(valueStr, base);

            xs[idx] = x;
            ys[idx] = y;
            idx++;
        }

        BigInteger secret = interpolateAtZero(xs, ys, k);
        System.out.println(secret.toString());
    }
}
