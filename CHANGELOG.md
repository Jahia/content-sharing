# Changelog

All notable changes to this module are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the module follows
[semantic versioning](https://semver.org/).

## Unreleased

### Changed

- The back-office screens use the translation library of the jContent they run in, whatever its
  version, and no longer list a copy of their own among the module's dependencies: it was never
  shipped, since jContent always provides it.
- Build and test tools updated: `eslint-plugin-sonarjs` 4.2.3, and the latest patch releases of
  `cross-spawn`, `vite`, `minimatch` and `terser`. The built module is unchanged by them.

## 2.5.5 - 2026-12-22

### Fixed

- An image or file whose name or folder holds a space, an accent, an ampersand, an apostrophe or
  parentheses did not load in a review rendering. Its address was escaped twice, or cut at the
  apostrophe or parenthesis, so the file was looked up under a name that does not exist.
- A file address written inside an HTML-escaped value (`&quot;` or `&#x27;` around it, as in the
  data of a client island or an inline style) took the closing entity with it and did not load.
- An image shipped by a module, such as a template set's logo, did not load in a review rendering:
  the endpoint serves files of the shared content's site only. It is now read from live, as a
  visitor of the site reads it.

## 2.5.4 - 2026-11-23

### Fixed

- jContent's right-click and row menus stayed on grey placeholders on every content item where
  *Share for external review* is not offered, such as a content folder: the action hid itself in a
  way jContent's menus wait for forever. It now hides like jContent's own actions, and the menus
  open at once.

## 2.5.3 - 2026-11-16

### Fixed

- Site Settings > Shared links fits a 1280 px window with the administration menu open: the table
  scrolled sideways and its Revoke and Publish buttons were off the right edge. Each link's kind
  and language now sit under the content's name instead of in two columns of their own.

### Changed

- The module description names where the Shared links list is: Site Settings, not jContent.
- `yarn lint` runs ESLint 9 with the rules the SonarQube check of pull requests fails on
  (`eslint.config.mjs`), in place of the old ESLint 8 configuration. The few places it reported
  are rewritten with the same behaviour.

## 2.5.2 - 2026-11-16

### Fixed

- The review dialog names the language in full when jContent runs in a regional language
  (Brazilian Portuguese, Chinese): it showed the language code.

### Changed

- The module manager and the Store describe the module (they showed a placeholder text), and the
  repository carries its MIT license.
- Dependencies updated: Vitest 4 and copy-webpack-plugin 14 for the build and the tests, and
  react-i18next declared as any 11.x release, the version jContent provides. The module no longer
  imports Apache Commons Lang; nothing changes for editors or reviewers.

## 2.5.1 - 2026-11-06

### Fixed

- **Reload in the Shared links panel now reads everything again.** It re-read the links only: a
  language added to the site, or the module switched off, showed after reopening the panel. It now
  asks the server for the site's languages and settings, then for every link, never from a cache,
  and the button shows that it is busy while the table stays on screen.

### Added

- `migration/3-review-links-2.5.groovy` moves review links made before 2.5.0 to the 2.5 storage,
  keeping their keys, so their addresses keep working. See `UPGRADE.md`.

## 2.5.0 - 2026-11-05

### Added

- **Share for external review**, in the menu next to **Preview** in Page Builder and in the menus
  of a content item or a file in jContent. A dialog creates a review link for the language being
  edited, valid for a day to 30 days, and then shows it: copy it, open it as a reviewer, move its
  expiry date, revoke it. The Shared links panel lists these links with the others.

### Changed

- **Review links are kept out of the content's publication.** A link is now a node of its own under
  the content, never published: creating, changing or revoking it leaves a page's publication
  status as it was, and the key never reaches live. A content item or a file takes a mixin with its
  first link, which marks it as modified once. A link copied with its page opens nothing.
- The review field is no longer offered in Content Editor. Links made with it before this version
  keep working until they expire or are revoked from the Shared links panel.

## 2.4.2 - 2026-11-04

### Fixed

- **Revoke left sharing switched on.** It cleared the key only: the mixin and the expiry date stayed
  on the node, so Content Editor still showed the link as active. Revoke now removes the key and its
  expiry date in that language, and the mixin once the node has no other link of the same kind.
- **Opening a page could bring a revoked link back.** The Content Editor field made a new key
  whenever it opened empty, which also marked the form as changed: saving the page for any reason
  re-activated the link, with its old expiry date. The field now makes a key only when **Create
  new URL** is clicked.

## 2.4.1 - 2026-11-04

### Changed

- The Shared links panel is back to one column per fact (content, kind, language, expiry, state,
  action), and each row expands to its address and **Copy link**, by a click or by Enter or Space
  on the focused row. Labels are shorter so that six columns fit: an expired link reads *Expired*
  with its date underneath, a review link with no expiry date reads *Missing* with the reason
  underneath, and the action that publishes a revocation reads *Publish*.
- A content path wraps after a slash rather than inside a node name.

## 2.4.0 - 2026-11-04

### Added

- The Shared links panel shows the address each link opens, with a **Copy link** button. For a
  link to published content it is the address visitors hold: the live key while there is one. The
  CSV and JSON exports leave the addresses out, since every one of them is a working link.

### Fixed

- A share link dropped Jahia's context path: on an instance not served from the web root, every
  generated address pointed to the wrong place. The editor field and the panel now build the
  address in one place, under the context path, and keep a path given in the `origin` option.

## 2.3.3 - 2026-11-04

### Fixed

- **The module's own styles never reached the page.** The front-end build exported each
  stylesheet's classes one by one while both components read them as one object, so every class
  was dropped and only Moonstone's own look remained. This is why the layout fixes listed for 2.3.1
  and 2.3.2 (paths wrapping in the Shared links panel, among others) never took effect. The build
  now exports them the way the components read them, and the pull-request workflow refuses a
  package in which they would be dropped again.
- In the Shared links panel, a review link with no expiry date showed a warning cut off after a few
  words, and **Publish revocation** ran past the edge of its column. Each column holding a label is
  now as wide as its longest label in the four shipped languages, the warning is a short label with
  its explanation underneath, and the kind of link and its language sit under the content path
  instead of in columns of their own. Below the width those columns need, the table scrolls rather
  than cutting a label.
- The link in the Content Editor field was written in a grey the host draws at 40% opacity, too
  faint to read comfortably; it is now in the regular text colour, inside a box with its padding.
- The field's **Copy the URL** button passed a property Moonstone does not read, so it could never
  be disabled.

### Changed

- The README shows the module as it is today: the two link fields in Content Editor, the Shared
  links panel and the notice a reviewer sees. The screenshot it carried was of the 1.x field,
  with a URL format the module no longer accepts. It also no longer lists the old Material UI
  libraries as a limitation: the module stopped depending on them.

## 2.3.2 - 2026-11-04

### Fixed

- The Shared links panel showed two sets of pagination controls. The table paginates on its own,
  which the panel now turns off: it keeps its own, because the table's returns to the first page
  every time a link is revoked.
- A long content path was cut off in the table rather than wrapping onto a second line.
- The report sat straight on the page's grey background; it is on a white sheet with a margin
  around it, like every other screen of its kind.

## 2.3.1 - 2026-11-04

### Fixed

- **The Shared links panel listed nothing.** It read each link's key from the node's
  `jnt:translation` children, which is how an internationalized value can be read in every language
  in one request. On Jahia 8.2.3.2 with jContent 3.8.1 that child list comes back empty through
  GraphQL, with no error, so every link was found and then dropped. Each key is now read with an
  explicit language, one aliased field per language of the site, which depends on no session state.

- The panel no longer reads through the shared Apollo cache. The same content comes back under both
  workspaces with one identifier, so a cache keyed on it let the live answer overwrite the
  authoring one. A report also has no business showing a value the server did not just send.

## 2.3.0 - 2026-11-04

### Added

- **A Shared links panel in Site Settings.** It lists every link that lets someone without an
  account reach content of this site: both kinds, every language, with the content each one points
  at, its expiry date and where it is served from. Until now a link could only be found by opening
  the content it was created on, so a site had no way to answer "what is shared right now?".

  Each row carries the action it needs. Revoking clears that one key, in that one language, and
  leaves the rest alone. The panel runs every read and every change as the person using it, so the
  repository decides who may revoke what: someone who cannot edit the content cannot revoke its
  link.

  A link to published content is served from the live workspace, so clearing its key only takes
  effect once that change is published. The panel reads both workspaces and keeps such a link
  listed as "Revoked, still live" with the action that publishes the revocation -- reading the
  authoring workspace alone would have hidden the link at the one moment it is both unwanted and
  working.

  The panel also flags a review link with no expiry date, which the endpoint refuses, and a link
  that is set but not published yet, which does not work either. Both states were previously
  indistinguishable from a working link.

- Export CSV and Export JSON of the list, built in the browser from what is on screen. A cell that
  would start as a spreadsheet formula is written as text.

### Changed

- The front-end carries unit tests, which run in the pull-request workflow alongside the linter.
  They check the panel's reporting, the exports and that the four shipped languages stay in step
  with each other.

## 2.2.1 - 2026-11-04

### Fixed

- A file that Jahia had sized did not load in a review rendering. Its address kept the sizing
  query, which ended up attached to the signature, so the file was refused. Only files Jahia had
  not sized were reaching the reviewer; on a real page that was 2 of 41.

## 2.2.0 - 2026-11-04

### Added

- **A second kind of link, for review before publication.** `cshmix:reviewUrl` carries its own key
  and its own expiry date, and serves the content as it stands in the authoring workspace rather
  than the published version. It lets someone outside the site read a draft without an account and
  without the content being published first.

  A node can carry both kinds at once, with different keys and different expiry dates. Which one a
  request is depends on the key alone, because the two keys live in different properties: holding a
  link to published content does not let anyone ask for the unpublished version of it.

  **A review link must carry an expiry date**; one without is refused. Reviewers are outside the
  site, so the link has to stop on its own.

  A review link renders the page from the authoring workspace, so it shows everything on that page
  that is not published yet, including other people's work in progress. Reviewers see a notice
  saying so. It is a separate mixin rather than a field on the first one so that a site can decide
  separately where review sharing is allowed.

  Images, stylesheets and scripts in a review rendering come back through the endpoint, signed with
  the sharing key, and are served under the same key and the same expiry date as the page. Without
  that a draft arrived as text with nothing else loading, because its files are addressed in the
  authoring workspace and a reviewer may not read them. The signature means only a caller holding
  the key can ask for a file, and the endpoint refuses a path that is not a file or belongs to
  another site. Jahia's sizing query is dropped, so a file arrives as stored. Navigation links are
  not rewritten and do not open for a reviewer, which is what the notice says.

## 2.1.0 - 2026-11-04

### Added

- **A page can be shared.** The mixin now applies to `jnt:page` as well as to content items and
  files, so a contributor can put a sharing link on a page.
- A shared page renders with the site's chrome, and a visitor holding one link can open nothing the
  navigation points at, so the rendering carries a short notice saying so, in the visitor's
  language. A site that would rather render a shared page without its header and footer, or show
  its own notice, branches on the request attributes documented in the README.

## 2.0.0 - 2026-11-04

### Breaking

- The module's content model moves to its own namespace. The mixin becomes `cshmix:sharedUrl` and
  its properties `cshare:sharedUrl` and `cshare:sharedUrlExpiry`. The names it used before were
  built on a two-character prefix that other modules of the same family also claim; where two
  modules claim it, the one installed second brings neither its content model nor its editor field,
  reports no error, and leaves the next module installed on that server without its own content
  model either. On a server where this module never worked there is nothing to migrate, and
  [`UPGRADE.md`](UPGRADE.md) tells you how to check. Where it did work, the scripts under
  `migration/` carry existing links over, and `UPGRADE.md` gives the order to run them in.

### Added

- A shared link can carry an **expiry date**. The link stops working after that date; leaving the
  field empty keeps a link that never expires.
- The repository builds on a continuous integration workflow: the module is built, the front-end is
  linted and audited, and the sources are scanned on every pull request.

### Changed

- The editor field is built on Moonstone and the React runtime jContent provides. The deprecated
  Material UI, design system kit and react-material dependencies are gone.
- Sharing keys are drawn from the browser's cryptographic random generator over a URL-safe
  alphabet, and the default length is 24 characters.
- The share URL carries the language as `lang`. A link that uses the former name keeps working: it
  is redirected to the current form.
- The build pins Node 22, commits its lock file, and commits the generated front-end so that a
  package always carries the editor field.
- Responses from the sharing endpoint are not stored by caches, are kept out of search engines, and
  do not pass the link on to third-party sites.

### Fixed

- A shared link to a **file** delivers that file as a download.
- A shared link to a page or a content item renders it for the visitor who opens it, whether or not
  that visitor is signed in.
- A request the endpoint cannot serve is answered the same way whatever the reason for it, and a
  method the endpoint does not accept is refused.

### Compatibility

- Keys generated before this version that contain `#`, `?` or `%` are not accepted. Open the content
  in the editor and generate the link again.
