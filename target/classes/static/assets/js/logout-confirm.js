(function () {
    "use strict";

    // Multiple partials can include this script on the same page — init only once.
    if (window.__skillbridgeLogoutConfirmReady) return;
    window.__skillbridgeLogoutConfirmReady = true;

    function init() {
        const forms = document.querySelectorAll(".logout-form");
        if (!forms.length) return;

        const modal = document.createElement("div");
        modal.className = "logout-modal is-hidden";
        modal.setAttribute("role", "dialog");
        modal.setAttribute("aria-modal", "true");
        modal.setAttribute("aria-labelledby", "logout-modal-title");
        modal.innerHTML = `
            <div class="logout-modal-backdrop" data-logout-cancel></div>
            <div class="logout-modal-card">
                <div class="logout-modal-icon" aria-hidden="true">
                    <i class="fa-solid fa-right-from-bracket"></i>
                </div>
                <h2 id="logout-modal-title">Are you sure you want to logout?</h2>
                <p>You will need to log in again to access your account.</p>
                <div class="logout-modal-actions">
                    <button type="button" class="logout-modal-cancel" data-logout-cancel>No, Cancel</button>
                    <button type="button" class="logout-modal-confirm" data-logout-confirm>Yes, Logout</button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);

        let pendingForm;
        const cancel = () => {
            modal.classList.add("is-hidden");
            pendingForm = null;
        };

        forms.forEach((form) => {
            form.addEventListener("submit", (event) => {
                event.preventDefault();
                pendingForm = form;
                modal.classList.remove("is-hidden");
                const cancelBtn = modal.querySelector("[data-logout-cancel]");
                if (cancelBtn) cancelBtn.focus();
            });
        });

        modal.querySelectorAll("[data-logout-cancel]").forEach((element) => {
            element.addEventListener("click", cancel);
        });

        modal.querySelector("[data-logout-confirm]").addEventListener("click", () => {
            if (!pendingForm) return;
            const form = pendingForm;
            cancel();
            form.submit();
        });

        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && !modal.classList.contains("is-hidden")) {
                cancel();
            }
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", init);
    } else {
        init();
    }
})();
