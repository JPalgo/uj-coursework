package coursework.crypto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class CribDecrypterTest {

    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzńłóąęśćżź"
            + "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /** Random bijective substitution over {@link #ALPHABET}; other characters are left alone. */
    private static Map<Character, Character> randomKey(long seed) {
        List<Character> letters = new ArrayList<>();
        for (char c : ALPHABET.toCharArray()) {
            letters.add(c);
        }
        List<Character> shuffled = new ArrayList<>(letters);
        Collections.shuffle(shuffled, new Random(seed));
        Map<Character, Character> key = new HashMap<>();
        for (int i = 0; i < letters.size(); i++) {
            key.put(letters.get(i), shuffled.get(i));
        }
        return key;
    }

    private static String encrypt(String text, Map<Character, Character> key) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            sb.append(key.getOrDefault(c, c));
        }
        return sb.toString();
    }

    @Test
    void recoversTheKeyForTheCribAndDecryptsTheCribCompletely() {
        Map<Character, Character> key = randomKey(42);
        String phrase = "Wydział Fizyki, Astronomii i Informatyki Stosowanej";
        String cipher = encrypt("Lorem ipsum " + phrase + " dolor sit amet", key);

        CribDecrypter decrypter = new CribDecrypter(CribDecrypter.FACULTY_NAME);
        decrypter.setInputText(cipher);

        Map<Character, Character> decode = decrypter.getDecode();
        Map<Character, Character> code = decrypter.getCode();
        assertTrue(decode.size() >= 15);
        assertEquals(decode.size(), code.size());
        for (Map.Entry<Character, Character> e : code.entrySet()) {
            assertEquals(key.get(e.getKey()), e.getValue(), "plain letter " + e.getKey());
            assertEquals(e.getKey(), decode.get(e.getValue()));
        }
        // the comma is not part of the key
        assertFalse(decode.containsKey(',') || code.containsKey(','));
        assertEquals(phrase, decrypter.decrypt(encrypt(phrase, key)));
    }

    @Test
    void ignoresTextWithoutAMatchingPhrase() {
        CribDecrypter decrypter = new CribDecrypter(CribDecrypter.FACULTY_NAME);
        decrypter.setInputText("nothing to see here, just some ordinary words of various lengths");
        assertTrue(decrypter.getDecode().isEmpty());
        decrypter.setInputText(null);
        assertTrue(decrypter.getCode().isEmpty());
    }

    @Test
    void rejectsWindowsWhoseLetterPatternContradictsTheCrib() {
        CribDecrypter decrypter = new CribDecrypter(List.of("abca", "dd"));
        decrypter.setInputText("wxyz uu"); // 'a' would have to map to both w and z
        assertTrue(decrypter.getDecode().isEmpty());
        decrypter.setInputText("wxyw uu");
        assertEquals(Map.of('w', 'a', 'x', 'b', 'y', 'c', 'u', 'd'), decrypter.getDecode());
    }

    @Test
    void mappingMustBeInjective() {
        CribDecrypter decrypter = new CribDecrypter(List.of("ab"));
        decrypter.setInputText("zz"); // two different plain letters cannot share one cipher letter
        assertTrue(decrypter.getDecode().isEmpty());
    }

    @Test
    void windowsContradictingTheKeyFoundSoFarAreDiscarded() {
        CribDecrypter decrypter = new CribDecrypter(List.of("ab", "cd"));
        decrypter.setInputText("xy zw  xy zw  pq rs");
        // the first window fixes the key; the later window would need a different one
        assertEquals(Map.of('x', 'a', 'y', 'b', 'z', 'c', 'w', 'd'), decrypter.getDecode());
    }

    @Test
    void punctuationInTheCribMustAppearUnchanged() {
        CribDecrypter decrypter = new CribDecrypter(List.of("ab,"));
        decrypter.setInputText("xy;");
        assertTrue(decrypter.getDecode().isEmpty());
        decrypter.setInputText("xy,");
        assertEquals(Map.of('x', 'a', 'y', 'b'), decrypter.getDecode());
    }
}
