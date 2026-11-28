(function () {
  "use strict";

  var $ = function (selector, root) { return (root || document).querySelector(selector); };
  var $$ = function (selector, root) { return Array.prototype.slice.call((root || document).querySelectorAll(selector)); };
  var currentPage = document.body.getAttribute("data-page") || "";

  var SEARCH_INDEX = [
    { title: "Overview", section: "Getting started", path: "index.html", summary: "What Fish Client 2.0.0 is, supported versions, and where to go next.", keywords: "home welcome about release version" },
    { title: "Installation", section: "Getting started", path: "installation.html", summary: "Install Fabric Loader, Fabric API, and the Fish Client JAR.", keywords: "install setup fabric loader api mods folder java" },
    { title: "Requirements", section: "Getting started", path: "installation.html#requirements", summary: "Minecraft 1.21.11, Fabric Loader 0.20.1+, Fabric API, Java 21+.", keywords: "requirements versions java loader api" },
    { title: "Using the ClickGUI", section: "Getting started", path: "clickgui.html", summary: "Open the menu, toggle modules, edit settings, and bind keys.", keywords: "clickgui right shift menu search settings keybind" },
    { title: "Keybinds and search", section: "Getting started", path: "clickgui.html#keybinds-and-search", summary: "Bind a module to a key and find modules quickly.", keywords: "keybind search esc controls" },
    { title: "Modules", section: "Features", path: "modules.html", summary: "Every module category in Fish Client 2.0.0.", keywords: "modules combat movement render player world misc performance hud" },
    { title: "ESP", section: "Features", path: "modules.html#render", summary: "Visual entity highlighting with outline or box modes.", keywords: "esp players mobs animals items outline box render" },
    { title: "Fullbright", section: "Features", path: "modules.html#render", summary: "Brighten dark areas with a client-side visual module.", keywords: "fullbright light render" },
    { title: "Zoom", section: "Features", path: "modules.html#player", summary: "Hold C to zoom in, client-side only.", keywords: "zoom c fov player" },
    { title: "HUD editor", section: "Features", path: "hud-editor.html", summary: "Drag, resize, hide, and style HUD elements.", keywords: "hud editor drag snap resize reset elements" },
    { title: "HUD elements", section: "Features", path: "hud-editor.html#default-layout", summary: "Watermark, FPS, ping, coordinates, keystrokes, CPS, and more.", keywords: "fps ping coordinates direction keystrokes cps armor" },
    { title: "Fish Boost", section: "Features", path: "fish-boost.html", summary: "Performance dashboard, presets, and safe optimization advice.", keywords: "performance fps dashboard presets optimize frame time memory" },
    { title: "Fish Boost presets", section: "Features", path: "fish-boost.html#presets", summary: "Quality, Balanced, Performance, and Max FPS with undo.", keywords: "quality balanced performance max fps undo video settings" },
    { title: "Optimize My Game", section: "Features", path: "fish-boost.html#optimize-my-game", summary: "Recommended changes with reasons. Nothing changes until you apply.", keywords: "recommendations safe changes memory jvm arguments" },
    { title: "Discord RPC", section: "Features", path: "discord-rpc.html", summary: "Automatic Rich Presence with adventure text, image labels, and a website button.", keywords: "discord rich presence application id rpc images details state automatic enabled adventure forest website button" },
    { title: "Default presence", section: "Features", path: "discord-rpc.html#presence", summary: "Exploring the forest, On an adventure, Enchanted Forest, Level 10, Visit website.", keywords: "exploring forest adventure enchanted level 10 visit website pages.dev" },
    { title: "Automatic presence updates", section: "Features", path: "discord-rpc.html#automatic-updates", summary: "Presence switches between main menu, singleplayer, and multiplayer automatically.", keywords: "auto update multiplayer singleplayer main menu server state details" },
    { title: "Configuration", section: "Advanced", path: "configuration.html", summary: "Where settings live and how autosave, backups, and recovery work.", keywords: "config json files autosave backup corrupt atomic minecraft" },
    { title: "config.json", section: "Advanced", path: "configuration.html#config-files", summary: "General and miscellaneous module settings.", keywords: "config.json modules.json hud.json keybinds.json themes.json performance.json" },
    { title: "Profiles and exports", section: "Advanced", path: "configuration.html#profiles-and-exports", summary: "Save, import, export, and reset configuration bundles.", keywords: "profiles export import bundle reset" },
    { title: "Build from source", section: "Advanced", path: "build-from-source.html", summary: "Build the JAR with Gradle. JDK 25 is required to run the build.", keywords: "gradle jdk 25 java 21 build test source loom" },
    { title: "Changelog", section: "Reference", path: "changelog.html", summary: "What changed in Fish Client 2.0.0.", keywords: "2.0.0 release notes changes" },
    { title: "FAQ", section: "Reference", path: "faq.html", summary: "Safety, compatibility, troubleshooting, and common questions.", keywords: "faq help safe servers anti cheat compatibility troubleshooting" }
  ];

  function initActiveNav() {
    $$(".sidebar a[data-nav]").forEach(function (link) {
      if (link.getAttribute("data-nav") === currentPage) link.classList.add("active");
    });
  }

  function initMobileNav() {
    var sidebar = $("#sidebar");
    var backdrop = $("#sidebarBackdrop");
    var button = $("#menuBtn");
    if (!sidebar || !backdrop || !button) return;

    function close() {
      sidebar.classList.remove("open");
      backdrop.classList.remove("show");
      button.setAttribute("aria-expanded", "false");
    }
    button.addEventListener("click", function () {
      var open = sidebar.classList.toggle("open");
      backdrop.classList.toggle("show", open);
      button.setAttribute("aria-expanded", String(open));
    });
    backdrop.addEventListener("click", close);
    $$("a", sidebar).forEach(function (link) { link.addEventListener("click", close); });
    document.addEventListener("keydown", function (event) {
      if (event.key === "Escape") close();
    });
  }

  function slugify(text) {
    return text.toLowerCase().replace(/[^a-z0-9]+/g, "-").replace(/^-+|-+$/g, "");
  }

  function initToc() {
    var article = $("#article");
    var toc = $("#tocNav");
    if (!article || !toc) return;

    var headings = $$("h2, h3", article);
    if (!headings.length) return;

    headings.forEach(function (heading, index) {
      if (!heading.id) heading.id = slugify(heading.textContent) || "section-" + (index + 1);
      heading.classList.add("heading");

      var anchor = document.createElement("a");
      anchor.className = "heading-link";
      anchor.href = "#" + heading.id;
      anchor.textContent = "#";
      anchor.setAttribute("aria-label", "Link to this section");
      heading.appendChild(anchor);

      var link = document.createElement("a");
      link.href = "#" + heading.id;
      link.textContent = heading.textContent.replace("#", "").trim();
      if (heading.tagName === "H3") link.className = "sub";
      toc.appendChild(link);
    });

    var links = $$("a", toc);
    if ("IntersectionObserver" in window) {
      var observer = new IntersectionObserver(function (entries) {
        entries.forEach(function (entry) {
          if (!entry.isIntersecting) return;
          links.forEach(function (link) {
            link.classList.toggle("active", link.getAttribute("href") === "#" + entry.target.id);
          });
        });
      }, { rootMargin: "-80px 0px -72% 0px", threshold: 0 });
      headings.forEach(function (heading) { observer.observe(heading); });
    }
  }

  function fallbackCopy(text) {
    var area = document.createElement("textarea");
    area.value = text;
    area.style.position = "fixed";
    area.style.opacity = "0";
    document.body.appendChild(area);
    area.select();
    try { document.execCommand("copy"); } catch (error) { /* clipboard unavailable */ }
    document.body.removeChild(area);
  }

  function initCopyButtons() {
    $$("pre").forEach(function (pre) {
      var block = document.createElement("div");
      block.className = "code-block";
      pre.parentNode.insertBefore(block, pre);
      block.appendChild(pre);

      var button = document.createElement("button");
      button.type = "button";
      button.className = "copy-btn";
      button.textContent = "Copy";
      block.appendChild(button);

      button.addEventListener("click", function () {
        var text = pre.textContent;
        if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard.writeText(text).catch(function () { fallbackCopy(text); });
        } else {
          fallbackCopy(text);
        }
        button.textContent = "Copied!";
        window.setTimeout(function () { button.textContent = "Copy"; }, 1400);
      });
    });
  }

  function initProgress() {
    var bar = $("#progress");
    if (!bar) return;
    function update() {
      var root = document.documentElement;
      var max = root.scrollHeight - root.clientHeight;
      bar.style.width = (max > 0 ? (root.scrollTop / max) * 100 : 0) + "%";
    }
    window.addEventListener("scroll", update, { passive: true });
    window.addEventListener("resize", update);
    update();
  }

  function initSearch() {
    var modal = $("#searchModal");
    var trigger = $("#searchTrigger");
    var input = $("#searchInput");
    var results = $("#searchResults");
    if (!modal || !trigger || !input || !results) return;

    var matches = [];
    var selected = 0;
    var limit = 12;

    function isTyping() {
      var tag = document.activeElement ? document.activeElement.tagName : "";
      return tag === "INPUT" || tag === "TEXTAREA" || document.activeElement.isContentEditable;
    }

    function open() {
      modal.hidden = false;
      document.body.style.overflow = "hidden";
      input.value = "";
      render();
      input.focus();
    }

    function close() {
      modal.hidden = true;
      document.body.style.overflow = "";
      trigger.focus();
    }

    function render() {
      var query = input.value.trim().toLowerCase();
      matches = SEARCH_INDEX.filter(function (item) {
        var haystack = (item.title + " " + item.section + " " + item.summary + " " + item.keywords).toLowerCase();
        return !query || haystack.indexOf(query) !== -1;
      }).slice(0, limit);
      selected = 0;

      if (!matches.length) {
        results.innerHTML = '<div class="search-empty">No results. Try “mods”, “hud”, or “config”.</div>';
        return;
      }

      results.innerHTML = matches.map(function (item, index) {
        return '<a class="search-result' + (index === selected ? " selected" : "") + '" href="' + item.path + '">' +
          "<small>" + item.section + "</small>" +
          "<strong>" + item.title + "</strong>" +
          "<span>" + item.summary + "</span>" +
          "</a>";
      }).join("");
    }

    function setSelected(next) {
      if (!matches.length) return;
      selected = (next + matches.length) % matches.length;
      $$(".search-result", results).forEach(function (link, index) {
        link.classList.toggle("selected", index === selected);
      });
      var active = $(".search-result.selected", results);
      if (active && active.scrollIntoView) active.scrollIntoView({ block: "nearest" });
    }

    trigger.addEventListener("click", open);
    modal.addEventListener("click", function (event) { if (event.target === modal) close(); });
    input.addEventListener("input", render);

    input.addEventListener("keydown", function (event) {
      if (event.key === "ArrowDown") { event.preventDefault(); setSelected(selected + 1); }
      else if (event.key === "ArrowUp") { event.preventDefault(); setSelected(selected - 1); }
      else if (event.key === "Enter" && matches.length) { event.preventDefault(); window.location.href = matches[selected].path; }
    });

    document.addEventListener("keydown", function (event) {
      var key = event.key.toLowerCase();
      if ((event.ctrlKey || event.metaKey) && key === "k") { event.preventDefault(); open(); return; }
      if (event.key === "/" && !isTyping() && modal.hidden) { event.preventDefault(); open(); return; }
      if (event.key === "Escape" && !modal.hidden) { event.preventDefault(); close(); }
    });
  }

  function init() {
    initActiveNav();
    initMobileNav();
    initToc();
    initCopyButtons();
    initProgress();
    initSearch();
  }

  if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", init);
  else init();
})();
