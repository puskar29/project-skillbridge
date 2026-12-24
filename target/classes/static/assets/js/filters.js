// Listing filters

(function () {
    "use strict";

    const GRIDS = ["opp-grid", "in-grid", "ws-grid"];
    const CARDS = ".opp-card, .in-card, .ws-card";

    const tabs = Array.from(document.querySelectorAll(".opp-tab[data-filter]"));
    if (!tabs.length) return;

    const gridId = GRIDS.find((id) => document.getElementById(id));
    if (!gridId) return;

    const grid = document.getElementById(gridId);
    // Empty state id follows the grid id: opp-grid -> opp-empty
    const empty = document.getElementById(gridId.replace("-grid", "-empty"));
    const cards = Array.from(grid.querySelectorAll(CARDS));

    const isOpportunityPage = /\/opportunity\/?$/i.test(window.location.pathname);
    const HASH_TO_FILTER = {
        "#internships": "internship",
        "#internship": "internship",
        "#workshops": "workshop",
        "#workshop": "workshop",
        "#all": "all"
    };
    const FILTER_TO_HASH = {
        internship: "#internships",
        workshop: "#workshops",
        all: "#all"
    };

    function filterFromHash() {
        const hash = window.location.hash.toLowerCase();
        return HASH_TO_FILTER[hash] || "all";
    }

    function apply(filter) {
        let shown = 0;

        cards.forEach((card) => {
            const match = filter === "all" || card.classList.contains(filter);
            // Cards set `display`, which would beat `hidden` — toggle .is-hidden instead
            card.classList.toggle("is-hidden", !match);
            if (match) shown += 1;
        });

        if (empty) empty.classList.toggle("is-hidden", shown > 0);
    }

    function setFilter(filter, updateHash) {
        const valid = tabs.some((tab) => tab.dataset.filter === filter)
            ? filter
            : "all";

        tabs.forEach((tab) => {
            const active = tab.dataset.filter === valid;
            tab.classList.toggle("active", active);
            tab.setAttribute("aria-pressed", active ? "true" : "false");
        });

        apply(valid);

        if (updateHash && isOpportunityPage) {
            const cleanUrl = window.location.pathname + window.location.search
                + (FILTER_TO_HASH[valid] || "#all");
            window.history.replaceState(null, "", cleanUrl);
        }
    }

    tabs.forEach((tab) => {
        tab.addEventListener("click", () => {
            setFilter(tab.dataset.filter, true);
        });
    });

    // Initial state: honour #internships / #workshops on /opportunity, otherwise All
    setFilter(isOpportunityPage ? filterFromHash() : "all", false);

    if (isOpportunityPage) {
        window.addEventListener("hashchange", () => {
            setFilter(filterFromHash(), false);
        });
    }
})();
