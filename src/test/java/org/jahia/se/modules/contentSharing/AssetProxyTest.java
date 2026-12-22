package org.jahia.se.modules.contentSharing;

import org.junit.Test;

import java.net.URLDecoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * A review rendering comes out of the authoring workspace, where the reviewer may read nothing, so
 * every file address in it is rewritten to come back through the endpoint carrying a signature.
 * What matters is that the rewrite finds them all and that the signature cannot be spent on
 * anything the rendering did not name.
 */
public class AssetProxyTest {

    private static final String KEY = "AlphaKey0000000000000001";
    private static final String TYPE = "jnt:page";

    private static String rewrite(String markup) {
        return ContentSharingServlet.withProxiedAssets(markup, KEY, TYPE);
    }

    @Test
    public void rewritesAnImageSource() {
        String out = rewrite("<img src=\"/files/default/sites/acme/files/logo.svg\">");

        assertFalse("no authoring address may survive", out.contains("/files/default/"));
        assertTrue(out.contains("/modules/share?c=" + KEY));
        assertTrue(out.contains("asset=%2Fsites%2Facme%2Ffiles%2Flogo.svg"));
        assertTrue(out.contains("sig="));
    }

    @Test
    public void consumesTheSizingQueryJahiaAppends() {
        // Leaving the query behind glues it to the end of the replacement, where a second "?" is
        // just another character of the last parameter's value: the signature then never matches
        // and every sized image answers 404. Verified against a live rendering, where exactly the
        // images Jahia had sized were the ones that did not load.
        String out = rewrite("<img src=\"/files/default/sites/acme/files/a.png?w=302\">");

        assertFalse("the query must not survive the rewrite", out.contains("?w=302"));
        assertEquals("one ? in the resulting address", 1, count(out, "\\?"));
        assertTrue(out.contains("asset=%2Fsites%2Facme%2Ffiles%2Fa.png&"));
    }

    @Test
    public void theSignatureIsTheLastThingInARewrittenAddress() {
        // What broke live: the address ended "...&sig=<hex>?w=302", so getParameter("sig")
        // returned the hex with the query stuck to it.
        String out = rewrite("<img src=\"/files/default/sites/acme/files/a.png?w=302\" "
                + "srcset=\"/files/default/sites/acme/files/b.png?w=750 750w\">");

        Matcher m = Pattern.compile("sig=([^\"\\s]*)").matcher(out);
        while (m.find()) {
            assertTrue("a signature must be 32 hex characters and nothing else, was: " + m.group(1),
                    m.group(1).matches("[0-9a-f]{32}"));
        }
    }

    @Test
    public void rewritesEveryOccurrenceNotJustTheFirst() {
        String out = rewrite("<img src=\"/files/default/sites/a/files/1.png\">"
                + "<img src=\"/files/default/sites/a/files/2.png\">"
                + "<div style=\"background:url(/files/default/sites/a/files/3.png)\">");

        assertEquals("three addresses, three rewrites", 3, count(out, "/modules/share\\?c="));
        assertFalse(out.contains("/files/default/"));
    }

    @Test
    public void leavesPublishedAddressesAlone() {
        String markup = "<img src=\"/files/live/sites/acme/files/logo.svg\">";
        assertEquals("a published address is readable as it is", markup, rewrite(markup));
    }

    @Test
    public void signatureIsBoundToBothTheKeyAndThePath() {
        String a = ContentSharingServlet.sign(KEY, "/sites/acme/files/a.png");
        String b = ContentSharingServlet.sign(KEY, "/sites/acme/files/b.png");
        String c = ContentSharingServlet.sign("BravoKey0000000000000002", "/sites/acme/files/a.png");

        assertNotEquals("another path must not verify", a, b);
        assertNotEquals("another key must not verify", a, c);
        assertEquals("signing is deterministic", a, ContentSharingServlet.sign(KEY, "/sites/acme/files/a.png"));
        assertEquals("128 bits, hex", 32, a.length());
        assertTrue(a.matches("[0-9a-f]{32}"));
    }

    @Test
    public void aSignatureFromTheRewriteVerifiesThePathItWasMintedFor() {
        String out = rewrite("<img src=\"/files/default/sites/acme/files/logo.svg\">");

        Matcher m = Pattern.compile("sig=([0-9a-f]{32})").matcher(out);
        assertTrue(m.find());
        assertEquals(ContentSharingServlet.sign(KEY, "/sites/acme/files/logo.svg"), m.group(1));
    }

    /** The address Jahia writes, and the path the endpoint must look the file up at. */
    private static void assertServedAs(String address, String path) throws Exception {
        assertMarkupServedAs("<img src=\"/files/default" + address + "?w=302\" alt=\"x\">", path);
        assertMarkupServedAs("<img src=\"/files/default" + address + "\">", path);
    }

    private static void assertMarkupServedAs(String markup, String path) throws Exception {
        String out = rewrite(markup);

        Matcher m = Pattern.compile("asset=([^&]*)&sig=([0-9a-f]{32})(.?)").matcher(out);
        assertTrue("no rewritten address in " + out, m.find());
        // What getParameter returns: decoded once, by the container.
        assertEquals(path, URLDecoder.decode(m.group(1), "UTF-8"));
        assertEquals(ContentSharingServlet.sign(KEY, path), m.group(2));
        assertTrue("the endpoint must accept " + path, ContentSharingServlet.isAssetPath(path));
        assertFalse("nothing of the address may be left behind: " + out,
                m.group(3).matches("[A-Za-z0-9%.?]"));
    }

    @Test
    public void aNameJahiaEscapesIsLookedUpUnescaped() throws Exception {
        assertServedAs("/sites/acme/files/mon%20image.png", "/sites/acme/files/mon image.png");
        assertServedAs("/sites/acme/files/%C3%A9t%C3%A9/%C3%A0.png", "/sites/acme/files/\u00e9t\u00e9/\u00e0.png");
        assertServedAs("/sites/acme/files/a%26b.png", "/sites/acme/files/a&b.png");
        assertServedAs("/sites/acme/files/l%E2%80%99eau.png", "/sites/acme/files/l\u2019eau.png");
        assertServedAs("/sites/acme/files/a%2Bb.png", "/sites/acme/files/a+b.png");
        assertServedAs("/sites/acme/files/a+b.png", "/sites/acme/files/a+b.png");
    }

    @Test
    public void aNameIsDecodedOnlyOnce() throws Exception {
        // Jahia stores a character JCR reserves as an escape: "a:b.png" is the node "a%3Ab.png".
        assertServedAs("/sites/acme/files/a%253Ab.png", "/sites/acme/files/a%3Ab.png");
    }

    @Test
    public void aBarePercentSignIsKept() throws Exception {
        assertServedAs("/sites/acme/files/100%.png", "/sites/acme/files/100%.png");
    }

    @Test
    public void aNameWithParenthesesIsReadWhole() throws Exception {
        assertServedAs("/sites/acme/files/img(1).png", "/sites/acme/files/img(1).png");
        assertServedAs("/sites/acme/files/img%20(1)%20(2).png", "/sites/acme/files/img (1) (2).png");
        assertServedAs("/sites/acme/files/vue%20(d'avion).png", "/sites/acme/files/vue (d'avion).png");
    }

    @Test
    public void aNameWithAnApostropheIsReadWhole() throws Exception {
        assertServedAs("/sites/acme/files/l'image.png", "/sites/acme/files/l'image.png");
        assertServedAs("/sites/acme/files/l&#39;image.png", "/sites/acme/files/l'image.png");
        assertServedAs("/sites/acme/files/l&#039;image.png", "/sites/acme/files/l'image.png");
        assertServedAs("/sites/acme/files/l&#x27;image.png", "/sites/acme/files/l'image.png");
        assertServedAs("/sites/acme/files/d'%C3%A9t%C3%A9.png", "/sites/acme/files/d'\u00e9t\u00e9.png");
    }

    @Test
    public void whatClosesTheAddressIsNotPartOfIt() throws Exception {
        String path = "/sites/acme/files/a.png";
        for (String query : new String[] {"", "?w=302", "?w=302&amp;h=200"}) {
            String url = "/files/default" + path + query;
            assertMarkupServedAs("<img src='" + url + "' alt='x'>", path);
            assertMarkupServedAs("<div style=\"background:url(" + url + ")\">", path);
            assertMarkupServedAs("<div style=\"background:url('" + url + "')\">", path);
            assertMarkupServedAs("<div style=\"background:url(&#x27;" + url + "&#x27;)\">", path);
            assertMarkupServedAs("<div data-props=\"{&quot;src&quot;:&quot;" + url + "&quot;}\">", path);
        }
        assertEquals("<div data-p=\"{&quot;a&quot;:&quot;X&quot;}\">",
                rewrite("<div data-p=\"{&quot;a&quot;:&quot;/files/default" + path + "?w=1&quot;}\">")
                        .replaceAll("/modules/share[^\"]*sig=[0-9a-f]{32}", "X"));
        assertMarkupServedAs("<div style=\"background:url(/files/default/sites/acme/files/a(1).png)\">",
                "/sites/acme/files/a(1).png");
    }

    @Test
    public void aFileShippedByAModuleIsReadFromLive() {
        assertEquals("<img src=\"/ctx/files/live/modules/acme-templates/1.0.0/templates/files/my%20logo.png?w=302\">",
                rewrite("<img src=\"/ctx/files/default/modules/acme-templates/1.0.0/templates/files/my%20logo.png?w=302\">"));
        // A site's own folder of that name is still a draft, served through the endpoint.
        assertTrue(rewrite("<img src=\"/files/default/sites/acme/files/modules/a.png\">")
                .contains("asset=%2Fsites%2Facme%2Ffiles%2Fmodules%2Fa.png&sig="));
    }

    @Test
    public void aPathThatLeavesTheSiteOrIsNotOneIsRefused() {
        assertFalse(ContentSharingServlet.isAssetPath("/sites/acme/../other/files/a.png"));
        assertFalse(ContentSharingServlet.isAssetPath("/users/root/files/a.png"));
        assertFalse(ContentSharingServlet.isAssetPath("/sites/acme"));
        assertFalse(ContentSharingServlet.isAssetPath("/sites/acme/files/a.png/jcr:content"));
        assertFalse(ContentSharingServlet.isAssetPath("/sites/acme/files/a[2].png"));
        assertFalse(ContentSharingServlet.isAssetPath("/sites/acme/files/a\nb.png"));

        String out = rewrite("<img src=\"/files/default/sites/acme/%2e%2e/other/files/a.png\">");
        assertTrue("decoded, so that the endpoint sees the dots", out.contains("asset=%2Fsites%2Facme%2F..%2Fother"));
    }

    private static int count(String haystack, String regex) {
        Matcher m = Pattern.compile(regex).matcher(haystack);
        int n = 0;
        while (m.find()) {
            n++;
        }
        return n;
    }
}
