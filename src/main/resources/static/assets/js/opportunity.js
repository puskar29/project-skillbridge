// Opportunities page: query-parameter feedback and expired deadline handling

(function () {
    "use strict";

    const FEEDBACK = {
        registered: {
            type: "success",
            icon: "fa-circle-check",
            text: "Successfully registered! Your workshop registration has been submitted."
        },
        applied: {
            type: "success",
            icon: "fa-circle-check",
            text: "Application submitted successfully!"
        },
        "expired": {
            type: "error",
            icon: "fa-circle-exclamation",
            text: "This opportunity's deadline has passed, so it is no longer open."
        },
        "inactive": {
            type: "error",
            icon: "fa-circle-exclamation",
            text: "This opportunity is no longer active."
        },
        "already-registered": {
            type: "error",
            icon: "fa-circle-info",
            text: "You have already registered for this workshop."
        },
        "already-applied": {
            type: "error",
            icon: "fa-circle-info",
            text: "You have already applied for this internship."
        },
        "resume-required": {
            type: "warning",
            icon: "fa-triangle-exclamation",
            text: "Please upload your PDF resume in your profile before applying for an internship."
        }
    };

    function showBanner(type, icon, text) {
        const host = document.getElementById("opp-feedback");
        if (!host) return;

        const banner = document.createElement("div");
        banner.className = "sb-banner" + (type === "error" ? " error" : type === "warning" ? " warning" : "");
        banner.setAttribute("role", type === "success" ? "status" : "alert");
        banner.innerHTML =
            '<i class="fa-solid ' + icon + ' banner-icon" aria-hidden="true"></i>' +
            '<span class="banner-text"></span>' +
            '<button type="button" class="banner-close" aria-label="Dismiss message">' +
            '<i class="fa-solid fa-xmark" aria-hidden="true"></i></button>';
        banner.querySelector(".banner-text").textContent = text;
        banner.querySelector(".banner-close").addEventListener("click", () => banner.remove());
        host.appendChild(banner);
    }

    function handleQueryFeedback() {
        const params = new URLSearchParams(window.location.search);
        let message = null;
        const handled = [];

        if (params.has("registered")) {
            message = FEEDBACK.registered;
            handled.push("registered");
        } else if (params.has("applied")) {
            message = FEEDBACK.applied;
            handled.push("applied");
        } else if (params.has("error") && FEEDBACK[params.get("error")]) {
            message = FEEDBACK[params.get("error")];
            handled.push("error");
        }

        if (!message) return;

        showBanner(message.type, message.icon, message.text);
        handled.forEach((key) => params.delete(key));

        const qs = params.toString();
        const cleanUrl = window.location.pathname + (qs ? "?" + qs : "") + window.location.hash;
        window.history.replaceState(null, "", cleanUrl);
    }

    function todayIso() {
        const now = new Date();
        const month = String(now.getMonth() + 1).padStart(2, "0");
        const day = String(now.getDate()).padStart(2, "0");
        return now.getFullYear() + "-" + month + "-" + day;
    }

    function removeExpiredOpportunities() {
        const today = todayIso();
        const cards = document.querySelectorAll("#opp-grid .opp-card[data-deadline]");

        cards.forEach((card) => {
            const deadline = (card.getAttribute("data-deadline") || "").trim();
            // ISO yyyy-MM-dd dates compare correctly as strings.
            if (deadline && deadline < today) {
                card.remove();
            }
        });
    }

    handleQueryFeedback();
    removeExpiredOpportunities();
})();
