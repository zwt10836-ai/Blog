package com.blog.module.article.service;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarkdownService {

    private final Parser parser;
    private final HtmlRenderer renderer;

    public MarkdownService() {
        List<Extension> extensions = List.of(TablesExtension.create());
        this.parser = Parser.builder().extensions(extensions).build();
        this.renderer = HtmlRenderer.builder().extensions(extensions).escapeHtml(true).build();
    }

    public String render(String markdown) {
        Node document = parser.parse(markdown == null ? "" : markdown);
        String html = renderer.render(document);
        return Jsoup.clean(html, Safelist.relaxed()
                .addTags("hr", "img")
                .addAttributes("img", "src", "alt", "title")
                .addAttributes(":all", "class")
                .addProtocols("img", "src", "http", "https", "/media/"));
    }
}

