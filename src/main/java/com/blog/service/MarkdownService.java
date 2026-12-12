package com.blog.service;

import java.util.List;
import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;

@Service
public class MarkdownService {
    private static final List<Extension> EXTENSIONS = List.of(TablesExtension.create());
    private final Parser parser = Parser.builder().extensions(EXTENSIONS).build();
    private final HtmlRenderer renderer = HtmlRenderer.builder().extensions(EXTENSIONS)
            .escapeHtml(true).sanitizeUrls(true).softbreak("<br>\n").build();
    // Only these tags/attributes survive. No images, scripts, styles or event handlers.
    private final Safelist allowed = Safelist.none()
            .addTags("p", "br", "h1", "h2", "h3", "h4", "h5", "h6", "strong", "em",
                    "blockquote", "ul", "ol", "li", "pre", "code", "hr", "a",
                    "table", "thead", "tbody", "tr", "th", "td")
            .addAttributes("a", "href", "title")
            .addAttributes("ol", "start")
            .addProtocols("a", "href", "http", "https", "mailto")
            .addEnforcedAttribute("a", "rel", "nofollow noreferrer");

    public String render(String source) {
        if (source == null || source.isBlank()) return "";
        String html;
        try {
            html = renderer.render(parser.parse(source));
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Pathological markup must not make a saved article inaccessible.
            return "<pre>" + escape(source) + "</pre>";
        }
        return Jsoup.clean(html, "", allowed, new Document.OutputSettings().prettyPrint(false));
    }
    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
