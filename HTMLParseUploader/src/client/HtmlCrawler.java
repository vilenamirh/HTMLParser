package client;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HtmlCrawler {

    private static final Pattern RESOURCE_PATTERN =
            Pattern.compile(
                    "<(img|script|link)[^>]+(src|href)\\s*=\\s*\"([^\"]+)\"",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern LINK_PATTERN =
            Pattern.compile(
                    "<a\\s+[^>]*href\\s*=\\s*\"([^\"]+)\"",
                    Pattern.CASE_INSENSITIVE
            );

    public List<String> extractResources(String html) {

        List<String> resources = new ArrayList<>();
        Matcher matcher = RESOURCE_PATTERN.matcher(html);

        while (matcher.find()) {
            resources.add(matcher.group(3));
        }
        return resources;
    }

    public List<String> extractLinks(String html) {

        List<String> links = new ArrayList<>();
        Matcher matcher = LINK_PATTERN.matcher(html);

        while (matcher.find()) {
            links.add(matcher.group(1));
        }
        return links;
    }
}