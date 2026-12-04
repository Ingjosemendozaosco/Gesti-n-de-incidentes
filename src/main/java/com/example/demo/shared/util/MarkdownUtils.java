package com.example.demo.shared.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Convierte un subconjunto de Markdown en HTML seguro. El texto se escapa antes
 * de aplicar el formato para evitar inyección de HTML.
 */
public final class MarkdownUtils {

    private static final Pattern CODE_FENCE = Pattern.compile("(?s)```([a-zA-Z0-9+#-]*)\\n?(.*?)```");
    private static final Pattern BOLD = Pattern.compile("\\*\\*(.+?)\\*\\*");
    private static final Pattern INLINE_CODE = Pattern.compile("`([^`]+)`");

    private MarkdownUtils() {
    }

    public static String toHtml(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return "";
        }
        String text = escape(markdown).replace("\r\n", "\n");

        List<String> codeBlocks = new ArrayList<>();
        Matcher codeMatcher = CODE_FENCE.matcher(text);
        StringBuffer withPlaceholders = new StringBuffer();
        while (codeMatcher.find()) {
            String code = codeMatcher.group(2);
            codeBlocks.add("<pre><code>" + code.stripTrailing() + "</code></pre>");
            codeMatcher.appendReplacement(withPlaceholders,
                    Matcher.quoteReplacement("@@CODEBLOCK" + (codeBlocks.size() - 1) + "@@"));
        }
        codeMatcher.appendTail(withPlaceholders);
        text = withPlaceholders.toString();

        StringBuilder html = new StringBuilder();
        String[] blocks = text.split("\n\n+");
        for (String block : blocks) {
            String trimmed = block.strip();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.startsWith("@@CODEBLOCK")) {
                html.append(trimmed);
                continue;
            }
            if (trimmed.startsWith("### ")) {
                html.append("<h3>").append(inline(trimmed.substring(4))).append("</h3>");
            } else if (trimmed.startsWith("## ")) {
                html.append("<h2>").append(inline(trimmed.substring(3))).append("</h2>");
            } else if (trimmed.startsWith("# ")) {
                html.append("<h2>").append(inline(trimmed.substring(2))).append("</h2>");
            } else if (trimmed.startsWith("> ")) {
                html.append("<blockquote>")
                        .append(inline(trimmed.substring(2)).replace("\n", "<br>"))
                        .append("</blockquote>");
            } else if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
                html.append("<ul>");
                for (String line : trimmed.split("\n")) {
                    String item = line.replaceFirst("^[-*]\\s+", "");
                    html.append("<li>").append(inline(item)).append("</li>");
                }
                html.append("</ul>");
            } else {
                html.append("<p>").append(inline(trimmed).replace("\n", "<br>")).append("</p>");
            }
        }

        String result = html.toString();
        for (int i = 0; i < codeBlocks.size(); i++) {
            result = result.replace("@@CODEBLOCK" + i + "@@", codeBlocks.get(i));
        }
        return result;
    }

    private static String inline(String text) {
        String result = BOLD.matcher(text).replaceAll("<strong>$1</strong>");
        result = INLINE_CODE.matcher(result).replaceAll("<code>$1</code>");
        return result;
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
