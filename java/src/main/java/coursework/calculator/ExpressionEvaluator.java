package coursework.calculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recursive-descent evaluator for integer expressions.
 *
 * <pre>
 * expression := term (('+' | '-') term)*
 * term       := factor (('*' | '/' | '%') factor)*
 * factor     := '-' factor | number | variable | '(' expression ')'
 * </pre>
 *
 * Arithmetic is exact: overflow and division by zero raise {@link BasicException}.
 */
final class ExpressionEvaluator {

    private static final Pattern TOKEN = Pattern.compile("\\s*(?:(\\d+)|([A-Za-z][A-Za-z0-9_]*)|(.))");

    private final List<String> tokens = new ArrayList<>();
    private final Map<String, Integer> variables;
    private int position;

    private ExpressionEvaluator(String source, Map<String, Integer> variables) {
        this.variables = variables;
        Matcher matcher = TOKEN.matcher(source);
        int end = 0;
        while (end < source.length() && matcher.find(end)) {
            String token = matcher.group(1) != null ? matcher.group(1)
                    : matcher.group(2) != null ? matcher.group(2).toUpperCase(Locale.ROOT)
                    : matcher.group(3);
            tokens.add(token);
            end = matcher.end();
        }
    }

    /** Evaluates {@code source}; variable names are looked up upper-cased in {@code variables}. */
    static int evaluate(String source, Map<String, Integer> variables) {
        ExpressionEvaluator evaluator = new ExpressionEvaluator(source, variables);
        if (evaluator.tokens.isEmpty()) {
            throw new BasicException("empty expression");
        }
        int value = evaluator.expression();
        if (evaluator.position != evaluator.tokens.size()) {
            throw new BasicException("unexpected token '" + evaluator.tokens.get(evaluator.position) + "'");
        }
        return value;
    }

    private int expression() {
        int value = term();
        while (match("+") || match("-")) {
            boolean plus = tokens.get(position - 1).equals("+");
            int right = term();
            value = plus ? Math.addExact(value, right) : Math.subtractExact(value, right);
        }
        return value;
    }

    private int term() {
        int value = factor();
        while (match("*") || match("/") || match("%")) {
            String operator = tokens.get(position - 1);
            int right = factor();
            if (!operator.equals("*") && right == 0) {
                throw new BasicException("division by zero");
            }
            if (operator.equals("/") && value == Integer.MIN_VALUE && right == -1) {
                throw new BasicException("arithmetic overflow");
            }
            value = switch (operator) {
                case "*" -> Math.multiplyExact(value, right);
                case "/" -> value / right;
                default -> value % right;
            };
        }
        return value;
    }

    private int factor() {
        if (position >= tokens.size()) {
            throw new BasicException("unexpected end of expression");
        }
        String token = tokens.get(position++);
        if (token.equals("-")) {
            return Math.negateExact(factor());
        }
        if (token.equals("(")) {
            int value = expression();
            if (!match(")")) {
                throw new BasicException("missing ')'");
            }
            return value;
        }
        if (Character.isDigit(token.charAt(0))) {
            try {
                return Integer.parseInt(token);
            } catch (NumberFormatException e) {
                throw new BasicException("number out of range: " + token);
            }
        }
        if (Character.isLetter(token.charAt(0))) {
            Integer value = variables.get(token);
            if (value == null) {
                throw new BasicException("undefined variable " + token);
            }
            return value;
        }
        throw new BasicException("unexpected token '" + token + "'");
    }

    private boolean match(String expected) {
        if (position < tokens.size() && tokens.get(position).equals(expected)) {
            position++;
            return true;
        }
        return false;
    }
}
