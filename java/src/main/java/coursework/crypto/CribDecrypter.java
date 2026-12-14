package coursework.crypto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Known-plaintext ("crib") attack on a monoalphabetic substitution cipher that preserves word boundaries.
 *
 * <p>Given a phrase that is known to occur in the plaintext, the decrypter slides over the ciphertext words,
 * looks for a run of words whose lengths match the phrase and whose letter pattern is consistent with it
 * (the same cipher letter always stands for the same plain letter, and vice versa), and records the
 * resulting partial key. Non-letter characters of the phrase (such as commas) are not encrypted and must
 * appear unchanged. Matches that contradict the key found so far are ignored, so the result is always one
 * consistent, bijective partial key.
 */
public final class CribDecrypter {

    /** Demo crib: the full name of the author's faculty. */
    public static final List<String> FACULTY_NAME =
            List.of("Wydział", "Fizyki,", "Astronomii", "i", "Informatyki", "Stosowanej");

    private final List<String> crib;
    private final Map<Character, Character> decode = new HashMap<>();
    private final Map<Character, Character> encode = new HashMap<>();

    public CribDecrypter(List<String> cribWords) {
        if (cribWords.isEmpty()) {
            throw new IllegalArgumentException("crib must contain at least one word");
        }
        this.crib = List.copyOf(cribWords);
    }

    /** Analyses {@code ciphertext}, replacing any key derived from an earlier call. */
    public void setInputText(String ciphertext) {
        decode.clear();
        encode.clear();
        if (ciphertext == null || ciphertext.isBlank()) {
            return;
        }
        String[] words = ciphertext.trim().split("\\s+");
        for (int start = 0; start + crib.size() <= words.length; start++) {
            tryWindow(words, start);
        }
    }

    /** Plain letter to cipher letter. */
    public Map<Character, Character> getCode() {
        return new HashMap<>(encode);
    }

    /** Cipher letter to plain letter. */
    public Map<Character, Character> getDecode() {
        return new HashMap<>(decode);
    }

    /** Decrypts {@code text} with the recovered key; characters without a known mapping are kept as is. */
    public String decrypt(String text) {
        StringBuilder result = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            result.append(decode.getOrDefault(c, c));
        }
        return result.toString();
    }

    private void tryWindow(String[] words, int start) {
        for (int i = 0; i < crib.size(); i++) {
            if (words[start + i].length() != crib.get(i).length()) {
                return;
            }
        }
        Map<Character, Character> windowDecode = new HashMap<>();
        Map<Character, Character> windowEncode = new HashMap<>();
        for (int i = 0; i < crib.size(); i++) {
            String plain = crib.get(i);
            String cipher = words[start + i];
            for (int k = 0; k < plain.length(); k++) {
                char p = plain.charAt(k);
                char c = cipher.charAt(k);
                if (!Character.isLetter(p)) {
                    if (p != c) {
                        return;
                    }
                } else if (!bind(windowDecode, windowEncode, c, p)) {
                    return;
                }
            }
        }
        // The window is self-consistent; accept it only if it also agrees with the key found so far.
        List<Map.Entry<Character, Character>> additions = new ArrayList<>(windowDecode.entrySet());
        for (Map.Entry<Character, Character> entry : additions) {
            if (!consistent(decode, encode, entry.getKey(), entry.getValue())) {
                return;
            }
        }
        decode.putAll(windowDecode);
        encode.putAll(windowEncode);
    }

    private static boolean bind(
            Map<Character, Character> decodeMap, Map<Character, Character> encodeMap, char cipher, char plain) {
        if (!consistent(decodeMap, encodeMap, cipher, plain)) {
            return false;
        }
        decodeMap.put(cipher, plain);
        encodeMap.put(plain, cipher);
        return true;
    }

    private static boolean consistent(
            Map<Character, Character> decodeMap, Map<Character, Character> encodeMap, char cipher, char plain) {
        Character knownPlain = decodeMap.get(cipher);
        Character knownCipher = encodeMap.get(plain);
        return (knownPlain == null || knownPlain == plain) && (knownCipher == null || knownCipher == cipher);
    }
}
