package blackjack.io;

import java.util.ArrayList;
import java.util.List;

/**
 * Joins and splits the fields of one line. The separator is "|". Inside a field "|" is
 * written as "\p" and "\" as "\\", so player names may contain both characters.
 */
final class FieldCodec {
    private FieldCodec() {
    }

    static String join(Object... fields) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                line.append('|');
            }
            line.append(String.valueOf(fields[i]).replace("\\", "\\\\").replace("|", "\\p"));
        }
        return line.toString();
    }

    static List<String> split(String line) throws SaveFormatException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '|') {
                fields.add(field.toString());
                field.setLength(0);
            } else if (c == '\\') {
                i++;
                char escaped = i < line.length() ? line.charAt(i) : ' ';
                if (escaped != 'p' && escaped != '\\') {
                    throw new SaveFormatException("Invalid escape sequence.");
                }
                field.append(escaped == 'p' ? '|' : '\\');
            } else {
                field.append(c);
            }
        }
        fields.add(field.toString());
        return fields;
    }
}
